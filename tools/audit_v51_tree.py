#!/usr/bin/env python3
"""Audit the v51 AKI-style mind-tree derivation across every condition.

This mirrors the Kotlin rules in MindTreeStages.kt at data level (universal
Definition, canonical AKI-style blocks, class-first Management with one-line
drug regimens and no field-layer branches, central dedupe, wrong-context
routing) so all 1,556 shipped conditions can be checked locally without an
Android runtime. It does not replace the JVM tests or CI compile.

Usage: python3 tools/audit_v51_tree.py [--db app/src/main/assets/knowledge.db]
       [--json /path/to/audit.json]
"""
import argparse
import collections
import json
import os
import re
import sqlite3
import sys

CANONICAL = ["Definition", "Causes", "Pathophysiology", "Clinical assessment",
             "Investigations", "Management", "Complications", "Recovery & follow-up", "Your path"]
NON_MEDICAL_ORDER = ["Surgical", "Procedural / interventional", "Supportive care",
                     "Fluids & electrolytes", "Transfusion & blood products", "Nutrition",
                     "Rehabilitation", "Psychological", "Lifestyle", "Monitoring",
                     "Referral & escalation", "Prophylaxis / prevention"]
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
    "CON:acute-kidney-injury": "AKI",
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


def mt_clean(s):
    out = re.sub(r"\s*(·|\()\s*paediatric\)?\s*$", "", clean(s), flags=re.I)
    if out.count("(") > out.count(")"):
        out += ")"
    return out.strip().rstrip("…").strip()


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
        self.label = mt_clean(label)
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
        if not b.subs and self_norm and parent_norm and (self_norm == parent_norm or
                (norm(b.label) == norm(parent_label) and b.body and (" " + norm(b.body) + " ") in (" " + parent_norm + " "))):
            continue
        subs = [] if depth >= max_depth else clean_branches(
            b.label, b.body, b.subs, condition_name, depth + 1, max_depth,
            min(cap, 24) if depth == 0 else min(cap, 12))
        out.append(Branch(b.label, b.body, subs, b.warn))
    def merged(a, b):
        seen, subs = set(), []
        for sub in a.subs + b.subs:
            k = norm(sub.label) + "|" + norm(sub.body)
            if k not in seen:
                seen.add(k)
                subs.append(sub)
        return Branch(a.label, a.body, subs[:min(cap, 24)], a.warn or b.warn)

    by_key = {}
    for b in out:
        key = norm(b.label) + "|" + norm(b.body)
        same = next((x for x in by_key.values() if norm(x.label) == norm(b.label) and norm(b.label)), None)
        if key in by_key:
            by_key[key] = merged(by_key[key], b)
            continue
        if same is not None and b.body and norm(b.body) in norm(same.body):
            k = norm(same.label) + "|" + norm(same.body)
            by_key[k] = merged(same, b)
            continue
        if same is not None and same.body and norm(same.body) in norm(b.body):
            del by_key[norm(same.label) + "|" + norm(same.body)]
            by_key[key] = merged(b, same)
            continue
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


GENERIC_LANE_TITLES = {
    "aetiology", "etiology", "pathogenesis", "prognosis", "follow up", "investigations",
    "investigation", "diagnosis", "management", "treatment", "general measures",
    "supportive care", "surgery procedures", "fluids electrolytes", "nutrition",
    "vaccination prophylaxis", "blood products phototherapy", "antibiotics",
    "corticosteroids", "cardiovascular drugs", "hormonal therapy", "analgesia",
    "immunosuppressants", "anticonvulsants", "antivirals", "antifungals",
    "anticoagulants thrombolysis", "antiplatelets", "immunoglobulins", "antiparasitics",
    "bronchodilators", "iron haematinics", "vitamins minerals", "gold standard investigation",
    "differentials", "differential diagnosis", "clinical features", "mechanism",
}

CATEGORY_CLASS_NAMES = {
    "antibiotic": "Antibacterial", "corticosteroid": "Corticosteroid",
    "cardiovascular": "Cardiovascular drugs", "analgesic": "Analgesic",
    "immunosuppressant": "Immunosuppressant", "anticonvulsant": "Antiepileptic",
    "hormone": "Hormonal therapy", "antiviral": "Antiviral", "antifungal": "Antifungal",
    "anticoagulant": "Anticoagulant", "antiplatelet": "Antiplatelet",
    "antiparasitic": "Antiparasitic", "bronchodilator": "Bronchodilator",
    "immunoglobulin": "Immunoglobulin", "haematinic": "Haematinic",
    "vitamin": "Vitamin", "antimycobacterial": "Antimycobacterial",
    "thrombolytic": "Thrombolytic", "anti-inflammatory": "Anti-inflammatory",
    "insulin": "Insulin",
}

