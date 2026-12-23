# v61 Phase 1 Step A — bridge release under OLD applicationId

Branch `aizen/v61-phase1-bridge-old-id` from old-ID main `9515c43`
(Soi Fon QA condition 1 on Phase 1 `f994aed5`; Ahmed 2026-12-23: clear
conditions 1+4 first, push the updated version).

This branch keeps `com.pathogenguide.app` identity and adds only the
migration bridge: `MigrationBridge.kt` + `MigrationUi.kt` in the old flat
package, Settings export/import entry points (SAF), once-only first-run
import prompt suppressed when user data exists, and Robolectric
`MigrationBridgeTest` evidence. Calculator/doses dev mode unchanged; no
clinical content changed.

Release sequence (exact remaining steps):
1. Soi Fon QA this branch + CI verify green.
2. Yamamoto merges and releases it under `com.pathogenguide.app`.
3. Let it reach users; existing users export a bundle from Settings.
4. Only then merge/distribute `aizen/v61-phase1-implementation`
   (`com.omnipath.app`), with the emulator-smoke workflow component
   updated to `com.omnipath.app/.core.MainActivity` at merge (condition 4;
   Aizen token lacks workflows permission, tree creation 403 verified
   2026-12-23).
5. Physical old-ID -> new-ID device pass during Step A QA before
   distribution; old app stays installed until each user confirms data.
