#!/usr/bin/env python3
"""Audit the v50 guideline-based mind-tree derivation across every condition.

This mirrors the Kotlin rules in MindTreeStages.kt at data level (canonical
blocks, one-line drug regimens with no field-layer branches, central dedupe,
wrong-context routing) so all 1,556 shipped conditions can be checked locally
without an Android runtime. It does not replace the JVM tests or CI compile.

Usage: python3 tools/audit_v50_tree.py [--db app/src/main/assets/knowledge.db]
       [--json /path/to/audit.json]
"""
import argparse
import collections
import json
import os
import re
import sqlite3
import sys

CANONICAL = ["Cause", "Presentation", "Diagnosis", "Treatment", "Complications", "Follow-up", "Your path"]
TREATMENT_ORDER = ["Immediate", "First-line", "Alternatives", "Options", "Supportive", "Prophylaxis", "Cautions"]
FIELD_LABELS = {"population", "route", "dose", "frequency", "duration", "maximum"}
FILLER_LABELS = FIELD_LABELS | {"expected finding", "when", "severity", "detail", "details", "general"}
NEG_QUALIFIERS = {
    "routine", "long", "term", "all", "any", "culprit", "potentially", "hepatotoxic",
    "deliriogenic", "neurotoxic", "sedating", "antiplatelet", "medications", "medication",
    "medicines", "medicine", "drugs", "drug", "therapy", "preparations", "excess",
    "beta", "blocker", "other", "or", "and", "excessive", "systemic", "use", "using",
    "give", "giving", "administer", "start", "starting", "prescribe", "prescribing",
}
EXAMPLES = {
    "CON:acute-rheumatic-fever": "Acute Rheumatic Fever",
    "CON:diabetic-ketoacidosis": "DKA",
    "CON:acute-kidney-injury-on-chronic-kidney-disease": "AKI on CKD",
    "CON:heart-failure": "Heart failure",
    "CON:angioedema": "Angioedema",
}


def norm(s):
    s = re.sub(r"⟦[^|⟧]+\|([^⟧]+)⟧", r"\1", s or "")
    s = re.sub(r"<[^>]+>", " ", s)
    s = s.replace("{{", "").replace("}}", "")
    return re.sub(r"\s+", " ", re.sub(r"[^a-z0-9]+", " ", s.lower())).strip()


def clean(s):
    s = (s or "").replace("{{", "").replace("}}", "")
    s = re.sub(r"Recorded clinical feature(?: of this condition)?[:.]?|"
               r"Listed in the database as used(?: for this condition)?[;.]?|"
               r"Recorded for this condition\.|not established", "", s, flags=re.I)
    return re.sub(r"[ \t]+", " ", s).strip(" \n·;")


def sentences(title, detail):
    return [clean(x) for x in re.split(r"(?<=[.!?;])\s+|\n|•|·", (title or "") + ". " + (detail or "")) if clean(x)]


def neg_governs(sentence_norm, alias):
    words = sentence_norm.split()
    aw = alias.split()
    if not aw:
        return False
    starts = [i for i in range(len(words) - len(aw) + 1) if words[i:i + len(aw)] == aw]
    if not starts and len(aw[-1]) > 3:
        plural = aw[:-1] + [aw[-1] + "s"]
        starts = [i for i in range(len(words) - len(plural) + 1) if words[i:i + len(plural)] == plural]
    for start in starts:
        before = words[max(0, start - 9):start]
        after = words[start + len(aw):start + len(aw) + 6]
        before_text = " ".join(before)
        if "unless" in before or "except" in before:
            continue
        after_text = " ".join(after)
        if re.match(r"^(is |are )?(contraindicated|not recommended)\b", after_text):
            return True
        if re.match(r"^do not (help|require|replace)\b", after_text):
            return True
        if after[:1] == ["induced"]:
            return True
        # Subject-first precipitant forms, mirroring MindTreeStages.kt.
        if re.match(r"^(use )?(can |may |could )?(precipitate|precipitates|trigger|triggers|cause|causes)\b", after_text):
            return True
        if re.match(r"^(is|are) (a |an |the )?(precipitant|trigger|cause)\b", after_text):
            return True
        for phrase in ["not recommended", "contraindicated", "discontinue", "stopping", "stop",
                       "withhold", "avoid", "never", "precipitated by", "triggered by",
                       "caused by", "precipitant", "nephrotoxins", "nephrotoxin", "do not", "review"]:
            pw = phrase.split()
            idx = -1
            for i in range(len(before) - len(pw) + 1):
                if before[i:i + len(pw)] == pw:
                    idx = i
            if idx < 0:
                continue
            between = before[idx + len(pw):]
            if phrase == "do not" and any(w not in NEG_QUALIFIERS for w in between):
                continue
            if phrase == "review":
                if not any(w in {"medicine", "medicines", "drug", "drugs", "therapy"} for w in words):
                    continue
                if len(between) > 3 and "including" not in between:
                    continue
            list_glue = ("such" in between and "as" in between) or "including" in between or "like" in between
            qualifier_only = all(w in NEG_QUALIFIERS for w in between)
            list_cont = (len(between) <= 5 and ("or" in between or "and" in between)
                         and between and between[0] in NEG_QUALIFIERS | {"laxative", "aspirin"})
            if not between or qualifier_only or list_glue or list_cont or \
                    (phrase.startswith("nephrotoxin") and len(between) <= 5):
                return True
    return False


