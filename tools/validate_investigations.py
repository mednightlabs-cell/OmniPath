"""Validate the v61 medical 6A investigations registry.

Guardrails (Ahmed/Yamamoto, sections 1-7; Soi Fon QA fe44e180
conditions): every record and every reference range stays
``needs-review``; no record may claim a verified status, carry dose
fields, or state a numeric range without a dated https source.
Detail lists must explain, not just name; guideline references carry
a dated source and locator like ranges; unknown keys are rejected at
every level (schema ``additionalProperties: false`` mirror). The
registry ships empty until Yamamoto supplies the 6A/6B spec /
approved data source -- no clinical values are invented.
"""
import datetime
import json
import re
import sys
from urllib.parse import urlparse

ID_RE = re.compile(r"^INV:[a-z0-9]+(-[a-z0-9]+)*$")
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
FORBIDDEN_KEYS = {"dose", "doses", "dosage", "verified", "verified_structured"}
REGISTRY_KEYS = {"schema_version", "review_status", "investigations"}
REQUIRED = ("id", "name", "category", "specimen", "units",
            "reference_ranges", "interpretation", "alarm", "follow_up",
            "complications", "guideline_refs", "review_status")
RANGE_REQUIRED = ("population", "sex", "age_min_years", "age_max_years",
                  "low", "high", "unit", "source", "review_status")
RANGE_KEYS = set(RANGE_REQUIRED) | {"range_rationale"}
SOURCE_KEYS = {"title", "url", "accessed"}
GUIDELINE_KEYS = {"title", "url", "accessed", "locator"}
DETAIL_FIELDS = ("interpretation", "alarm", "follow_up", "complications")
SEXES = {"female", "male", "any"}
DETAIL_MIN_CHARS = 20


def _check_no_forbidden(obj, path, errors):
    if isinstance(obj, dict):
        for key, value in obj.items():
            if key.lower() in FORBIDDEN_KEYS:
                errors.append(f"{path}: forbidden key {key!r}")
            _check_no_forbidden(value, f"{path}.{key}", errors)
    elif isinstance(obj, list):
        for i, value in enumerate(obj):
            _check_no_forbidden(value, f"{path}[{i}]", errors)


def _is_number(value):
    return isinstance(value, (int, float)) and not isinstance(value, bool)


def _non_empty_str(value):
    return isinstance(value, str) and bool(value.strip())


def _check_unknown(obj, allowed, label, errors):
    for key in obj:
        if key not in allowed:
            errors.append(f"{label}: unknown key {key!r}")


def _check_source(src, label, errors, guideline=False):
    if not isinstance(src, dict):
        errors.append(f"{label}: source must be an object")
        return
    _check_unknown(src, GUIDELINE_KEYS if guideline else SOURCE_KEYS,
                   label, errors)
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
    if guideline and not _non_empty_str(src.get("locator")):
        errors.append(f"{label}: guideline locator required")


def _check_detail_list(inv, field, label, errors):
    entries = inv.get(field)
    if not isinstance(entries, list) or not entries:
        errors.append(f"{label}: {field} must be a non-empty list")
        return
    for entry in entries:
        if not _non_empty_str(entry) or len(entry.strip()) < DETAIL_MIN_CHARS \
                or " " not in entry.strip():
            errors.append(
                f"{label}: {field} entries must explain, not just name "
                f"(>= {DETAIL_MIN_CHARS} chars)")


def validate(registry):
    errors = []
    if not isinstance(registry, dict):
        return ["registry must be an object"]
    _check_unknown(registry, REGISTRY_KEYS, "$", errors)
    if registry.get("schema_version") != 1:
        errors.append("schema_version must be 1")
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
                _check_source(ref, f"{label} guideline_ref", errors,
                              guideline=True)
        ranges = inv.get("reference_ranges")
        if not isinstance(ranges, list) or not ranges:
            errors.append(f"{label}: reference_ranges must be a non-empty list")
            continue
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
            if not _non_empty_str(rng.get("population")):
                errors.append(f"{label}: range population must be non-empty")
            if rng.get("sex") not in SEXES:
                errors.append(f"{label}: range sex must be female/male/any")
            age_min, age_max = rng.get("age_min_years"), rng.get("age_max_years")
            for name, age in (("age_min_years", age_min),
                              ("age_max_years", age_max)):
                if age is not None and (not _is_number(age) or age < 0):
                    errors.append(f"{label}: {name} must be a number >= 0 or null")
            if _is_number(age_min) and _is_number(age_max) \
                    and age_min > age_max:
                errors.append(f"{label}: age_min_years must be <= age_max_years")
            if rng.get("unit") not in units:
                errors.append(f"{label}: range unit not in units")
            low, high = rng.get("low"), rng.get("high")
            for name, bound in (("low", low), ("high", high)):
                if bound is not None and not _is_number(bound):
                    errors.append(f"{label}: range {name} must be a number or null")
            if low is None and high is None:
                errors.append(f"{label}: range needs at least one bound")
            elif (low is None) != (high is None):
                if not _non_empty_str(rng.get("range_rationale")):
                    errors.append(f"{label}: one-sided range needs "
                                  "range_rationale")
            elif _is_number(low) and _is_number(high) and not low < high:
                errors.append(f"{label}: range low must be < high")
            _check_source(rng.get("source"), f"{label} range", errors)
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
