"""Validate the v61 medical 6A investigations registry (schema v2).

Response to Soi Fon QA HOLD b080aaa (2026-12-25, docs/qa-6a-batches-
retrofit-2026-12-25.md on soifon/v60-qa): acceptable only as an
explicitly needs-review draft; no merge as clinically checked, and no
PASS on validator/tag removal alone. This validator therefore fences
structure only -- it cannot verify clinical truth.

Schema v2 decisions proposed for Yamamoto/Soi Fon re-QA (conditions
structure adopted per Yamamoto Pachat seq540 relay of the owner's
direct confirmation; qualitative/thresholds schema still proposal):
- result_type separates quantitative / semi-quantitative /
  qualitative / categorical / imaging / endoscopy / physiological
  results; qualitative entries are never forced into numeric bounds.
- thresholds[] is separate from reference_ranges[]: kind, explicit
  comparator (inclusivity is the comparator, never epsilon encoding
  such as <30 stored as 29), value (+ value_high for between/equivocal
  bands), unit, population/sex/age band, context, method_or_lab
  selector, dated https source with locator, needs-review.
- categorical_findings[] holds imaging/endoscopy/qualitative findings.
- conditions[] holds condition-level findings with
  criteria_variants[], each sourced, needs-review.
- fencing[] is required: where the entry does NOT apply (population,
  pregnancy/paediatric exclusions, assay/unit systems such as FEU vs
  DDU), stated explicitly rather than left implicit.
- Age bands: age_min_years is required non-null on every range and
  threshold (a null age silently applying an adult range to neonates
  was a QA blocker); consecutive bands for one selector must not leave
  an age gap unless age_gap_rationale explains it.
- Duplicate selector rows (population/sex/age/unit/method/context,
  plus kind for thresholds) are rejected, conflicting or exact -- a
  selector must pick one row. Kind is part of the threshold selector
  (Soi Fon QA HOLD f9c372e): diagnostic + equivocal + alarm bands for
  one assay/population are distinct rows, not duplicates, and their
  age bands are gap-checked per kind.
- Orphan bracket tags ([PAMJ]-style) and UNVERIFIED markers in text
  are rejected: cite a structured source or remove the line.
- Detail lists must explain in sentences, not name-only cause lists.
Guardrails unchanged: needs-review everywhere, no dose fields, no
verified status representable, unknown keys rejected at every level.
Registry ships empty; no clinical values are invented here. The
Yoruichi batch files (Pachat seq356-539) are not in this repo and are
not merged by this slice; their data errors listed in the QA doc stay
unresolved until corrected at source with dated https citations.
"""
import datetime
import json
import re
import sys
from urllib.parse import urlparse

ID_RE = re.compile(r"^INV:[a-z0-9]+(-[a-z0-9]+)*$")
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
ORPHAN_TAG_RE = re.compile(r"\[[A-Z][A-Z0-9]{2,}\]")
FORBIDDEN_KEYS = {"dose", "doses", "dosage", "verified", "verified_structured"}
REGISTRY_KEYS = {"schema_version", "review_status", "investigations"}
REQUIRED = ("id", "name", "category", "specimen", "result_type", "units",
            "reference_ranges", "thresholds", "categorical_findings",
            "conditions", "fencing", "interpretation", "alarm",
            "follow_up", "complications", "guideline_refs",
            "review_status")
RESULT_TYPES = {"quantitative", "semi-quantitative", "qualitative",
                "categorical", "imaging", "endoscopy", "physiological"}
NUMERIC_TYPES = {"quantitative", "semi-quantitative", "physiological"}
CATEGORICAL_TYPES = {"qualitative", "categorical", "imaging", "endoscopy"}
RANGE_REQUIRED = ("population", "sex", "age_min_years", "age_max_years",
                  "low", "high", "unit", "method_or_lab", "context",
                  "source", "review_status")
RANGE_KEYS = set(RANGE_REQUIRED) | {"range_rationale", "age_gap_rationale"}
THRESHOLD_REQUIRED = ("kind", "label", "comparator", "value", "unit",
                      "population", "sex", "age_min_years",
                      "age_max_years", "context", "method_or_lab",
                      "source", "review_status")