NON_CLASS_PARENT_TITLES = {
    "general measures", "supportive care", "surgery procedures", "fluids electrolytes",
    "nutrition", "vaccination prophylaxis", "blood products phototherapy", "general",
    "options", "treatment", "management",
}


def is_definition_step(title, category="", group=""):
    """Classification/staging-like step that belongs in Definition."""
    t = (title or "").lower()
    if "differential" in t:
        return False
    marker = t + " " + (category or "").lower() + " " + (group or "").lower()
    if re.search(r"\b(classification|classified|staging|severity grading|grading system)\b", marker):
        return True
    if re.search(r"\b(stage|grade)\s+(i{1,3}v?|v|[0-9])\b", t):
        return True
    return bool(re.search(
        r"(criteria.*(stage|staging|classification|severity)|"
        r"(stage|staging|classification|severity).*criteria)", t))


def definition_lane(title):
    t = (title or "").lower()
    if re.search(r"severity grading|grading|\bgrade\s+(i{1,3}v?|v|[0-9])\b", t):
        return "Severity grading"
    if re.search(r"staging|\bstage\s+(i{1,3}v?|v|[0-9])\b", t):
        return "Staging"
    return "Classification"


def investigation_group(title, category=""):
    """Investigation lane for a Diagnose step, from stored title/category."""
    t = (title or "").lower()
    if "differential" in t:
        return "Differentials"
    if category == "gold_standard":
        return "Gold standard"
    if re.search(r"criteria|\bscore\b|scoring|clinical diagnosis|diagnosis is clinical|"
                 r"diagnosed clinically|primarily clinical", t):
        return "Criteria and scores"
    if re.search(r"immediate|serial|baseline|\btrend\b|monitor|abcde", t):
        return "Immediate / serial"
    if re.search(r"urine|urinalysis|dipstick", t):
        return "Urine"
    if re.search(r"\bct\b|\bmri\b|ultrasound|sonograph|x-ray|radiograph|imaging|\bscan\b|"
                 r"echocardiograph|mammograph|angiograph|\bpet\b|dexa|doppler", t):
        return "Imaging"
    if re.search(r"blood|serum|plasma|\bfbc\b|full blood|urea|creatinine|electrolyte|"
                 r"liver function|\blft\b|renal function|\bcrp\b|\besr\b|glucose|ketone|"
                 r"lactate|blood gas|\babg\b|\bvbg\b|culture|serology|antibod|\bpcr\b|assay|"
                 r"thyroid function|coagulation|\binr\b|platelet|haemoglobin|hemoglobin|ferritin|"
                 r"iron studies|lipid|hba1c|troponin|\bbnp\b|natriuretic|\blab\b|laboratory|"
                 r"biochemistry|microbiology|swab|stool|faecal|fecal", t):
        return "Laboratory & blood"
    return "Targeted tests"


