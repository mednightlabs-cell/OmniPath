# Re-QA dose corrections v3 (seq 1558) — 2026-12-28

Scope: Yoruichi seq 1558 bundle (`dose-corrections-v3-7b80a07f.zip`,
`change-report-b4317a6f.md`) targeting `data-src/json/CNS.json` at main
`6a5b4e78`. No merge by QA. Needs-review / unverified throughout; this is
not clinical verification and not dose approval for verified status.

## Verdict: HOLD as-is — values corrected, representation must change

All dose values from the seq 1544 HOLD are now corrected and source-faithful
(below). Two structured-data blockers remain, both raised in seq 1558, plus
the uncorrected `first-line` labels. Fix those three and re-QA is a
form-only check; no value needs to change.

### Package integrity (verified independently)
- Main checked live: still `6a5b4e78`, so the stated base is exact.
- Both diffs apply cleanly in order to main `CNS.json`; the result hashes to
  `81a1be4e…`, exactly the `CNS.json` line in the bundle `SHA256SUMS`.
  All other `SHA256SUMS` entries OK.
- Only CNS15, CNS16, CNS18, CNS19 change (261 records before and after);
  the four `records/*.json` files match the corrected records exactly.
- Encoding diff: 8 strings, characters only (`â¥`→`≥`, `Ã`→`×`), no values.
  Integration order: Gin's `gin/v61-cns-ge-fix` (PASS seq 1555) fixes the
  same characters across 16 records. If that merges first, apply only
  `2-dose-corrections.diff` (rebased); do not re-apply the encoding diff.

### Values verified against cited sources
- Risperidone (autism): BNFC bands/maxima now right — 15–20 kg start
  0.25 mg max 1 mg; 20–45 kg start 0.5 mg max 2.5 mg; 45 kg+ start 0.5 mg
  max 3 mg; age 5–17, severe aggression, expert supervision, 4-day first
  increase, 2-weekly steps, 3–4 week review, 6-week stop. Following BNFC
  over the US label's <20/≥20 bands is correct for the cited source.
- Aripiprazole (autism): FDA label exact — 6–17 years, start 2 mg,
  5 then 10/15 mg, steps ≤5 mg ≥1 week apart, target 5–10 mg, max 15 mg.
  Invented weight bands gone; BNFC-no-indication note correct.
- Methylphenidate: BNFC exact — immediate release, 6–17 years, 5 mg
  1–2×/day, weekly 5–10 mg daily-total steps, 2–3 divided doses, licensed
  max 60 mg/day, specialist ceiling 2.1 mg/kg/day max 90 mg/day.
- Atomoxetine: BNFC exact — 7-day hold (not 3), maintenance 1.2 mg/kg or
  80 mg, ceilings 1.8 mg/kg and 120 mg/day, >100 mg/day unlicensed, SmPC
  100 mg maximum noted. Single morning dose or 2 divided doses stated.
- Aripiprazole (Tourette): FDA label exact — <50 kg target 5 mg max 10 mg;
  ≥50 kg day-8 target 10 mg max 20 mg; 5 mg steps ≥1 week apart; 6–18 years.
- Clonidine (both tic records): ESSTS 2.0 table 2 start 0.025 mg, range
  0.025–0.3 mg/day; Nottinghamshire sheet 25 micrograms at night, 25-microgram
  steps weekly-to-fortnightly, usually 2–3 divided doses, >200–300
  micrograms/day sedating. Off-label and BNFC-no-tic-dose stated. The
  ambiguous 3–5 micrograms/kg window correctly left out.
- Guanfacine: numeric tic dose removed, reason stated, ESSTS cited.
  Not using the superseded 2011 schedule or the BNFC ADHD schedule is right.

### Blocker 1 — total-daily amounts stored under per-dose fields
Build rendering (`tools/build_knowledge.py` `dose_unit`) turns the field
name into the displayed unit: `mgPerKgPerDose` renders `mg/kg/dose`,
`mgPerDose` renders `mg/dose`, `mcgPerDose` renders `mcg/dose`. So as
stored, the app text contradicts the description:
- Atomoxetine ≤70 kg: "0.5 mg/kg/dose … single morning dose or 2 divided
  doses (Total daily starting dose …)" — a reader/calculator taking the
  structured unit at face value doubles the daily amount when split.
- Atomoxetine ≥70 kg: same problem, `mgPerDose: 40` is a total daily amount.
- Clonidine (both records): `mcgPerDose: 25` is the total daily starting
  amount (25 micrograms at night, titrated in total-daily steps, then split
  into 2–3 doses); rendered per-dose it reads as 25 micrograms × 2–3.

Ruling: representation must change; field semantics do not preserve the
total-daily meaning. Rename to per-day fields, which the same renderer
handles correctly with no code change: `mgPerKgPerDay` → `mg/kg/day`,
`mgPerDay` → `mg/day`, `mcgPerDay` → `mcg/day`. Keep descriptions as written.
Confirm no validator/build gate rejects the new keys on the integration
branch (none found in `build_knowledge.py`/`build_v11.py` dose handling;
CI on the exact head is the proof).

### Blocker 2 — weight-band boundaries must be made exclusive
Preserving BNFC's overlapping wording in structured bands leaves two
applicable rows at exactly 20, 45 and 70 kg, with different starting doses
and maxima. The note explains it but does not resolve which row a reader or
calculator picks. Make the bands exclusive, boundary ownership:
- Risperidone: 15–<20 kg; 20–45 kg; >45 kg. (20 kg to the upper band, as in
  the US label <20/≥20; 45 kg stays in the middle band, >45 above it, as in
  the trial/label weight strata behind the maxima.)
- Atomoxetine: up to 70 kg (≤70); over 70 kg (>70), following the SmPC's
  "up to 70 kg / over 70 kg" split already cited in the record.
Keep a short note that BNFC prints overlapping ranges and the boundary
assignment follows label/SmPC strata, so the deviation is visible.

### Blocker 3 — `first-line` labels on clonidine/guanfacine
Flagged in the change report as noticed-not-changed; they render in the UI
as `• Clonidine (first-line)`. ESSTS 2.0 positions alpha-2 agonists as best
established where ADHD co-exists, not unqualified first-line for tics, and
guanfacine now has no tic dose at all. Relabel both (e.g. "alpha-2 agonist —
best supported with co-existing ADHD") in the same correction round.

## Conditions / standing
- Contraindication and monitoring lines were not reviewed in this round
  (change report says so); they stay needs-review and unverified.
- Dose rows remain unverified in `dose_validation`; development-mode
  calculation with warning is the standing Ahmed/Yamamoto arrangement, not
  verification. Human review still required before any verified status.
- Integration branch + CI green on exact head before merge; re-QA the
  three fixes above (form-only, values unchanged) before PASS.