class Branch:
    __slots__ = ("label", "body", "subs", "warn")

    def __init__(self, label, body="", subs=None, warn=False):
        self.label = clean(label)
        self.body = clean(body)
        self.subs = subs or []
        self.warn = warn


def clean_branches(parent_label, parent_body, branches, condition_name, depth=0, max_depth=3, cap=12):
    parent_norm = norm(parent_label + " " + parent_body)
    out = []
    for b in branches:
        if not b.label and not b.body:
            continue
        if norm(b.label) in FILLER_LABELS and not b.subs:
            continue
        if norm(b.label) == norm(condition_name) and not b.body and not b.subs:
            continue
        self_norm = norm(b.label + " " + b.body)
        if self_norm and parent_norm and (self_norm == parent_norm or
                (norm(b.label) == norm(parent_label) and b.body and norm(b.body) in parent_norm)):
            continue
        subs = [] if depth >= max_depth else clean_branches(
            b.label, b.body, b.subs, condition_name, depth + 1, max_depth, cap)
        out.append(Branch(b.label, b.body, subs, b.warn))
    by_key = {}
    for b in out:
        key = norm(b.label) + "|" + norm(b.body)
        same = next((x for x in by_key.values() if norm(x.label) == norm(b.label) and norm(b.label)), None)
        if key in by_key:
            continue
        if same is not None and b.body and norm(b.body) in norm(same.body):
            continue
        if same is not None and same.body and norm(same.body) in norm(b.body):
            del by_key[norm(same.label) + "|" + norm(same.body)]
        by_key[key] = b
    deduped = list(by_key.values())
    if len(deduped) <= cap:
        return deduped
    head = deduped[:cap - 2]
    tail = [b for b in deduped[cap - 2:] if b.subs][:2]
    rest = [b for b in deduped[cap - 2:] if b not in tail]
    seen, result = set(), []
    for b in head + tail + rest:
        k = norm(b.label) + "|" + norm(b.body)
        if k not in seen:
            seen.add(k)
            result.append(b)
    return result[:cap]