def non_medical_lane(title, category="", parent_title=""):
    """Non-medical lane named by what the step entails; never 'Non-medical'."""
    t = ((title or "") + " " + (parent_title or "")).lower()
    if category == "surgical" or re.search(r"\bsurgery\b|surgical|\boperation\b|operative", t):
        return "Surgical"
    if category in ("interventional", "procedural") or re.search(
            r"procedure|intervention|catheter|drainage|endoscop|intubation|ventilation|dialysis", t):
        return "Procedural / interventional"
    if category in ("fluid", "electrolyte", "glucose") or re.search(
            r"fluids?|electrolytes?|hydration|rehydration|dextrose|saline", t):
        return "Fluids & electrolytes"
    if category == "transfusion" or re.search(r"transfusion|blood products|phototherapy", t):
        return "Transfusion & blood products"
    if re.search(r"\blifestyle\b", t):
        return "Lifestyle"
    if category == "nutrition" or re.search(r"nutrition|\bdiet\b|feeding|enteral|parenteral", t):
        return "Nutrition"
    if re.search(r"rehab|physiotherapy|occupational therapy|speech.*therapy|mobility|exercise therapy", t):
        return "Rehabilitation"
    if re.search(r"psychological|psychotherapy|\bcbt\b|cognitive|counselling|counseling|"
                 r"behavioural|behavioral", t):
        return "Psychological"
    if re.search(r"lifestyle|smoking|alcohol|weight loss|\bexercise\b|sleep hygiene", t):
        return "Lifestyle"
    if category in ("monitoring", "medication review", "follow-up") or re.search(
            r"\bmonitor|observation|serial measurement", t):
        return "Monitoring"
    if re.search(r"\brefer|referral|escalat|specialist|\bicu\b|\bhdu\b|critical care|admission|\badmit\b", t):
        return "Referral & escalation"
    if category in ("prophylaxis", "vaccine", "secondary prevention", "public health") or re.search(
            r"prophylaxis|prevention|vaccin|immunisation|immunization", t):
        return "Prophylaxis / prevention"
    if category in ("supportive", "general") or re.search(
            r"supportive|general measures|\brest\b|oxygen", t):
        return "Supportive care"
    if category and category not in ("option", "treatment", "general"):
        return category.replace("_", " ").replace("-", " ").capitalize()
    return "Supportive care"