THRESHOLD_KEYS = set(THRESHOLD_REQUIRED) | {"value_high",
                                            "age_gap_rationale"}
THRESHOLD_KINDS = {"diagnostic", "treatment", "referral", "alarm",
                   "exclusion", "equivocal", "monitoring"}
COMPARATORS = {"<", "<=", ">", ">=", "=", "between"}
FINDING_KEYS = {"finding", "interpretation", "source", "review_status"}
CONDITION_KEYS = {"condition", "findings", "criteria_variants", "source",
                  "review_status"}
VARIANT_KEYS = {"name", "findings", "source", "review_status"}
SOURCE_KEYS = {"title", "url", "accessed", "locator"}
DETAIL_FIELDS = ("interpretation", "alarm", "follow_up", "complications",
                 "fencing")
SEXES = {"female", "male", "any"}
DETAIL_MIN_CHARS = 40
DETAIL_MIN_WORDS = 6


def _check_no_forbidden(obj, path, errors):
    if isinstance(obj, dict):
        for key, value in obj.items():
            if key.lower() in FORBIDDEN_KEYS:
                errors.append(f"{path}: forbidden key {key!r}")
            _check_no_forbidden(value, f"{path}.{key}", errors)
    elif isinstance(obj, list):
        for i, value in enumerate(obj):
            _check_no_forbidden(value, f"{path}[{i}]", errors)
    elif isinstance(obj, str):
        if "UNVERIFIED" in obj:
            errors.append(f"{path}: UNVERIFIED marker must be sourced "
                          "or removed")
        if ORPHAN_TAG_RE.search(obj):
            errors.append(f"{path}: orphan bracket tag must be a "
                          "structured source or removed")


def _is_number(value):
    return isinstance(value, (int, float)) and not isinstance(value, bool)


def _non_empty_str(value):
    return isinstance(value, str) and bool(value.strip())


def _explains(value):
    return (_non_empty_str(value)
            and len(value.strip()) >= DETAIL_MIN_CHARS
            and len(value.strip().split()) >= DETAIL_MIN_WORDS)


def _check_unknown(obj, allowed, label, errors):
    for key in obj:
        if key not in allowed:
            errors.append(f"{label}: unknown key {key!r}")


def _check_source(src, label, errors):
    if not isinstance(src, dict):
        errors.append(f"{label}: source must be an object")
        return
    _check_unknown(src, SOURCE_KEYS, label, errors)
    if not _non_empty_str(src.get("title")):
        errors.append(f"{label}: source title required")
    url = src.get("url", "")
    parsed = urlparse(url) if isinstance(url, str) else None
    if not parsed or parsed.scheme != "https" or not parsed.netloc:
        errors.append(f"{label}: source url must be https with a host")
    accessed = src.get("accessed", "")
    if not DATE_RE.match(str(accessed)):
        errors.append(f"{label}: source accessed must be YYYY-MM-DD")
    else:
        try:
            datetime.date.fromisoformat(accessed)
        except ValueError:
            errors.append(f"{label}: source accessed is not a real date")
    if not _non_empty_str(src.get("locator")):
        errors.append(f"{label}: source locator required")


def _check_detail_list(inv, field, label, errors):
    entries = inv.get(field)
    if not isinstance(entries, list) or not entries:
        errors.append(f"{label}: {field} must be a non-empty list")
        return
    for entry in entries:
        if not _explains(entry):
            errors.append(
                f"{label}: {field} entries must explain in a sentence, "
                f"not a name-only list (>= {DETAIL_MIN_CHARS} chars, "
                f">= {DETAIL_MIN_WORDS} words)")


