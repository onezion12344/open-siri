# Open Siri for Android: v1 packaging preview

This branch provides a local QA preview for two Android editions. It is **not an AI assistant release**: tapping **Verify archive** checks the bundled public Termux archive without extracting or running it. There is no voice capture, network permission, Accessibility service, scheduled startup, provider login, or agent runtime in either preview. The Complete edition does not include the full offline runtime.

The existing runtime source is preserved outside the build in [legacy/runtime](legacy/runtime/README.md). Those source files and the historical [WIKI](WIKI.md) describe the old prototype; they are not instructions for operating this candidate.

## Build locally

Prerequisites: Android SDK Platform 35 with Build Tools 35, Python 3 for the package check, and JDK 17 recommended (JDK 21 is also suitable for Gradle 8.10; Kotlin/Java bytecode still targets 17). Set `ANDROID_HOME` and `JAVA_HOME` to those local installations.

```sh
./scripts/download-bootstrap.sh
./gradlew -PopenSiriPreview=true :app:testBootstrapDebugUnitTest :app:testCompleteDebugUnitTest \
    :app:assembleBootstrapDebug :app:assembleCompleteDebug
python3 scripts/check_preview_apks.py \
    app/build/outputs/apk/bootstrap/debug/app-bootstrap-debug.apk \
    app/build/outputs/apk/complete/debug/app-complete-debug.apk
```

The downloader uses one pinned ARM64 [Termux release asset](https://github.com/termux/termux-packages/releases/tag/bootstrap-2026.02.12-r1%2Bapt.android-7), with a SHA-256 verified both when downloading and before Android asset merging. No Termux file is executed by the app or these checks. Linked archive rights/source obligations must be reviewed before any redistribution.

## Device smoke (disposable emulator or test device only)

Install a debug APK from this checkout using `adb install <path-to-apk>`, then launch **Open Siri Preview** in the app drawer. Without network or any special permissions, the screen should name the edition and show an integrity result after tapping **Verify archive**. Do not replace a real installation or reuse existing app data/keys. No distribution signing credentials are needed. Exact package suffixes are those from the existing Gradle editions.

See [V1-QA.md](V1-QA.md) for acceptance criteria, the unsigned package command, and the holds on release. Avoid tags, PR automation, and merges while the pre-existing deployment workflows on the default branch can publish binaries. No release or deployment was performed for this candidate.