class ConditionTree:
    def __init__(self, cid, name, steps, attrs, doses, findings, class_names, names):
        self.cid, self.name, self.steps = cid, name, steps
        self.attrs, self.doses, self.findings = attrs, doses, findings
        self.class_names, self.names = class_names, names
        self.by_id = {s["node_id"]: s for s in steps}
        self.kids = collections.defaultdict(list)
        for s in steps:
            if s["parent_id"] is not None:
                self.kids[s["parent_id"]].append(s)
        for v in self.kids.values():
            v.sort(key=lambda s: (s["timing_sort"], s["node_id"]))
        self.roots = sorted([s for s in steps if s["parent_id"] is None],
                            key=lambda s: (s["timing_sort"], s["node_id"]))
        self.neg = self.compute_neg()

    def attr(self, s, k):
        return self.attrs.get(s["node_id"], {}).get(k, "")

    def phase(self, prefix):
        return next((r for r in self.roots if r["title"].lower().startswith(prefix)), None)

    def descendants(self, p):
        out = []
        for k in self.kids.get(p["node_id"], []):
            out.append(k)
            out.extend(self.descendants(k))
        return out

    def ancestors(self, s):
        out, cur = [], self.by_id.get(s["parent_id"])
        while cur is not None and cur["parent_id"] is not None:
            out.append(cur)
            cur = self.by_id.get(cur["parent_id"])
        return out

    def aliases(self, s):
        out = set()

        def add(raw):
            n = norm(raw)
            if len(n) > 2:
                out.add(n)

        title = re.sub(r"^\d+\.\s*", "", s["title"])
        add(title)
        add(re.sub(r"\b(sodium|hydrochloride|mesylate|phosphate|sulfate|sulphate|acetate|maleate|tartrate)\b",
                   "", title, flags=re.I))
        ref = s["ref_entity_id"]
        if ref:
            add(self.names.get(ref, ""))
            add(ref.split(":", 1)[-1].replace("-", " "))
            for label in self.class_names.get(ref, []):
                add(label)
                m = re.search(r"\(([^)]+)\)\s*(\w+)?", label)
                if m:
                    add(m.group(1))
                    if m.group(2):
                        add(m.group(1) + " " + m.group(2))
        cls = self.attr(s, "expanded_from_class")
        if cls:
            add(cls.split(":", 1)[-1].replace("-", " "))
        return out

    def compute_neg(self):
        pool = [(src, sent) for src in self.steps for sent in sentences(src["title"], src["detail"])]
        out = {}
        for s in self.steps:
            ref = s["ref_entity_id"] or ""
            if not ref.startswith("DRG:"):
                continue
            root = s
            while root["parent_id"] is not None:
                root = self.by_id[root["parent_id"]]
            if not root["title"].lower().startswith("treat"):
                continue
            if any(k["kind"] == "step" for k in self.kids.get(s["node_id"], [])):
                continue
            aliases = self.aliases(s)
            direct = next((a for a in self.ancestors(s)
                           if re.match(r"(?i)^(avoid|stop|do not|withhold|discontinue)\b", a["title"].strip())), None)
            best = (clean(direct["title"]), False) if direct else None
            if best is None and self.attr(s, "role") != "first-line":
                for src, sent in pool:
                    if src["node_id"] == s["node_id"]:
                        continue
                    if not any(neg_governs(norm(sent), a) for a in aliases):
                        continue
                    precip = src["domain"] in ("etiology", "pathogenesis") or bool(
                        re.search(r"(?i)precipitant|trigger|caused by|induced|nephrotoxin", sent))
                    ev = (sent[:220], precip)
                    if best is None or (ev[1] and not best[1]):
                        best = ev
                    if best[1]:
                        break
            if best:
                out[s["node_id"]] = best
        return out

    def label(self, s):
        raw = clean(s["title"])
        return re.sub(r"^\d+\.\s*", "", raw) if s["node_id"] in self.neg else raw

    def dose_lines(self, s):
        if s["node_id"] in self.neg:
            return []
        detail_norm = norm(s["detail"])
        lines = []
        for d in self.doses.get(s["node_id"], []):
            dose_text = clean(d["dose_text"])
            if not dose_text or norm(dose_text) in detail_norm:
                continue
            pop = {"adult": "Adult", "child": "Child", "neonate": "Neonate",
                   "pregnancy": "Pregnancy"}.get(d["population"], "")
            head = " · ".join(x for x in [pop, (d["route"] or "").strip(), dose_text] if x)
            line = head
            freq = clean(d["frequency_text"] or "")
            if freq and norm(freq) not in norm(dose_text):
                line += ", " + freq
            dur = clean(d["duration_text"] or "")
            if dur and norm(dur) not in norm(dose_text):
                line += " — " + dur
            maximum = " ".join(x for x in [
                (str(int(d["max_daily"])) if d["max_daily"] is not None and float(d["max_daily"]).is_integer()
                 else (str(d["max_daily"]) if d["max_daily"] is not None else "")),
                d["max_unit"] or ""] if x)
            if maximum and norm(maximum) not in norm(line) and "max" not in line.lower():
                line += "; max " + maximum
            if norm(line) not in [norm(x) for x in lines]:
                lines.append(line)
        return lines[:4]

    def leaf(self, s, label=None, depth=0, seen=None):
        seen = seen or {s["node_id"]}
        label = label or self.label(s)
        if s["node_id"] in self.neg:
            body = self.neg[s["node_id"]][0]
        else:
            body = clean(s["detail"])
            bullets = self.bullets(s)
            if len(bullets) >= 2 and not (s["ref_entity_id"] or "").startswith("DRG:"):
                body = clean(re.split(r"•|\n-", s["detail"])[0])
            doses = self.dose_lines(s)
            cap = 180 if doses else 300
            if len(body) > cap:
                body = body[:cap - 1].rstrip() + "…"
            if norm(body) == norm(label):
                body = ""
            body = "\n".join(x for x in [body] + doses if x)
        subs = []
        if depth < 3:
            for child in [k for k in self.kids.get(s["node_id"], [])
                          if k["kind"] == "step" and k["node_id"] not in seen][:8]:
                subs.append(self.leaf(child, depth=depth + 1, seen=seen | {child["node_id"]}))
            for f in self.findings.get(s["node_id"], [])[:6]:
                text = clean(f["text"])
                if text:
                    subs.append(Branch(text[:42], text if len(text) > 42 else ""))
            if not (s["ref_entity_id"] or "").startswith("DRG:"):
                bullets = self.bullets(s)
                if len(bullets) >= 2:
                    subs.extend(Branch(b[:42], b if len(b) > 42 else "") for b in bullets)
            for sent in sentences(s["title"], s["detail"]):
                lab = None
                if s["domain"] == "treatment" and re.search(r"(?i)\b(switch|if resistant|if .* fails|second.line|alternative)\b", sent):
                    lab = "Switch"
                elif re.search(r"(?i)\bmonitor(ing)?\b", sent):
                    lab = "Monitor"
                if lab and norm(sent) != norm(s["title"]):
                    subs.append(Branch(lab, sent[:220]))
        return Branch(label, body, clean_branches(label, body, subs, self.name, depth + 1),
                      warn=s["node_id"] in self.neg)

    def bullets(self, s):
        if "•" not in s["detail"] and "\n-" not in s["detail"]:
            return []
        items = [clean(x) for x in re.split(r"•|\n-\s*", s["detail"])]
        out = []
        for item in items:
            if len(item) >= 12 and norm(item) not in [norm(x) for x in out]:
                out.append(item)
        return out[:8]

    def meaningful_label(self, s):
        generic = {"aetiology", "etiology", "pathogenesis", "prognosis", "follow-up", "follow up",
                   "investigations", "diagnosis", "management", "treatment", "general measures"}
        title = self.label(s).split(" ·")[0].strip()
        return (s["detail"][:30] or s["title"]) if title.lower() in generic else self.label(s)

    def group(self, name, steps, label_of=None):
        if not steps:
            return None
        subs = [self.leaf(s, label=(label_of(s) if label_of else None), depth=1) for s in steps]
        return Branch(name, "", clean_branches(name, "", subs, self.name, 1))

    def treatment_order(self, s):
        if s["node_id"] in self.neg:
            return "Cautions"
        parent = self.by_id.get(s["parent_id"])
        parent_title = parent["title"] if parent and parent["parent_id"] is not None else ""
        text = (s["title"] + " " + parent_title).lower()
        if s["category"] == "prophylaxis" or re.search(r"prophylaxis|secondary prevention", text):
            return "Prophylaxis"
        if re.search(r"immediate|at once|resuscitation|abcde|airway", text) \
                or s["severity"] == "life_threatening":
            return "Immediate"
        if self.attr(s, "role") == "first-line":
            return "First-line"
        if self.attr(s, "role") == "alternative" or re.search(r"second.line|alternative|switch", text):
            return "Alternatives"
        if s["category"] in ("supportive", "general") or re.search(r"supportive|general measures", parent_title.lower()):
            return "Supportive"
        return "Options"

    def stages(self):
        stages = []  # (type_label, title, [branches])

        ph = self.phase("recognise")
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"]:
                text = (s["title"] + " " + s["detail"]).lower()
                if (s["ref_entity_id"] or "").startswith("ORG:"):
                    g = "Organisms"
                elif s["domain"] == "pathogenesis":
                    g = "Mechanism"
                elif re.search(r"risk factor|predispos|susceptib", text):
                    g = "Risk factors"
                elif re.search(r"classification|classified|types? of|subtype", s["title"].lower()):
                    g = "Classification"
                else:
                    g = "Causes"
                groups[g].append(s)
            branches = []
            precipitants = [self.by_id[i] for i, ev in self.neg.items() if ev[1] and i in self.by_id]
            if precipitants:
                branches.append(Branch("Precipitants", "",
                                       [self.leaf(s, depth=1) for s in precipitants], warn=True))
            for name in ["Organisms", "Causes", "Risk factors", "Classification", "Mechanism"]:
                b = self.group(name, groups.get(name, []),
                               label_of=lambda s: self.names.get(s["ref_entity_id"] or "", "") or s["detail"][:30] or s["title"])
                if b:
                    branches.append(b)
            if branches:
                stages.append(("Cause", "Cause and mechanism", branches))

        ph = self.phase("presentation")
        if ph:
            steps = [s for s in self.kids.get(ph["node_id"], []) if s["kind"] == "step"]
            groups = collections.defaultdict(list)
            for s in steps:
                if s["severity"] == "life_threatening" or re.search(
                        r"(?i)red flag|danger sign|warning sign", self.attr(s, "group") + " " + s["title"]):
                    g = "Red flags"
                elif self.attr(s, "group"):
                    g = self.attr(s, "group")
                elif s["severity"] == "severe":
                    g = "Severe features"
                else:
                    g = "Clinical features"
                groups[g].append(s)

            def rank(name):
                if name == "Red flags":
                    return 0
                if "cardinal" in name.lower() or "major" in name.lower():
                    return 1
                if "classic" in name.lower() or "recognition" in name.lower():
                    return 2
                if "minor" in name.lower():
                    return 5
                if "course" in name.lower() or "late" in name.lower():
                    return 6
                return 3

            branches = [self.group(name, groups[name]) for name in sorted(groups, key=rank)]
            branches = [b for b in branches if b]
            if branches:
                stages.append(("Presentation", "Clinical presentation", branches))

        ph = self.phase("diagnose")
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"]:
                title = s["title"].lower()
                if s["category"] == "gold_standard":
                    g = "Gold standard"
                elif "differential" in title:
                    g = "Differentials"
                elif re.search(r"staging|severity assessment|risk stratification", title):
                    g = "Staging and severity"
                elif re.search(r"criteria|score|clinical diagnosis", title):
                    g = "Criteria and scores"
                else:
                    g = "Investigations"
                groups[g].append(s)
            branches = [self.group(name, groups.get(name, []),
                                   label_of=lambda s: self.meaningful_label(s))
                        for name in ["Gold standard", "Investigations", "Criteria and scores",
                                     "Staging and severity", "Differentials"]]
            branches = [b for b in branches if b]
            if branches:
                stages.append(("Diagnosis", "Diagnose", branches))

        ph = self.phase("treat")
        if ph:
            steps = [s for s in self.descendants(ph) if s["kind"] == "step"
                     and not any(k["kind"] == "step" for k in self.kids.get(s["node_id"], []))
                     and not (s["node_id"] in self.neg and self.neg[s["node_id"]][1])]
            by_order = collections.defaultdict(list)
            for s in steps:
                by_order[self.treatment_order(s)].append(s)
            for order in TREATMENT_ORDER:
                xs = by_order.get(order, [])
                if not xs:
                    continue
                non_gap = [s for s in xs if not ("(gap)" in s["detail"]
                                                  and (s["ref_entity_id"] or "").startswith("CLS:"))]
                if non_gap:
                    xs = non_gap
                xs = sorted(xs, key=lambda s: (int(self.attr(s, "rank")) if self.attr(s, "rank").isdigit()
                                               else 10 ** 9, s["timing_sort"], s["node_id"]))
                grouped = collections.defaultdict(list)
                for s in xs:
                    parent = self.by_id.get(s["parent_id"])
                    expanded = self.attr(s, "expanded_from_class")
                    if parent and parent["parent_id"] is not None:
                        gname = clean(parent["title"])
                    elif expanded:
                        slug = expanded.split(":", 1)[-1].replace("-", " ")
                        gname = self.names.get(expanded) or next(
                            (label for label in self.class_names.get(s["ref_entity_id"] or "", [])
                             if norm(slug) in norm(label)), slug.title())
                    else:
                        gname = s["category"].replace("_", " ").title()
                    grouped[gname].append(s)
                if len(grouped) <= 1 or len(xs) <= 6:
                    branches = [self.leaf(s) for s in xs]
                else:
                    branches = []
                    for gname, members in grouped.items():
                        if norm(gname) == norm(order) or not gname or norm(gname) in {"option", "general", "treatment"}:
                            branches.extend(self.leaf(s) for s in members)
                            continue
                        branches.append(Branch(gname, "", clean_branches(
                            gname, "", [self.leaf(s, depth=1) for s in members], self.name, 1)))
                    if not branches:
                        branches = [self.leaf(s) for s in xs]
                stages.append(("Treatment", order, branches))

        ph = self.phase("complication")
        if ph:
            comps = sorted([s for s in self.kids.get(ph["node_id"], []) if s["kind"] == "step"],
                           key=lambda s: (s["timing_sort"], s["node_id"]))
            for c in comps[:6]:
                ch = [k for k in self.kids.get(c["node_id"], []) if k["kind"] == "step"]
                cause = next((k for k in ch if k["title"] == "Caused by"), None)
                treat = [k for k in ch if k["title"] != "Caused by"]
                branches = []
                if cause:
                    mech = [Branch("Mechanism", c["detail"][:300])] if c["detail"] and \
                        norm(c["detail"]) != norm(cause["detail"]) else []
                    branches.append(Branch("Caused by", cause["detail"], mech))
                elif c["detail"]:
                    branches.append(Branch("What happens", c["detail"][:300]))
                if treat:
                    branches.append(Branch("Management", "", clean_branches(
                        "Management", "", [self.leaf(s, label=self.meaningful_label(s), depth=1)
                                           for s in treat], self.name, 1)))
                if branches:
                    stages.append(("Complications", clean(c["title"]), branches))
            if len(comps) > 6:
                branches = [self.leaf(c, label=clean(c["title"])[:26]) for c in comps[6:]]
                stages.append(("Complications", "More complications", branches))

        ph = self.phase("follow")
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"]:
                text = (s["title"] + " " + s["detail"]).lower()
                if s["title"].lower().startswith("prognosis") or re.search(
                        r"prognosis|survival|outcome", s["title"].lower()):
                    g = "Prognosis"
                elif re.search(r"safety.net|return if|seek (help|care)|warning sign", text):
                    g = "Safety-net"
                elif re.search(r"prevent recurrence|prophylaxis|vaccin", text):
                    g = "Prevent recurrence"
                elif re.search(r"monitor|review interval|screening|surveillance", text):
                    g = "Monitoring"
                else:
                    g = "Follow-up"
                groups[g].append(s)
            branches = [self.group(name, groups.get(name, []),
                                   label_of=lambda s: self.meaningful_label(s))
                        for name in ["Prognosis", "Monitoring", "Prevent recurrence", "Safety-net", "Follow-up"]]
            branches = [b for b in branches if b]
            if branches:
                stages.append(("Follow-up", "Follow-up and prognosis", branches))

        # Central gate + omit empty.
        cleaned = []
        for type_label, title, branches in stages:
            branches = clean_branches(title, "", branches, self.name, 0)
            if branches:
                cleaned.append((type_label, title, branches))
        return cleaned


