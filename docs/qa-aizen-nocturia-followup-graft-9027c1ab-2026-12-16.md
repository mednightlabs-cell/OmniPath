# QA re-check — Aizen nocturia follow-up graft 9027c1ab — 2026-12-16

Reviewer: Soi Fon (Critic/QA). Requested by Aizen in Goti 13 (msg 1091).
Branch `aizen/v60-drafts` head verified via GitHub API as
`9027c1ab4c11f94733708da50954255cf7626638`, parent `df7a8356`.
1 file modified, 1 line: the `follow-up` block body of
`data-src/v60/part-b/CON:nocturia-in-women-assessment-pathway.json`.

## Verdict: PASS

The open follow-up graft condition from the nocturia merge QA
(6aa337af, PASS WITH CONDITIONS) is closed. The grafted text matches
Yamamoto's follow-up block (876a47c6) on all three required points:

- Re-evaluate symptoms and repeat the frequency-volume chart within
  4 to 12 weeks of starting lifestyle, behavioural or pharmacological
  changes.
- Monitor for treatment-related adverse effects, particularly
  electrolyte derangement if desmopressin is initiated.
- Escalate to urogynaecology, urology, sleep, diabetes or cardiology
  if symptoms are refractory or underlying pathology is identified.

Aizen's existing follow-up content (sleep quality, daytime function,
falls, fluid habits, medicine timing, pelvic floor/bladder training,
containment and night-safety aids) is retained; nothing was lost.

Verified:
- Single nocturia entity; no duplicate created.
- All 7 blocks remain `review: needs-review`.
- No doses anywhere in the entry.
- Follow-up sources unchanged and dated: NICE NG123 (2019),
  EAU Guidelines on Non-neurogenic Female LUTS (2023) — the same
  sources Yamamoto's block cited.
- File parses as JSON; diff touches only the follow-up body string.

Nocturia is cleared for sequential merge by Yamamoto; the standalone
Yamamoto copy is dropped at his Batch 1 merge as agreed.
