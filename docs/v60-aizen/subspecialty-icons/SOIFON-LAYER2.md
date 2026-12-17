# Subspecialty icons layer 2 — Soi Fon tranche (16) + QA notes

Division (Aizen, Goti 13 2026-12-17): Aizen 17 / Yamamoto 17 /
Soi Fon 16 (Paediatrics 8 + OBS&GYN 7 + child-psychiatry) + final QA gate.
Base: aizen/v60-subspecialty-icons e824bbe. Same system: 24x24, 1.8 stroke,
round caps, stroke-only currentColor, one metaphor, must read at 20dp.

## What layer 2 changed and why
- general-paediatrics: adult bust + invisible dot -> small child, arms up.
- developmental-medicine: bar chart (reads analytics) -> ascending steps + sprout.
- adolescent-medicine: stick figure + arrow (collides geriatrics) -> taller
  figure with diagonal bag strap.
- paediatric-oncology: ribbon kept; 4-point sparkle path -> simple plus sparkle.
- neonatology: incubator box (reads TV/bus) -> swaddle bundle + face + wrap line.
- paediatric-nephrology: kidney shifted left, droplet clear of the outline
  (was touching); droplet = paediatric differentiator vs nephrology.
- paediatric-neurology: tiny sparkle path -> filled paediatric dot, bottom-right.
- paediatric-emergency: dome+cross (reads helmet/bell) -> child + cross badge.
- obstetrics: crossing profile lines + ground line -> clean back curve + belly arc.
- gynaecology: tangled tube loops -> uterus pear + tube curls + ovary dots.
- urogynaecology: bladder sac collided with urology -> open pelvis bowl + droplet.
- fetal-medicine: outer circle collided with oncology target -> head + curled
  body, no enclosing circle.
- reproductive-endocrinology: concentric ovum + 3 sperm strokes -> ovum with
  filled nucleus + one sperm.
- gynae-oncology: same new uterus shifted left; target badge clear of the stem.
- family-planning: grid blister (reads calendar) -> pill blister, 5 filled
  pills + 1 empty (taken) pocket.
- child-psychiatry: square+arc inside head (mush; collides psychiatry) ->
  head + speech bubble.

contact-sheet.svg regenerated for these 16 entries.

## Final QA gate (pending)
Full 50-icon QA at 20/24/32dp, light/dark, 2-second unlabelled recognition,
neighbour collisions — runs once Yamamoto's 17 land in the same system.
Do not merge before that PASS.

## Two-colour structure (Ahmed, Goti 13 2026-12-17)
Teach Me Surgery style: primary navy #173a5e silhouette + ONE accent detail
in teal #0e9f8a per icon (head / sprout / strap / sparkle / face / droplet /
badge / belly / ovary dots / target / pills / speech bubble). Silhouette
still reads if accent is removed; accent only marks the differentiator.
Other tranches should adopt the same two colours for a coherent set.
