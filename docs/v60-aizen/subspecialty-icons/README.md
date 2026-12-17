# Subspecialty SVG icons — analysis and final shapes (Aizen, 2026-12-17)

Ahmed (Goti 13, 2026-12-17 20:09 CAT): the subspecialty SVG icons are "way off"
and unusable; analyze the structure, reiterate each icon, present final shapes.

## What I found in the repo

- **There are no SVG icons in the repository at all.** Checked every branch
  (`main` 3f584bf, aizen/v60-drafts, soifon/v60-qa, and all six yamamoto/*
  branches): zero `.svg` files; the only icon asset is
  `app/src/main/res/drawable/app_icon.png`.
- The Explore UI on main (`Categories.kt`, `buildSpecialtyHome/Level`) renders
  **text-only buttons** — `specialtyButton(label)` with no icon slot. So whatever
  icon set was reviewed in the demo was never pushed; it cannot be iterated in
  place, and there is no shared grid/stroke system in the repo to match.
- Yamamoto reports the 7 main specialty icons (Internal Medicine, Paediatrics,
  Surgery, OBS&GYN, Dermatology, Psychiatry, Emergency Medicine) were redone
  from scratch in the Explore demo. Those are also not in the repo yet — they
  should land with, or before, this set so the two tiers share one system.

## Why ad-hoc icon sets read as "way off" (structure rules applied here)

1. **No common grid** — mixed viewBoxes/optical sizes make neighbours look
   unrelated. Fixed: every icon is `viewBox="0 0 24 24"`, artwork inside a
   ~2-unit safe margin.
2. **Mixed stroke weights / filled vs outline** — Fixed: stroke-only,
   `stroke-width="1.8"`, round caps/joins, `fill="none"`, single
   `currentColor` (theme/tint friendly; dots are the only filled elements).
3. **Literal anatomy at small size** — detailed organs collapse into blobs at
   20–24dp. Fixed: one bold metaphor per branch (heart+ECG, kidney bean,
   tooth, eye, uterus, pill pack, ambulance…), max ~3 strokes of detail.
4. **Near-duplicate silhouettes** — related branches must differ at a glance:
   neurology (brain) vs neurosurgery (brain + scalpel line), gynaecology
   (uterus) vs gynae-oncology (uterus + target), general surgery (scalpel) vs
   emergency surgery (scalpel + cross) vs paediatric surgery (scalpel + star),
   oncology (target) vs paediatric oncology (ribbon + star).
5. **No id mapping** — Fixed: filename = taxonomy subspecialty id exactly
   (`data-src/specialty_taxonomy.json`), so wiring is a lookup, not a rename.

## The set

50 icons: all 42 live subspecialties + the 8 to-build branches
(oncology, clinical-genetics, paediatric-nephrology, paediatric-neurology,
paediatric-emergency, general-surgery, cardiothoracic-surgery,
child-psychiatry), so nothing is missing when those branches go live.
`contact-sheet.svg` shows the whole set labelled, for Ahmed/Yamamoto/Soi Fon
visual QA.

## Wiring notes for Yamamoto

- Android: convert to vector drawables (`res/drawable/ic_sub_<id>.xml`) or
  render via a path-data table in Kotlin; the path data here uses only
  M/L/H/V/C/S/A/Z + circle/rect, all supported by Android vector paths
  (circles/rects need expanding to paths — say the word and I'll emit the
  converted set).
- Add the icon slot to `specialtyButton` (icon left of label, 22dp, tint =
  accent), keeping the label — icons support scanning, they don't replace text.
- QA (Soi Fon): check at 20dp and 24dp, light/dark tint, and that no two
  icons in the same specialty grid are confusable.
