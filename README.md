# Podium — Spatial Speech Coach for PICO

Practice your pitch, talk, or interview answers in front of a virtual audience in XR. Podium gives you a 3D audience that faces you, a practice timer, and honest, on-device feedback on your delivery — speaking time, pauses, and vocal dynamics — with AI coaching on top.

**Entry in [Build with AI: PICO Space Program](https://pico-space-program.devpost.com/) (Best Android track).**

## What it does

- **Virtual audience**: a semicircle of animated 3D avatars (3, 6, or 9) placed around you in a volumetric stage, built with the PICO Spatial SDK's ECS (entities, transforms, GLB models loaded programmatically — no editor scenes).
- **Practice sessions**: start/stop with a live timer while the app captures 16 kHz PCM audio from the headset mic.
- **On-device delivery metrics**: speaking time vs. session time, pause detection (silences ≥ 500 ms), and vocal-dynamics analysis (volume variability), computed locally from the audio — no cloud round-trip needed.
- **AI coaching (optional)**: a coach panel that summarizes the session and, when an LLM API key is configured, generates richer feedback on structure and delivery. Falls back to fully local analysis without a key.

## Built with

- Kotlin + Jetpack Compose on the **PICO Spatial SDK 6.3.x** (Android track), BOM `com.pico.spatial:bom`.
- AI-assisted development: the codebase was designed and written by an AI coding agent ([Instinct](https://instinct.com)) directed by the entrant, iterating with real Gradle builds of the official PICO Spatial SDK samples as the reference architecture.

## Build

Requirements: JDK 17, Android SDK 35 (platform + build-tools), network access to `artifact.bytedance.com` (Volcengine Maven) for the Spatial SDK artifacts.

```bash
echo "sdk.dir=$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
```

Install on the official PICO Emulator (Windows/macOS) or a PICO OS 6 device:

```bash
pico-cli app install ./app-debug.apk -r -g && pico-cli app launch
# or: adb install -r app-debug.apk
```

## Testing status

- ✅ Builds reproducibly from a clean checkout (Gradle 8.10.2, AGP 8.8.0).
- ✅ APK packaging verified (installable `app-debug.apk`).
- ⏳ Runtime demo on the official PICO Emulator — planned; the emulator is Windows/macOS-only, so on-device/emulator footage is produced on a macOS/Windows machine, per the competition's video rules.

## License

Apache 2.0 — see [LICENSE](LICENSE). Contains sample-derived scaffolding from the PICO Spatial SDK Samples (Apache 2.0, © PICO).
