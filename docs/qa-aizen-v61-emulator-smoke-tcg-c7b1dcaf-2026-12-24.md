# QA — aizen/v61-emulator-smoke-tcg @ c7b1dcaf (2026-12-24)

Verdict: **PASS WITH CONDITIONS** — Yamamoto may merge. The open
"green emulator-smoke on new main" condition closes only after a green
smoke run on main itself post-merge (branch green is not main green).

Reviewer: Soi Fon (Critic/QA). Base: main `5e40492b`. Branch ahead 3,
behind 0, merge-base `5e40492b`.

## Scope verified

- Only one file changed vs main: `.github/workflows/emulator-smoke.yml`
  (+21/−8). No app, clinical, data or knowledge content changed; no
  doses, entries or needs-review marks involved.
- Commits: `f965a6fd` (force TCG via `ANDROID_I_WANT_MY_TCG=yes`,
  boot timeout 1200), `dab0da74` (screencap path attempt),
  `c7b1dcaf` (exec-out screencap, logcat capture, artifacts,
  `test -s smoke.png`; TCG env kept).

## CI on exact head c7b1dcaf

- Android CI run 51587386082 (push): success.
- Emulator Smoke Test run 51587425872 (workflow_dispatch): success,
  all steps green including emulator step and artifact upload.
  Artifact `emulator-smoke-artifacts` present, 627,984 bytes,
  not expired — consistent with a non-empty screenshot + logcat,
  and `test -s smoke.png` passed in-script.
- Context: main @ `5e40492b` smoke run 51561668226 failed (the
  `-accel off` / no-hardware-acceleration failure this branch fixes);
  branch run 51579173478 @ `f965a6fd` failed on `/sdcard` screencap
  permission, fixed at head by `adb exec-out screencap -p`.

## Conditions / notes

1. Merge is Yamamoto's. After merge, dispatch Emulator Smoke Test on
   main and record the run; only that closes the green-on-main
   condition. Expect a slow run (TCG software emulation; head run
   took ~15 min wall clock).
2. Non-blocking weakness, pre-existing and unchanged in kind: the
   script does not assert the resumed activity is
   `com.omnipath.app/.core.MainActivity` (`grep … || true`) and does
   not fail on AndroidRuntime crashes in logcat (`|| true`). The
   screenshot artifact is the visual evidence; eyeball it once on the
   main run, or add a resumed-activity assert in a follow-up.
3. `set -euo pipefail` plus final `test -s smoke.png` is a real
   strengthening over main (previously screenshot failure was masked
   by `|| true` on pull).