class ConditionTree:
    def __init__(self, cid, name, steps, attrs, doses, findings, class_names, names,
                 summary="", subtitle="", system=""):
        self.cid, self.name, self.steps = cid, name, steps
        self.summary, self.subtitle, self.system = summary, subtitle, system
        self.management_assignments = []  # (step, lane, class_name, known, under_class)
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
        moved = []
        for prefix in ("recognise", "diagnose"):
            ph = self.phase(prefix)
            if ph:
                moved += [x for x in self.descendants(ph) if x["kind"] == "step"
                          and x["domain"] != "pathogenesis"
                          and is_definition_step(x["title"], x["category"], self.attr(x, "group"))]
        moved_ids = {x["node_id"] for x in moved}
        self.definition_steps = [x for x in moved
                                 if not any(a["node_id"] in moved_ids for a in self.ancestors(x))]
        self.definition_moved_ids = set()
        for x in self.definition_steps:
            self.definition_moved_ids.add(x["node_id"])
            self.definition_moved_ids.update(d["node_id"] for d in self.descendants(x))
        recognise = self.phase("recognise")
        routed = [x["node_id"] for x in (self.descendants(recognise) if recognise else [])
                  if x["kind"] == "step" and (x["domain"] == "pathogenesis"
                                              or (x["ref_entity_id"] or "").startswith("ORG:"))]
        self.routed_child_ids = set(routed) | self.definition_moved_ids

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
        raw = mt_clean(s["title"])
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
                          if k["kind"] == "step" and k["node_id"] not in seen
                          and not (k["node_id"] in self.routed_child_ids
                                   and s["node_id"] not in self.routed_child_ids)][:8]:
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

    def is_generic_lane_title(self, s, lane):
        title = norm(mt_clean(s["title"]))
        return title == norm(lane) or title in GENERIC_LANE_TITLES or \
            title.startswith("gold standard investigation") or title.startswith("investigations ")

    def group(self, name, steps, label_of=None, cap=12):
        if not steps:
            return None
        if len(steps) == 1 and self.is_generic_lane_title(steps[0], name):
            leaf = self.leaf(steps[0], label=name, depth=1)
            return Branch(name, leaf.body,
                          clean_branches(name, leaf.body, leaf.subs, self.name, 1, cap=cap),
                          warn=leaf.warn)
        subs = [self.leaf(s, label=(label_of(s) if label_of else None), depth=1) for s in steps]
        return Branch(name, "", clean_branches(name, "", subs, self.name, 1, cap=cap))

    def parent_class_title(self, s):
        parent = self.by_id.get(s["parent_id"])
        if not parent or parent["parent_id"] is None:
            return None
        title = mt_clean(parent["title"])
        if norm(title) in NON_CLASS_PARENT_TITLES:
            return None
        if re.match(r"^(avoid|stop|do not|withhold|discontinue|immediate|caution)", norm(title)):
            return None
        return title or None

    def class_name_for(self, s):
        """(class lane name, class known from stored data) — mirrors Kotlin."""
        expanded = self.attr(s, "expanded_from_class")
        if expanded:
            slug = expanded.split(":", 1)[-1].replace("-", " ")
            # Kotlin model.names only holds step-referenced entities.
            step_refs = {x["ref_entity_id"] for x in self.steps}
            name = self.names.get(expanded) if expanded in step_refs else None
            if not name:
                name = next((label for label in self.class_names.get(s["ref_entity_id"] or "", [])
                             if norm(slug) in norm(label)), None)
            return (name or slug[:1].upper() + slug[1:]), True
        labels = [x for x in self.class_names.get(s["ref_entity_id"] or "", []) if x]
        if labels:
            return labels[0], True
        parent_title = self.parent_class_title(s)
        if parent_title:
            return parent_title, True
        if s["category"] in CATEGORY_CLASS_NAMES:
            return CATEGORY_CLASS_NAMES[s["category"]], False
        return "Drug treatment", False

    @staticmethod
    def is_drug_leaf(s):
        ref = s["ref_entity_id"] or ""
        return ref.startswith("DRG:") or ref.startswith("CLS:")

    def is_immediate_leaf(self, s):
        if s["node_id"] in self.neg:
            return False
        parent = self.by_id.get(s["parent_id"])
        parent_title = parent["title"] if parent and parent["parent_id"] is not None else ""
        text = (s["title"] + " " + parent_title).lower()
        return s["severity"] == "life_threatening" or bool(re.search(
            r"immediate|at once|resuscitation|abcde|life-threatening|stabilis|stabiliz|airway", text))

    def stages(self):
        stages = []  # (type_label, title, [branches])

        # 1. Definition (universal) + moved classification/staging.
        summary = clean(self.summary) or clean(self.subtitle) or clean(self.name) or self.cid
        branches = [Branch("Definition", summary[:300])]
        lanes = collections.defaultdict(list)
        for s in self.definition_steps:
            lanes[definition_lane(s["title"])].append(s)
        for name in ["Classification", "Staging", "Severity grading"]:
            b = self.group(name, lanes.get(name, []),
                           label_of=lambda s: self.meaningful_label(s))
            if b:
                branches.append(b)
        stages.append(("Definition",
                       "Definition & staging" if lanes else "Definition", branches))

        # 2. Causes (pathogenesis and definition steps routed out).
        ph = self.phase("recognise")
        groups = collections.defaultdict(list)
        if ph:
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"
                      and x["domain"] != "pathogenesis"
                      and x["node_id"] not in self.definition_moved_ids]:
                text = (s["title"] + " " + self.attr(s, "group")).lower()
                if (s["ref_entity_id"] or "").startswith("ORG:"):
                    g = "Organisms"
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
            branches.append(Branch("Precipitants", "", clean_branches(
                "Precipitants", "",
                [self.leaf(s, depth=1) for s in sorted(precipitants, key=self.label)],
                self.name, 1, cap=24), warn=True))
        for name in ["Organisms", "Causes", "Risk factors", "Classification"]:
            b = self.group(name, groups.get(name, []), cap=24,
                           label_of=lambda s: self.names.get(s["ref_entity_id"] or "", "")
                           or self.meaningful_label(s))
            if b:
                branches.append(b)
        if branches:
            stages.append(("Causes",
                           "Causes / classification" if "Classification" in groups else "Causes",
                           branches))

        # 3. Pathophysiology, grouped by parent/title.
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"
                      and x["domain"] == "pathogenesis"
                      and x["node_id"] not in self.definition_moved_ids]:
                parent = self.by_id.get(s["parent_id"])
                if parent and parent["parent_id"] is not None and \
                        not self.is_generic_lane_title(parent, "Mechanism"):
                    lane = mt_clean(parent["title"])
                elif not self.is_generic_lane_title(s, "Mechanism"):
                    lane = mt_clean(s["title"])
                else:
                    lane = "Mechanism"
                groups[lane].append(s)
            branches = [self.group(name, xs) for name, xs in groups.items()]
            branches = [b for b in branches if b]
            if branches:
                stages.append(("Pathophysiology", "Pathophysiology", branches))

        # 4. Clinical assessment: red flags first, then history/examination/etc.
        ph = self.phase("presentation")
        if ph:
            steps = [s for s in self.kids.get(ph["node_id"], []) if s["kind"] == "step"]

            def is_red_flag(s):
                return s["severity"] == "life_threatening" or bool(re.search(
                    r"(?i)red flag|danger sign|warning sign",
                    self.attr(s, "group") + " " + s["title"]))

            groups = collections.defaultdict(list)
            for s in steps:
                stored = self.attr(s, "group").strip()
                text = (stored + " " + s["title"]).lower()
                if is_red_flag(s):
                    g = "Red flags"
                elif re.search(r"\brisk\b|suicide|self.harm|safeguarding", text):
                    g = "Risk assessment"
                elif re.search(r"\bhistory\b|presenting complaint", text):
                    g = "History"
                elif re.search(r"examination|\bexam\b|\bsigns\b|vital signs|observations|"
                               r"inspection|palpation|auscultation|percussion", text):
                    g = "Examination"
                elif stored:
                    g = stored
                elif s["severity"] == "severe":
                    g = "Severe features"
                else:
                    g = "Clinical features"
                groups[g].append(s)

            def rank(name):
                if name == "Red flags":
                    return 0
                if name == "History":
                    return 1
                if name == "Examination":
                    return 2
                if name == "Risk assessment":
                    return 3
                if "cardinal" in name.lower() or "major" in name.lower():
                    return 4
                if "classic" in name.lower() or "recognition" in name.lower():
                    return 5
                if name == "Clinical features":
                    return 6
                if "minor" in name.lower():
                    return 8
                if "course" in name.lower() or "late" in name.lower():
                    return 9
                return 7

            branches = []
            for name in sorted(groups, key=rank):
                ordered = sorted(groups[name],
                                   key=lambda s: (not is_red_flag(s), s["severity"] != "severe",
                                                  s["timing_sort"], s["node_id"]))
                b = self.group(name, ordered, cap=24)
                if b:
                    branches.append(b)
            if branches:
                risk = any(re.search(r"(?i)suicid|self.harm|harm to others|risk to others|"
                                     r"safeguarding|violence risk",
                                     self.attr(s, "group") + " " + s["title"] + " " + s["detail"])
                           for s in steps)
                title = "Clinical assessment & risk" if self.system == "psychiatry" and risk \
                    else "Clinical assessment"
                stages.append(("Clinical assessment", title, branches))

        # 5. Investigations.
        ph = self.phase("diagnose")
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"
                      and x["node_id"] not in self.definition_moved_ids]:
                g = investigation_group(s["title"], s["category"])
                if g == "Targeted tests" and self.is_generic_lane_title(s, "Investigations"):
                    g = investigation_group(s["detail"], "")
                    if g in ("Differentials", "Criteria and scores"):
                        g = "Targeted tests"
                groups[g].append(s)
            branches = [self.group(name, groups.get(name, []), cap=24,
                                   label_of=lambda s: self.meaningful_label(s))
                        for name in ["Gold standard", "Immediate / serial", "Laboratory & blood",
                                     "Urine", "Imaging", "Targeted tests",
                                     "Criteria and scores", "Differentials"]]
            branches = [b for b in branches if b]
            if branches:
                stages.append(("Investigations", "Investigations", branches))

        # 6. Management: one stage, immediate -> class-first -> entailment lanes
        #    -> cautions last.
        ph = self.phase("treat")
        if ph:
            leaves = [s for s in self.descendants(ph) if s["kind"] == "step"
                      and not any(k["kind"] == "step" for k in self.kids.get(s["node_id"], []))
                      and not (s["node_id"] in self.neg and self.neg[s["node_id"]][1])]
            non_gap = [s for s in leaves if not ("(gap)" in s["detail"]
                                                 and (s["ref_entity_id"] or "").startswith("CLS:"))]
            if non_gap:
                leaves = non_gap

            def ordered(xs):
                return sorted(xs, key=lambda s: (
                    int(self.attr(s, "rank")) if self.attr(s, "rank").isdigit() else 10 ** 9,
                    s["timing_sort"], s["node_id"]))

            cautions = ordered([s for s in leaves if s["node_id"] in self.neg])
            active = [s for s in leaves if s["node_id"] not in self.neg]
            immediate = ordered([s for s in active if self.is_immediate_leaf(s)])
            rest = [s for s in active if not self.is_immediate_leaf(s)]
            branches = []

            if immediate:
                subs, by_class = [], collections.defaultdict(list)
                for s in immediate:
                    if self.is_drug_leaf(s):
                        class_name, known = self.class_name_for(s)
                        by_class[class_name].append(s)
                        self.management_assignments.append(
                            (s, "Immediate / stabilise", class_name, known, True))
                    else:
                        subs.append(self.leaf(s, label=self.meaningful_label(s), depth=1))
                for name, members in by_class.items():
                    subs.append(Branch(name, "", clean_branches(
                        name, "", [self.leaf(s, depth=2) for s in ordered(members)],
                        self.name, 2, cap=24)))
                branches.append(Branch("Immediate / stabilise", "", clean_branches(
                    "Immediate / stabilise", "", subs, self.name, 1, cap=24)))

            class_lanes = collections.defaultdict(list)
            non_medical = collections.defaultdict(list)
            for s in rest:
                if self.is_drug_leaf(s):
                    class_name, known = self.class_name_for(s)
                    class_lanes[class_name].append(s)
                    self.management_assignments.append((s, class_name, class_name, known, True))
                elif s["category"] in CATEGORY_CLASS_NAMES:
                    class_lanes[CATEGORY_CLASS_NAMES[s["category"]]].append(s)
                else:
                    parent = self.by_id.get(s["parent_id"])
                    parent_title = parent["title"] if parent and parent["parent_id"] is not None else ""
                    non_medical[non_medical_lane(s["title"], s["category"], parent_title)].append(s)

            def lane_key(item):
                name, members = item
                return (min(int(self.attr(s, "rank")) if self.attr(s, "rank").isdigit() else 10 ** 9
                            for s in members),
                        min(s["timing_sort"] for s in members), name)

            for name, members in sorted(class_lanes.items(), key=lane_key):
                xs = ordered(members)
                if len(xs) == 1 and not self.is_drug_leaf(xs[0]) and \
                        self.is_generic_lane_title(xs[0], name):
                    b = self.group(name, xs, cap=24)
                else:
                    subs = [self.leaf(s, depth=1) if self.is_drug_leaf(s)
                            else self.leaf(s, label=self.meaningful_label(s), depth=1)
                            for s in xs]
                    b = Branch(name, "", clean_branches(name, "", subs, self.name, 1, cap=24))
                if b:
                    branches.append(b)

            extra = sorted(k for k in non_medical if k not in NON_MEDICAL_ORDER)
            for name in NON_MEDICAL_ORDER + extra:
                if name in non_medical:
                    b = self.group(name, ordered(non_medical[name]), cap=24,
                                   label_of=lambda s: self.meaningful_label(s))
                    if b:
                        branches.append(b)

            if cautions:
                branches.append(Branch("Cautions", "", clean_branches(
                    "Cautions", "",
                    [self.leaf(s, depth=1) for s in sorted(cautions, key=self.label)],
                    self.name, 1, cap=24), warn=True))

            if branches:
                obstetric = self.system == "female" and any(re.search(
                    r"(?i)pregnan|fetal|foetal|\blabour\b|\blabor\b|postpartum|antenatal|obstetric",
                    s["title"]) for s in self.steps)
                if obstetric and (self.system == "emergency" or immediate):
                    title = "Immediate maternal & fetal management & escalation"
                elif obstetric:
                    title = "Maternal & fetal management"
                elif self.system == "emergency" or immediate:
                    title = "Immediate management & escalation"
                else:
                    title = "Management pathway"
                stages.append(("Management", title, branches))

        # 7. Complications: one stage, each complication a branch.
        ph = self.phase("complication")
        if ph:
            comps = sorted([s for s in self.kids.get(ph["node_id"], []) if s["kind"] == "step"],
                           key=lambda s: (s["timing_sort"], s["node_id"]))

            def complication_branch(c):
                ch = [k for k in self.kids.get(c["node_id"], []) if k["kind"] == "step"]
                cause = next((k for k in ch if k["title"] == "Caused by"), None)
                treat = [k for k in ch if k["title"] != "Caused by"]
                subs, body = [], ""
                if cause:
                    mech = [Branch("Mechanism", c["detail"][:300])] if c["detail"] and \
                        norm(c["detail"]) != norm(cause["detail"]) else []
                    subs.append(Branch("Caused by", cause["detail"], mech))
                elif c["detail"]:
                    body = clean(c["detail"])[:300]
                if treat:
                    subs.append(Branch("Management", "", clean_branches(
                        "Management", "",
                        [self.leaf(s, label=self.meaningful_label(s), depth=2) for s in treat],
                        self.name, 2, cap=24)))
                return Branch(mt_clean(c["title"]), body, subs)

            if comps:
                branches = [complication_branch(c) for c in comps[:8]]
                if len(comps) > 8:
                    branches.append(Branch("More complications", "", clean_branches(
                        "More complications", "",
                        [complication_branch(c) for c in comps[8:]],
                        self.name, 1, cap=24)))
                stages.append(("Complications", "Complications & escalation", branches))

        # 8. Recovery & follow-up.
        ph = self.phase("follow")
        if ph:
            groups = collections.defaultdict(list)
            for s in [x for x in self.descendants(ph) if x["kind"] == "step"]:
                title, text = s["title"].lower(), (s["title"] + " " + s["detail"]).lower()
                if "discharge" in title:
                    g = "Discharge"
                elif re.search(r"recovery|convalescence|return to", title):
                    g = "Recovery"
                elif title.startswith("prognosis") or re.search(r"prognosis|survival|outcome", title):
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
            branches = [self.group(name, groups.get(name, []), cap=24,
                                   label_of=lambda s: self.meaningful_label(s))
                        for name in ["Recovery", "Discharge", "Prognosis", "Monitoring",
                                     "Prevent recurrence", "Safety-net", "Follow-up"]]
            branches = [b for b in branches if b]
            if branches:
                title = "Recovery, discharge & follow-up" if \
                    ("Discharge" in groups or "Recovery" in groups) else "Recovery & follow-up"
                stages.append(("Recovery & follow-up", title, branches))

        # Central gate + omit empty (Definition is universal, never empty).
        cleaned = []
        for type_label, title, branches in stages:
            cap = 32 if type_label == "Management" else 16
            branches = clean_branches(title, "", branches, self.name, 0, cap=cap)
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
    # ORDER BY name_norm mirrors KnowledgeDb.classLabels (first label wins).
    for r in con.execute(
            "select x.src, e.canonical_name from k_edge x join k_entity e on e.entity_id=x.dst "
            "where x.rel='MEMBER_OF' and e.type='CLS' order by x.src, e.name_norm"):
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
    # Summary/subtitle/system come from the entity view, as in the app.
    conditions = {}
    for r in con.execute(
            "select cp.condition_id, e.name, e.summary, e.subtitle, e.system "
            "from care_path cp join entity e on e.id=cp.condition_id where e.type='CON'"):
        conditions[r["condition_id"]] = {
            "name": r["name"], "summary": r["summary"] or "",
            "subtitle": r["subtitle"] or "", "system": r["system"] or "",
        }
    steps_by_condition = collections.defaultdict(list)
    for r in con.execute(
            "select n.*, cp.condition_id from path_node n join care_path cp on cp.path_id=n.path_id "
            "where n.review_status != 2"):
        steps_by_condition[r["condition_id"]].append(dict(r))
    con.close()
    return conditions, steps_by_condition, attrs, doses, findings, class_names, names