def _check_age_band(row, label, errors):
    age_min, age_max = row.get("age_min_years"), row.get("age_max_years")
    if age_min is None:
        errors.append(f"{label}: age_min_years must be explicit "
                      "(null age applies the row to neonates)")
    elif not _is_number(age_min) or age_min < 0:
        errors.append(f"{label}: age_min_years must be a number >= 0")
    if age_max is not None and (not _is_number(age_max) or age_max < 0):
        errors.append(f"{label}: age_max_years must be a number >= 0 or null")
    if _is_number(age_min) and _is_number(age_max) and age_min > age_max:
        errors.append(f"{label}: age_min_years must be <= age_max_years")


def _check_selector(row, units, label, errors):
    if not _non_empty_str(row.get("population")):
        errors.append(f"{label}: population must be non-empty")
    if row.get("sex") not in SEXES:
        errors.append(f"{label}: sex must be female/male/any")
    if not _non_empty_str(row.get("context")):
        errors.append(f"{label}: context required (fencing selector)")
    if not _non_empty_str(row.get("method_or_lab")):
        errors.append(f"{label}: method_or_lab selector required")
    if row.get("unit") not in units:
        errors.append(f"{label}: unit not in units")
    _check_age_band(row, label, errors)


def _selector_key(row, extra_fields=()):
    return (row.get("population"), row.get("sex"),
            row.get("age_min_years"), row.get("age_max_years"),
            row.get("unit"), row.get("method_or_lab"),
            row.get("context")) + tuple(row.get(f) for f in extra_fields)


def _check_duplicates_and_gaps(rows, label, errors, extra_fields=()):
    # extra_fields extends the selector: thresholds pass ("kind",) so
    # diagnostic/equivocal/alarm rows sharing one assay/population
    # selector are distinct, while same-kind duplicates still reject.
    seen = {}
    for row in rows:
        if not isinstance(row, dict):
            continue
        key = _selector_key(row, extra_fields)
        if key in seen:
            errors.append(f"{label}: duplicate selector row {key!r} "
                          "(conflicting or exact; one row per selector)")
        seen[key] = row
    groups = {}
    for row in rows:
        if not isinstance(row, dict):
            continue
        gkey = (row.get("population"), row.get("sex"), row.get("unit"),
                row.get("method_or_lab"), row.get("context")) + tuple(
                    row.get(f) for f in extra_fields)
        groups.setdefault(gkey, []).append(row)
    for gkey, group in groups.items():
        bands = sorted(
            (r for r in group if _is_number(r.get("age_min_years"))),
            key=lambda r: r["age_min_years"])
        for prev, nxt in zip(bands, bands[1:]):
            prev_max = prev.get("age_max_years")
            if prev_max is None:
                errors.append(f"{label}: open-ended age band "
                              f"{prev.get('age_min_years')}+ overlaps "
                              "later bands for one selector")
            elif nxt["age_min_years"] > prev_max and not _explains(
                    nxt.get("age_gap_rationale")):
                errors.append(
                    f"{label}: age-band gap {prev_max}-{nxt['age_min_years']}y "
                    f"for selector {gkey!r} needs a band or an "
                    "age_gap_rationale sentence")


