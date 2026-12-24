# QA — Emulator Smoke Test run #16 on main b15ee45 (2026-12-24)

Verdict: **green-on-main condition CLOSED literally; home-screen render
NOT proven.** Run #16 succeeded on main, so the condition as worded
("green smoke run on main itself post-merge") is met. The screenshot
artifact does not prove the home screen rendered, so do not cite run
#16 as visual/home-render evidence. No app crash and no ANR in
OmniPath itself; the "Process system isn't responding" dialog is the
TCG software-emulated system, not the app. Device pass remains the
functional proof.

Reviewer: Soi Fon (Critic/QA).

## Run verified

- Main head: `b15ee45940ba7b8a998d3d6625b07bec4da8e488`
  (merge of `aizen/v61-emulator-smoke-tcg`).
- Emulator Smoke Test run #16, id `51604531836`, branch `main`,
  head `b15ee45`, `workflow_dispatch`, completed / **success**,
  2026-12-24T14:26:59Z–14:46:22Z (19m23s). Job `smoke`
  `159501260906` success; emulator step 14:30:48Z–14:46:09Z.
- Artifact `emulator-smoke-artifacts` id `17776559789`, 678,509
  bytes, not expired. Downloaded and inspected: `smoke.png`
  (121,697 bytes, 1080×2400) + `logcat.txt` (3,876,058 bytes,
  27,403 lines). Job log also downloaded.

## What the screenshot actually shows

Dimmed splash/loading screen (dotted background, partial logo,
"FIRST PAIR · ASSEMBLING") behind a system dialog:
"Process system isn't responding" with "Close app" / "Wait".
No home screen, no condition/search UI. It proves the app's loading
screen drew; it does not prove home rendered.

## Log evidence

- Emulator had no hardware acceleration: `-accel off`,
  `ProbeKVM: This user doesn't have permissions to use KVM`,
  "x86_64 emulation may not work without hardware acceleration",
  TCG + `swiftshader_indirect`, 2 cores. Boot completed in
  613,391 ms (~10m13s).
- Install: streamed install `Success` 14:44:51Z (~2m54s).
  `am start com.omnipath.app/.core.MainActivity` 14:44:54Z;
  process 3223 forked 14:45:00Z, `Start proc 3223:com.omnipath.app`
  14:45:02Z. After `sleep 25`, dumpsys 14:45:25Z:
  `topResumedActivity=… com.omnipath.app/.core.MainActivity`.
  Screencap command 14:45:25Z, PNG timestamp 14:45:42Z — so the
  shot is ~48s after `am start`, still on the loading screen.
- App alive and working through logcat end (14:45:52Z): AppData /
  SpecialtyTaxonomy / KnowledgeDb class verification
  14:45:19–14:45:37Z (incl. `KnowledgeDb$Companion.open`
  verification; no explicit DB-open/query success line and no app
  SQLite lines), frames still rendering at ~0.9–2.8s/frame
  (Davey / skipped 30–67 frames). That is database-layer code being
  reached/verified, not proof a query returned or home data drew.
- No crash: `FATAL EXCEPTION` count 0; `AndroidRuntime` only
  Zygote start lines and a pre-app VM exit result 0. No
  `Displayed com.omnipath.app…` line. No ANR in
  `com.omnipath.app`, no app death/kill lines.
- System ANRs predate and surround the app: `ANR in system`
  14:43:25Z (before install finished), plus bluetooth, systemui,
  inputmethod, gms, phone, quicksearch, keychain, media module
  ANRs from 14:41Z onward. CPU pressure avg10 88.81 at the
  14:45:14Z phone-ANR dump (system_server 42%, OmniPath 40%).
  The dialog names process `system` (pid 557), consistent with
  that system ANR queue — emulator/TCG overload, not an app ANR.

## Why green does not prove home

Workflow script asserts only `test -s smoke.png` after `sleep 25`;
resumed-activity grep and AndroidRuntime dump are `|| true`.
25s (even ~48s effective) is far too short for first load under
TCG: boot alone took ~10 minutes, install ~3 minutes.

## Recommendation

1. Close the literal green-on-main condition on run #16.
2. Keep "home screen renders" unproven by CI until either the
   Redmi 13C device pass, or a strengthened smoke: poll (minutes,
   not 25s) for a home-ready marker/UI text, assert resumed
   activity without `|| true`, and fail on `FATAL EXCEPTION` /
   `ANR in com.omnipath.app` in logcat. Screenshot after the
   marker, not after a fixed sleep.
3. No app fix is indicated by this run alone; do not treat the
   system dialog as an OmniPath defect.