def walk_with_lane(branches, lane="", parent_label="", parent_body=""):
    for b in branches:
        yield b, lane or b.label, parent_label, parent_body
        yield from walk_with_lane(b.subs, lane or b.label, b.label, b.body)


def audit(db_path):
    conditions, steps_by_condition, attrs, doses, findings, class_names, names = load(db_path)
    metrics = collections.Counter()
    block_conditions = collections.Counter()
    management_title_conditions = collections.Counter()
    management_lane_conditions = collections.Counter()
    investigation_lane_conditions = collections.Counter()
    group_conditions = collections.Counter()
    examples = {}
    for cid in sorted(conditions):
        info = conditions[cid]
        name = info["name"]
        tree = ConditionTree(cid, name, steps_by_condition.get(cid, []), attrs, doses,
                             findings, class_names, names,
                             summary=info["summary"], subtitle=info["subtitle"],
                             system=info["system"])
        stages = tree.stages()
        metrics["conditions"] += 1
        type_labels = [t for t, _, _ in stages]
        if any(t not in CANONICAL for t in type_labels):
            metrics["unknown_type_label_violations"] += 1
        order_idx = [CANONICAL.index(t) for t in type_labels if t in CANONICAL]
        if order_idx != sorted(order_idx):
            metrics["stage_order_violations"] += 1
        if any(not branches for _, _, branches in stages):
            metrics["empty_stages_rendered"] += 1
        # Universal Definition: first stage, with a stored-text summary branch.
        definition = stages[0] if stages and stages[0][0] == "Definition" else None
        if definition and any(b.label == "Definition" and b.body for b in definition[2]):
            metrics["definition_present"] += 1
        else:
            metrics["definition_missing"] += 1
        if type_labels.count("Management") > 1:
            metrics["multiple_management_stages"] += 1
        if type_labels.count("Complications") > 1:
            metrics["multiple_complications_stages"] += 1
        for type_label in set(type_labels):
            block_conditions[type_label] += 1
        for type_label, title, branches in stages:
            if type_label == "Management":
                management_title_conditions[title] += 1
                for lane in {b.label for b in branches}:
                    management_lane_conditions[lane] += 1
            if type_label == "Investigations":
                for lane in {b.label for b in branches}:
                    investigation_lane_conditions[lane] += 1
        # Class-first: drug leaves whose class is known from stored data must
        # sit under that class branch (immediate lane nests class branches).
        for _step, _lane, _class_name, known, under_class in tree.management_assignments:
            metrics["drug_treatment_leaves"] += 1
            if known:
                metrics["drug_leaves_known_class"] += 1
                if under_class:
                    metrics["drug_leaves_under_class_branch"] += 1
            else:
                metrics["drug_leaves_unknown_class"] += 1
        metrics["caution_or_precipitant_nodes"] += len(tree.neg)
        metrics["precipitant_nodes"] += sum(1 for ev in tree.neg.values() if ev[1])
        metrics["caution_nodes"] += sum(1 for ev in tree.neg.values() if not ev[1])
        seen_groups = set()
        for type_label, title, branches in stages:
            for b, lane, parent_label, parent_body in walk_with_lane(branches):
                metrics["branches"] += 1
                if norm(b.label) in FIELD_LABELS:
                    metrics["drug_field_layer_branches"] += 1
                if norm(b.label) == "non medical":
                    metrics["non_medical_label_branches"] += 1
                if b.subs:
                    seen_groups.add(b.label)
                self_norm = norm(b.label + " " + b.body)
                parent_norm = norm(parent_label + " " + parent_body)
                if self_norm and parent_norm and self_norm == parent_norm:
                    metrics["self_duplicate_branches"] += 1
                # Ranked caution: a warn branch in Management outside the
                # Cautions lane, or a ranked label inside Cautions.
                if type_label == "Management" and b.warn and lane != "Cautions":
                    metrics["ranked_caution_branches"] += 1
                if type_label == "Management" and lane == "Cautions" and \
                        re.match(r"^\d+\.", b.label):
                    metrics["ranked_caution_branches"] += 1
        for g in seen_groups:
            group_conditions[g] += 1
        if cid in EXAMPLES:
            examples[cid] = {
                "name": name,
                "stages": [f"{t}: {title}" for t, title, _ in stages],
                "top_branches": {
                    t: [b.label for b in branches] for t, _title, branches in stages
                },
                "cautions_or_precipitants": sorted(
                    tree.label(tree.by_id[i]) for i in tree.neg if i in tree.by_id),
            }
    known = metrics.get("drug_leaves_known_class", 0)
    under = metrics.get("drug_leaves_under_class_branch", 0)
    metrics["class_first_pct"] = round(100.0 * under / known, 2) if known else 100.0
    metrics["definition_pct"] = round(
        100.0 * metrics.get("definition_present", 0) / metrics["conditions"], 2) \
        if metrics.get("conditions") else 0.0
    return {
        "metrics": dict(metrics),
        "block_conditions": dict(block_conditions),
        "management_title_conditions": dict(management_title_conditions),
        "management_lane_conditions_top": dict(management_lane_conditions.most_common(40)),
        "investigation_lane_conditions": dict(investigation_lane_conditions),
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
    bad = (m.get("stage_order_violations", 0) + m.get("unknown_type_label_violations", 0)
           + m.get("empty_stages_rendered", 0) + m.get("drug_field_layer_branches", 0)
           + m.get("self_duplicate_branches", 0) + m.get("ranked_caution_branches", 0)
           + m.get("definition_missing", 0) + m.get("non_medical_label_branches", 0)
           + m.get("multiple_management_stages", 0)
           + m.get("multiple_complications_stages", 0)
           + (0 if m.get("class_first_pct", 100.0) >= 100.0 else 1))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
