# Aegis — MJ

MJ is a voice-first personal assistant for Android. Aegis is the project that builds it.

The goal is **maximum legitimate Android control**: MJ should do anything the platform
genuinely permits — place and control calls, launch and drive apps, manage device policy —
through official Android APIs, roles and permissions. It never bypasses Android security,
and when something is not possible it says so and explains what would be required.

Target device: **iQOO Neo 9 Pro**, sideloaded for personal use.

---

## Current status — Phase 1 complete (foundation)

| Area | State |
| --- | --- |
| Gradle / AGP / Kotlin / Compose build | Working |
| Compose dashboard + diagnostics UI | Working |
| Device identity diagnostics | Reads real `Build` values |
| Capability registry | Structure in place, reports honest per-capability state |
| Voice, calls, automation, device policy | **Not built yet** |

Nothing in the app is simulated. Capabilities that are not implemented report
`NOT_IMPLEMENTED` rather than being hidden, so the dashboard never overstates what MJ can do.

---

## Toolchain

Installed on this laptop, deliberately off `C:` (which had ~10 GB free):

| Component | Version | Location |
| --- | --- | --- |
| Android SDK | platform-tools 37.0.1, platform android-36, build-tools 36.1.0 | `D:\Android\Sdk` |
| Gradle | 9.7.1 | `D:\Gradle\gradle-9.7.1` |
| Gradle caches | — | `D:\Gradle\home` |
| JDK (daemon) | Temurin 21.0.11 | `C:\Program Files\Java\jdk-21.0.11` |
| AGP | 9.4.1 | — |
| Kotlin | 2.4.20 (built into AGP 9) | — |
| Compose BOM | 2026.06.01 | — |

JDK 25 is also installed and on `PATH`, but **AGP does not support it**. The daemon is
pinned to JDK 21 via `org.gradle.java.home` in `D:\Gradle\home\gradle.properties`.

AGP 9 compiles Kotlin itself, so `org.jetbrains.kotlin.android` must **not** be applied.
Only the Compose compiler plugin remains.

### Machine-specific gotcha: AF_UNIX is broken here

This machine's Windows AF_UNIX stack accepts `bind()` but rejects `connect()` with
`Invalid argument`. Java's `Selector.open()` uses an AF_UNIX socket pair, so **every**
Gradle daemon handshake fails with:

```
java.io.IOException: Unable to establish loopback connection
```

The JDK falls back to TCP loopback (which works fine here) only when the AF_UNIX *bind*
fails. So the AF_UNIX socket directory is pointed at a file instead of a directory:

```
JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=D:\Gradle\home\af-unix-disabled
```

`JAVA_TOOL_OPTIONS` is used because Gradle does not forward arbitrary `-D` flags from
`org.gradle.jvmargs` to the forked daemon JVM. It is set as a user environment variable,
so new terminals pick it up automatically. Every JVM will print
`Picked up JAVA_TOOL_OPTIONS: ...` — that line is expected.

These user environment variables are set: `ANDROID_HOME`, `GRADLE_USER_HOME`,
`GRADLE_OPTS`, `JAVA_TOOL_OPTIONS`.

---