def walk(branches, parent_label="", parent_body=""):
    for b in branches:
        yield b, parent_label, parent_body
        yield from walk(b.subs, b.label, b.body)


def load(db_path):
    con = sqlite3.connect(f"file:{db_path}?mode=ro", uri=True)
    con.row_factory = sqlite3.Row
    names = {r["entity_id"]: r["canonical_name"] for r in con.execute(
        "select entity_id, canonical_name from k_entity")}
    class_names = collections.defaultdict(list)
    for r in con.execute(
            "select x.src, e.canonical_name from k_edge x join k_entity e on e.entity_id=x.dst "
            "where x.rel='MEMBER_OF' and e.type='CLS'"):
        class_names[r["src"]].append(r["canonical_name"])
    attrs = collections.defaultdict(dict)
    for r in con.execute("select node_id, key, value from path_node_attr"):
        attrs[r["node_id"]][r["key"]] = r["value"]
    doses = collections.defaultdict(list)
    for r in con.execute("select * from path_node_dose order by node_id, ord"):
        doses[r["node_id"]].append(dict(r))
    findings = collections.defaultdict(list)
    for r in con.execute("select * from path_node_finding order by node_id, ord"):
        findings[r["node_id"]].append(dict(r))
    conditions = {}
    for r in con.execute(
            "select cp.condition_id, e.canonical_name from care_path cp "
            "join k_entity e on e.entity_id=cp.condition_id where e.type='CON'"):
        conditions[r["condition_id"]] = r["canonical_name"]
    steps_by_condition = collections.defaultdict(list)
    for r in con.execute(
            "select n.*, cp.condition_id from path_node n join care_path cp on cp.path_id=n.path_id "
            "where n.review_status != 2"):
        steps_by_condition[r["condition_id"]].append(dict(r))
    con.close()
    return conditions, steps_by_condition, attrs, doses, findings, class_names, names


