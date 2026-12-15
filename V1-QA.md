# Android v1 preview acceptance

## Scope and safety

The prior installer could weaken package/TLS verification and fetch mutable dependencies; the historical “Complete” pre-build did not establish a verifiable full transitive, offline dependency set. This branch separates packaging validation from runtime operation. Both variants package the same inert, pinned archive as data. No permission, service, provider or receiver is registered by the app for the old runtime. No app data is exported, no automation is started, and only the launcher activity is public.

The Bootstrap preview is not a live installer. The Complete preview is not the old ~225 MB runtime. The two APKs are intentionally named validation builds in the UI, and require an explicit Gradle preview flag before any asset merge. This keeps ordinary legacy publisher commands from producing those preview binaries by accident. Existing GitHub workflows were not changed or run.

## Package and smoke

- Use the commands in `README.md` for the two debug APKs. Both debug variants built locally and passed archive, signature and merged-manifest inspection. Both passed the same four JVM tests.
- The normal release check `./gradlew -PopenSiriPreview=true :app:assembleBootstrapRelease :app:assembleCompleteRelease` is blocked: AGP release lint rejected the inherited target API 28 (`ExpiredTargetSdkVersion`). No release APK was produced. Do not suppress this gate or treat the debug APKs as distribution builds.
- On a disposable test device, start each app offline. Both show an edition label; only Complete mentions its missing offline runtime. The integrity button must complete without granting permissions, opening other apps, writing user data or launching a process.
- Validation is local to the package. It verifies the archive identity, not whether its binaries run, nor whether voice, automation or provider bridges work.

## Required before any distribution

1. Verified reproducible dependency and asset manifest, including appropriate attribution, licenses and a real offline dependency set if marketed as offline.
2. Modern Android compatibility and reviewed capability boundaries before restoring any runtime. Verify network trust and input consent; keep global file access, unsolicited startup and accessibility automation out of defaults. The retained historical target level is not a store-ready policy recommendation.
3. Actual clean device tests, including both editions, install/upgrade, app state, signed package, runtime behavior if eventually restored, and a rollback plan.
4. Owner review of inherited publishing workflows before merging, tagging or pushing to a default branch. No device protection should be turned off to approve a preview.