## Building

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"
.\gradlew.bat assembleDebug
```

Run the unit tests:

```powershell
.\gradlew.bat testDebugUnitTest
```

Install on the phone (USB debugging enabled):

```powershell
D:\Android\Sdk\platform-tools\adb.exe install -r app\build\outputs\apk\debug\app-debug.apk
```

---

## API levels

- `minSdk 34` (Android 14) — lets MJ use `CallEndpoint` for call audio routing, current
  foreground-service types and modern `BiometricPrompt` without version branching.
- `compileSdk` / `targetSdk` 36 (Android 16) — the newest **stable** platform.

### Why AndroidX is not on its latest versions

API 37 exists only as a preview platform (codename CinnamonBun / CANARY); the stable SDK
repository tops out at API 36. The newest AndroidX releases — `core` 1.19.0,
`lifecycle` 2.11.0, `navigation` 2.10.x, Compose 1.12.x (BOM 2026.08.00+) — declare
`minCompileSdk=37` in their AAR metadata, so they cannot be used without compiling against
a preview platform. That would produce a preview-only APK, which is wrong for a phone in
daily use.

Each dependency is therefore pinned to the newest version whose AAR metadata declares
`minCompileSdk <= 36`, verified by reading the metadata out of the published AARs rather
than by guesswork:

| Library | Pinned | Latest | Latest requires |
| --- | --- | --- | --- |
| `androidx.core:core-ktx` | 1.18.0 | 1.19.0 | compileSdk 37 |
| `androidx.lifecycle:*` | 2.10.0 | 2.11.0 | compileSdk 37 |
| `androidx.navigation:navigation-compose` | 2.9.8 | 2.10.1 | compileSdk 37 |
| Compose BOM (ui 1.11.4, material3 1.4.0) | 2026.06.01 | 2026.09.00 | compileSdk 37 |
| `androidx.activity:activity-compose` | 1.13.0 | 1.13.0 | — already compatible |

Revisit all of these once API 37 ships as a stable platform.

---

## Architecture

Single `:app` module for now; it splits into modules once the subsystems are real.

```
com.aegis.mj
├── core/            AssistantState, Capability, CapabilityStatus, CapabilityRegistry
├── diagnostics/     DeviceInfoService, DeviceSnapshot
└── ui/              theme/, components/, screens/ (Dashboard, Diagnostics)
```

Two rules shape the design:

1. **The LLM is never the security authority.** It may only emit structured commands drawn
   from a known capability schema. It never executes shell commands or arbitrary code.
   Capability, permission, lock-state, risk and authentication checks all happen after it.
2. **Never claim success that was not verified.** Every action reports a real result;
   multi-step plans verify after each step and stop on failure rather than continuing blindly.

Dependency injection is intentionally not wired yet — Phase 1 exists to establish a green
build. It is added in Phase 2, when there are real dependencies to inject.

---

## Roadmap

Phases 1–36 are tracked in the project brief. Near-term:

| Phase | Scope |
| --- | --- |
| 1 | Project, Compose UI, diagnostics foundation ✅ |
| 2 | Full device diagnostics: roles, permissions, accessibility, device admin/owner, biometrics |
| 3 | `VoiceInteractionService` |
| 4–5 | Speech recognition, text to speech |
| 6–9 | Wake word, voice enrollment, speaker verification, voice security |
| 10–16 | Command system, fast local router, app launcher, contacts, calling, `InCallService` |

The first real milestone is end-to-end: phone locked → "Hey MJ" → voice verified →
"Call Ahmed" → call connects → "Speaker" → audio routes to speaker.

---

## Safety policy (decided before building; binding on later phases)

`AccessibilityService` is the most powerful permission on Android — it can read every
screen and act on the user's behalf, which is exactly how Android banking trojans operate.
MJ requires it for app automation, so the following limits are **design constraints, not
preferences**, and must be enforced in code rather than in prompts.

### 1. Financial apps are hard-blocked

The accessibility layer refuses to read from or act on any banking, UPI, wallet or payment
app, and on any screen presenting a password or verification-code field.

- Enforcement lives **inside the accessibility layer**, beneath the command router and the
  planner. No structured command, no LLM output, and no user phrasing can route around it.
- It is a denylist check on the foreground package plus a field-type check on the node
  tree — not a prompt instruction, because prompt instructions are not a security boundary.
- Practical note: many Indian banking and UPI apps already detect active accessibility
  services and refuse to run, so this costs almost nothing in real capability.

### 2. OTP and verification notifications require explicit consent

MJ never reads out, stores, or sends a verification code without the user confirming it in
the moment. When a notification is classified as an OTP or financial message, MJ asks what
it is for and waits for an explicit yes before doing anything with it.

Known limitation, accepted deliberately: classifying a notification requires having read it,
so the code is transiently in memory. The consent gate governs *use*, not ingestion. It
never reaches storage, logs or any model without confirmation. Tightening this to "never
subscribe to those notifications at all" remains an option.

### 3. Screen content and the LLM

Raw screen text, notification bodies and message contents are not sent to a cloud model by
default. The planner receives structured state and a capability list. Revisit only as an
explicit, separate decision.

---

## Scope boundaries

MJ will not implement lock-screen bypasses, FRP bypasses, hidden-API automation to evade
platform restrictions, or anything that presents voice recognition as equivalent to the
device credential. Voice identifies the speaker; it does not unlock private data. Sensitive
actions require real Android authentication on top of it.