def validate(registry):
    errors = []
    if not isinstance(registry, dict):
        return ["registry must be an object"]
    _check_unknown(registry, REGISTRY_KEYS, "$", errors)
    if registry.get("schema_version") != 2:
        errors.append("schema_version must be 2")
    if registry.get("review_status") != "needs-review":
        errors.append("registry review_status must be needs-review")
    _check_no_forbidden(registry, "$", errors)
    investigations = registry.get("investigations")
    if not isinstance(investigations, list):
        errors.append("investigations must be a list")
        return errors
    seen = set()
    for inv in investigations:
        if not isinstance(inv, dict):
            errors.append("investigation must be an object")
            continue
        label = inv.get("id", "<no id>")
        _check_unknown(inv, set(REQUIRED), label, errors)
        for field in REQUIRED:
            if field not in inv:
                errors.append(f"{label}: missing {field}")
        if not ID_RE.match(str(inv.get("id", ""))):
            errors.append(f"{label}: id must match INV:slug")
        if label in seen:
            errors.append(f"{label}: duplicate id")
        seen.add(label)
        for field in ("name", "category", "specimen"):
            if not _non_empty_str(inv.get(field)):
                errors.append(f"{label}: {field} must be non-empty")
        if inv.get("review_status") != "needs-review":
            errors.append(f"{label}: review_status must be needs-review")
        result_type = inv.get("result_type")
        if result_type not in RESULT_TYPES:
            errors.append(f"{label}: result_type must be one of "
                          f"{sorted(RESULT_TYPES)}")
        units = inv.get("units")
        if not isinstance(units, list) or not units or \
                not all(_non_empty_str(u) for u in units):
            errors.append(f"{label}: units must be a non-empty list of "
                          "non-empty strings")
            units = units if isinstance(units, list) else []
        elif len(set(units)) != len(units):
            errors.append(f"{label}: units must be unique")
        for field in DETAIL_FIELDS:
            _check_detail_list(inv, field, label, errors)
        guideline_refs = inv.get("guideline_refs")
        if not isinstance(guideline_refs, list) or not guideline_refs:
            errors.append(f"{label}: guideline_refs must be a non-empty list")
        else:
            for ref in guideline_refs:
                _check_source(ref, f"{label} guideline_ref", errors)

        ranges = inv.get("reference_ranges")
        thresholds = inv.get("thresholds")
        findings = inv.get("categorical_findings")
        conditions = inv.get("conditions")
        for name, value in (("reference_ranges", ranges),
                            ("thresholds", thresholds),
                            ("categorical_findings", findings),
                            ("conditions", conditions)):
            if not isinstance(value, list):
                errors.append(f"{label}: {name} must be a list")
        ranges = ranges if isinstance(ranges, list) else []
        thresholds = thresholds if isinstance(thresholds, list) else []
        findings = findings if isinstance(findings, list) else []
        conditions = conditions if isinstance(conditions, list) else []
        if result_type in NUMERIC_TYPES and not ranges and not thresholds:
            errors.append(f"{label}: {result_type} entry needs "
                          "reference_ranges and/or thresholds")
        if result_type in CATEGORICAL_TYPES:
            if not findings:
                errors.append(f"{label}: {result_type} entry needs "
                              "categorical_findings (do not force "
                              "numeric bounds)")
            if ranges:
                errors.append(f"{label}: {result_type} entry must not "
                              "carry reference_ranges; use "
                              "categorical_findings/thresholds")

        for rng in ranges:
            if not isinstance(rng, dict):
                errors.append(f"{label}: range must be an object")
                continue
            _check_unknown(rng, RANGE_KEYS, label, errors)
            for field in RANGE_REQUIRED:
                if field not in rng:
                    errors.append(f"{label}: range missing {field}")
            if rng.get("review_status") != "needs-review":
                errors.append(f"{label}: range review_status must be needs-review")
            _check_selector(rng, units, f"{label} range", errors)
            low, high = rng.get("low"), rng.get("high")
            for name, bound in (("low", low), ("high", high)):
                if bound is not None and not _is_number(bound):
                    errors.append(f"{label}: range {name} must be a number or null")
            if low is None and high is None:
                errors.append(f"{label}: range needs at least one bound; "
                              "a one-sided threshold belongs in thresholds[]")
            elif (low is None) != (high is None):
                if not _explains(rng.get("range_rationale")):
                    errors.append(f"{label}: one-sided range needs an "
                                  "explanatory range_rationale sentence")
            elif _is_number(low) and _is_number(high) and not low < high:
                errors.append(f"{label}: range low must be < high")
            _check_source(rng.get("source"), f"{label} range", errors)
        _check_duplicates_and_gaps(ranges, f"{label} range", errors)

        for thr in thresholds:
            if not isinstance(thr, dict):
                errors.append(f"{label}: threshold must be an object")
                continue
            _check_unknown(thr, THRESHOLD_KEYS, label, errors)
            for field in THRESHOLD_REQUIRED:
                if field not in thr:
                    errors.append(f"{label}: threshold missing {field}")
            if thr.get("review_status") != "needs-review":
                errors.append(f"{label}: threshold review_status must be needs-review")
            if thr.get("kind") not in THRESHOLD_KINDS:
                errors.append(f"{label}: threshold kind must be one of "
                              f"{sorted(THRESHOLD_KINDS)}")
            if not _explains(thr.get("label")):
                errors.append(f"{label}: threshold label must explain "
                              "the boundary in a sentence")
            comparator = thr.get("comparator")
            if comparator not in COMPARATORS:
                errors.append(f"{label}: threshold comparator must be "
                              f"one of {sorted(COMPARATORS)} (explicit "
                              "inclusivity; never epsilon-encode)")
            if not _is_number(thr.get("value")):
                errors.append(f"{label}: threshold value must be a number")
            value_high = thr.get("value_high")
            if comparator == "between":
                if not _is_number(value_high) or (
                        _is_number(thr.get("value"))
                        and not thr["value"] < value_high):
                    errors.append(f"{label}: between threshold needs "
                                  "value < value_high (equivocal band)")
            elif value_high is not None:
                errors.append(f"{label}: value_high only for between "
                              "thresholds")
            _check_selector(thr, units, f"{label} threshold", errors)
            _check_source(thr.get("source"), f"{label} threshold", errors)
        _check_duplicates_and_gaps(thresholds, f"{label} threshold",
                                   errors, extra_fields=("kind",))

        for finding in findings:
            if not isinstance(finding, dict):
                errors.append(f"{label}: categorical finding must be an object")
                continue
            _check_unknown(finding, FINDING_KEYS, label, errors)
            if not _non_empty_str(finding.get("finding")):
                errors.append(f"{label}: finding must be non-empty")
            if not _explains(finding.get("interpretation")):
                errors.append(f"{label}: finding interpretation must "
                              "explain in a sentence")
            if finding.get("review_status") != "needs-review":
                errors.append(f"{label}: finding review_status must be needs-review")
            _check_source(finding.get("source"), f"{label} finding",
                          errors)

        for cond in conditions:
            if not isinstance(cond, dict):
                errors.append(f"{label}: condition must be an object")
                continue
            _check_unknown(cond, CONDITION_KEYS, label, errors)
            if not _non_empty_str(cond.get("condition")):
                errors.append(f"{label}: condition name must be non-empty")
            if cond.get("review_status") != "needs-review":
                errors.append(f"{label}: condition review_status must be needs-review")
            cond_findings = cond.get("findings")
            if not isinstance(cond_findings, list) or not cond_findings \
                    or not all(_explains(f) for f in cond_findings):
                errors.append(f"{label}: condition findings must be "
                              "explanatory sentences")
            variants = cond.get("criteria_variants")
            if not isinstance(variants, list):
                errors.append(f"{label}: criteria_variants must be a list")
            else:
                for variant in variants:
                    if not isinstance(variant, dict):
                        errors.append(f"{label}: criteria variant must be an object")
                        continue
                    _check_unknown(variant, VARIANT_KEYS, label, errors)
                    if not _non_empty_str(variant.get("name")):
                        errors.append(f"{label}: variant name must be non-empty")
                    vfindings = variant.get("findings")
                    if not isinstance(vfindings, list) or not vfindings \
                            or not all(_explains(f) for f in vfindings):
                        errors.append(f"{label}: variant findings must be "
                                      "explanatory sentences")
                    if variant.get("review_status") != "needs-review":
                        errors.append(f"{label}: variant review_status must be needs-review")
                    _check_source(variant.get("source"),
                                  f"{label} variant", errors)
            _check_source(cond.get("source"), f"{label} condition",
                          errors)
    return errors


def main(argv):
    path = argv[1] if len(argv) > 1 else "data-src/v61/investigations/registry.json"
    with open(path, encoding="utf-8") as fh:
        registry = json.load(fh)
    errors = validate(registry)
    for error in errors:
        print("ERROR:", error)
    print(f"{len(registry.get('investigations', []))} investigations, "
          f"{len(errors)} errors")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
