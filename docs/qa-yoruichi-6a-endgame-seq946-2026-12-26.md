# QA Yoruichi 6A endgame package seq946 — 2026-12-26

Verdict: HOLD for integration/merge; accepted as needs-review end package of record. No PASS, no merge.

Package: `6A-19-batches-phase2-95b9d11c.zip`, audit `6A-audit-phase1-2-27d8155f.csv` (871 rows), still-single list (10 claimed). Compared line-by-line against deduped package seq928 (`b1bc664f`, 3,066 supported / 860 [UNVERIFIED]).

## Counts exact

- 19 batches, 186 tests, 816/816 conditions needs-review.
- Supported labelled lines 3,226 = Diagnosis basis 976, What it means 879, Why it happens 738, Distinguish 633. Zero [UNVERIFIED] labelled lines remain. Per-batch supported totals match the seq946 table exactly.
- Audit reconciles: 160 verified (75 Diagnosis basis, 85 What it means) + 700 removed unverified (Distinguish 306, Why 163, Diagnosis 116, What 115) + 10 second-source + 1 duplicate removal = 871. Arithmetic: 860 − 160 sourced = 700 cut.
- Every audit old_line was present in the prior package; every verified new_line is present in the end package; no removed line survives.

## Deletions justified mechanically, with coverage cost declared

- Diff prior→end: 861 lines removed = 860 [UNVERIFIED] labelled lines (700 cut + 160 replaced by sourced rewrites) + 1 unlabelled duplicate ("Wide QRS", T110). No supported line was deleted. 160 lines added, all sourced rewrites. So the cut removed exactly what the owner's decision specified and nothing verified.
- Cost: detail-lists coverage thinned sharply. Conditions now missing a label: Distinguish 258/816 (was 5), Why it happens 158 (was 10), What it means 82 (was 4), Diagnosis basis 79 (was 4); 58 conditions have ≤2 labelled lines; 93 GAP lines remain. This is honest absence, not filler, but the package no longer meets the every-block-explains rule across presentations/diagnosis/treatment. Integration as complete detail-lists content is not cleared; either Ahmed accepts the thinned coverage as known limitation for a needs-review registry, or a refill round targets missing labels.
- Short supported lines: 7 under 60 chars, 211 under 80 (e.g. "Why it happens: rare, about 1% of adult cancers"). Evidenced but thin; detail-lists spot-fix still open.

## Evidence backing

- 3,243 evidence rows; 3,224/3,226 supported lines match an evidence row exactly, each with saved sentence + URL. The 2 exceptions are the declared T34/T38 tag mismatches, and both are backed: T34 normal-lactate Distinguish line tagged [LASP], evidence row tagged [SPLACT], same NBK470202; T38 tumour-lysis What line tagged [TLSSP], evidence row [SPTLS], NBK518985. Fix tags to match; no content issue.
- 0 dangling citation tags in findings.
- Sample: 12 random verified lines checked against saved sentences — all faithful (DKA euglycaemic, pneumonia opacities, PCOS follicles, bowel obstruction CT, neurobrucellosis 5–10%, CA19-9, carotid, aneurysm, malaria repeat films, central hypothyroidism free T4, pseudo-Cushing, small-bowel adenocarcinoma). 10 random deleted lines all genuinely [UNVERIFIED] drafts (name-only or support-not-confirmed), none a verified loss.

## T110 resolved

Pair 1 resolved as claimed: sourced QRS-duration line added ("standard QRS under 120 ms, usually 60 to 100 ms" [ECGSP]), duplicate "Wide QRS" summary removed, unverified Distinguish/Diagnosis lines cut, GAP declared for hyperkalaemia pattern. Entry now has What/Why/Distinguish, no Diagnosis basis.

## Single-source: claimed 10, strict recount 11, composition differs

Under the findings-evidence distinct-document rule (a second source counts only when a saved sentence backs a line; same document via two URL paths counts once):

- Claimed list includes Warm AIHA (T8) and Pre-eclampsia (T39), but both now have two backing documents (AIHAR PMC6246027 Diagnosis line; NICE NG133 protein:creatinine Diagnosis line). Their GAP lines saying second source still needed are stale.
- Not in claimed list but single-backed: Dietary B12 deficiency (T6, [NG239] tag on a line but no saved NG239 sentence), Phenytoin monitoring (T49, [SPSPHEN] tag only), Sjogren syndrome (T71, [PMC-5650478] tag on findings line, saved sentence only in criteria evidence).
- Lymphopenia (T1) correctly single: MERCKL and R4N204 are the same Merck article via two paths.
- Strict single-backed set = 11: Lymphopenia, Acute blood loss, CKD, Malignancy, Conditions that lower ESR, Dietary B12 deficiency, Anti-c, Causes of loss, Secondary low calcium/potassium, Phenytoin monitoring, Sjogren syndrome. Ahmed's decision should be taken on this corrected set; Yoruichi to confirm or name which tag-only/criteria backing she counts and why, and clear stale GAP lines.

## Blockers before PASS/integration

1. Ahmed decision on the corrected 11 single-backed entries (accept single-source needs-review, source further, or drop).
2. Detail-lists coverage after the cut (258 missing Distinguish etc.) accepted explicitly as limitation or refilled; thin short lines spot-fixed.
3. T34/T38 tag alignment; stale GAP lines on Warm AIHA / Pre-eclampsia removed; single-source list corrected.
4. Human clinical review before any verified status; everything stays needs-review.

No merge performed.
