# Release (production) signing

Production signing is separate from debug signing. The two never share a
keystore or a configuration.

## Debug

`app/debug.keystore` is committed on purpose: it is a public, non-secret
debug key so every CI debug APK installs over the previous one. It signs
debug builds only and must never sign a release.

## Release

The release keystore and its passwords are **never committed**. Supply all
four values either as environment variables (CI secrets) or in an untracked
`keystore.properties` file at the repo root (copy
`keystore.properties.example`; the real file is git-ignored):

| Variable | Meaning |
|---|---|
| `OMNIPATH_RELEASE_STORE_FILE` | Path to the release keystore file |
| `OMNIPATH_RELEASE_STORE_PASSWORD` | Keystore password |
| `OMNIPATH_RELEASE_KEY_ALIAS` | Key alias inside the keystore |
| `OMNIPATH_RELEASE_KEY_PASSWORD` | Key password |

Environment variables take precedence over `keystore.properties`.

Behaviour (`app/build.gradle.kts`):

- **All four set** — the `release` signing config is created from them and
  `assembleRelease` / `bundleRelease` produce a production-signed artifact.
- **None set** — the release build is unsigned, exactly as before this
  separation. This is the normal CI state.
- **Some set** — configuration fails immediately, naming the missing
  variables. There is no silent fallback to the debug key.

## Procedure

1. Generate the release keystore once, outside the repo, and back it up
   securely (losing it means losing the ability to update the app under the
   same identity):

   ```bash
   keytool -genkeypair -v -keystore ~/omnipath-release.keystore \
     -alias omnipath -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Provide the four values (CI secrets, or a local `keystore.properties`).
3. Build: `gradle :app:assembleRelease` (or `:app:bundleRelease`).
4. Verify the signature before distributing:

   ```bash
   apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   ```

   The certificate must be the release certificate, never
   `CN=Android Debug`.