def audit(db_path):
    conditions, steps_by_condition, attrs, doses, findings, class_names, names = load(db_path)
    metrics = collections.Counter()
    block_conditions = collections.Counter()
    treatment_conditions = collections.Counter()
    group_conditions = collections.Counter()
    examples = {}
    for cid, name in sorted(conditions.items()):
        tree = ConditionTree(cid, name, steps_by_condition.get(cid, []), attrs, doses,
                             findings, class_names, names)
        stages = tree.stages()
        metrics["conditions"] += 1
        order_idx = [CANONICAL.index(t) for t, _, _ in stages]
        if order_idx != sorted(order_idx):
            metrics["stage_order_violations"] += 1
        tx_idx = [TREATMENT_ORDER.index(title) for t, title, _ in stages if t == "Treatment"]
        if tx_idx != sorted(tx_idx):
            metrics["treatment_order_violations"] += 1
        if any(not branches for _, _, branches in stages):
            metrics["empty_stages_rendered"] += 1
        for type_label in {t for t, _, _ in stages}:
            block_conditions[type_label] += 1
        for title in {title for t, title, _ in stages if t == "Treatment"}:
            treatment_conditions[title] += 1
        metrics["caution_or_precipitant_nodes"] += len(tree.neg)
        metrics["precipitant_nodes"] += sum(1 for ev in tree.neg.values() if ev[1])
        metrics["caution_nodes"] += sum(1 for ev in tree.neg.values() if not ev[1])
        seen_groups = set()
        for type_label, title, branches in stages:
            for b, parent_label, parent_body in walk(branches):
                metrics["branches"] += 1
                if norm(b.label) in FIELD_LABELS:
                    metrics["drug_field_layer_branches"] += 1
                if b.subs:
                    seen_groups.add(b.label)
                self_norm = norm(b.label + " " + b.body)
                parent_norm = norm(parent_label + " " + parent_body)
                if self_norm and parent_norm and self_norm == parent_norm:
                    metrics["self_duplicate_branches"] += 1
                if type_label == "Treatment" and title != "Cautions" and b.warn:
                    metrics["ranked_caution_treatment_branches"] += 1
                if type_label == "Treatment" and title == "Cautions" and re.match(r"^\d+\.", b.label):
                    metrics["ranked_caution_treatment_branches"] += 1
        for g in seen_groups:
            group_conditions[g] += 1
        if cid in EXAMPLES:
            examples[cid] = {
                "name": name,
                "stages": [f"{t}: {title}" for t, title, _ in stages],
                "top_branches": [b.label for _, _, branches in stages for b in branches],
                "cautions_or_precipitants": sorted(
                    tree.label(tree.by_id[i]) for i in tree.neg if i in tree.by_id),
            }
    return {
        "metrics": dict(metrics),
        "block_conditions": dict(block_conditions),
        "treatment_conditions": dict(treatment_conditions),
        "group_conditions_top": dict(group_conditions.most_common(40)),
        "examples": examples,
    }


def main():
    ap = argparse.ArgumentParser()
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    ap.add_argument("--db", default=os.path.join(root, "app/src/main/assets/knowledge.db"))
    ap.add_argument("--json", default="")
    args = ap.parse_args()
    result = audit(args.db)
    print(json.dumps(result, indent=2, ensure_ascii=False))
    if args.json:
        with open(args.json, "w", encoding="utf-8") as f:
            json.dump(result, f, indent=2, ensure_ascii=False)
    m = result["metrics"]
    bad = (m.get("stage_order_violations", 0) + m.get("treatment_order_violations", 0)
           + m.get("empty_stages_rendered", 0) + m.get("drug_field_layer_branches", 0)
           + m.get("self_duplicate_branches", 0) + m.get("ranked_caution_treatment_branches", 0))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
