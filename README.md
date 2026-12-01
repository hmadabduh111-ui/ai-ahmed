# ElectroMind AI — Offline Android Assistant

**ElectroMind AI** is a 100% offline Android application (Android 10+ / API 29+, Kotlin + Jetpack Compose) specialized in electrical engineering, electronics components, circuit concepts, fault diagnostics, and measurement interpretation.

## Key Features
- **Local LLM via `llama.cpp` (JNI / C++)**: Designed for `Qwen2.5-0.5B-Instruct` quantized to `GGUF Q4_0` (< 500 MB), with phone storage `.gguf` picker, binary header validation, streaming output, Stop button, and RAM/thermal protection (tuned for devices like **LT S40**).
- **Offline SQLite FTS5 Knowledge Base**: Bilingual (Arabic RTL & English) electronics encyclopedia with automatic FTS4 fallback.
- **Deterministic Electrical Calculators**: Ohm's Law, Electrical Power, Series & Parallel Resistors, Voltage Divider & LED Resistor, and Unit Converter with strict validation.
- **Safety & Privacy**: Zero `INTERNET` permission in `AndroidManifest.xml`, no ads, no accounts, high-voltage safety warnings, and strict separation of confirmed facts vs probabilities.

## Build the APK on GitHub Actions
1. Push this entire workspace (including `.github/workflows/build-apk.yml` and `android/`) to a GitHub repository (`main` branch).
2. Open the **Actions** tab in your GitHub repository.
3. The workflow **Build ElectroMind AI Android APK** will automatically:
   - Install Android SDK 35, NDK 27, and CMake 3.22.1
   - Clone `ggml-org/llama.cpp` into `android/app/src/main/cpp/llama.cpp`
   - Run `gradle testDebugUnitTest`
   - Build `ElectroMindAI-debug-apk` (ready to install on Android 10+) and `ElectroMindAI-release-unsigned-apk`
4. Download the APK from the workflow **Artifacts** section and install it on your Android phone (e.g., LT S40).
5. Transfer a `Qwen2.5-0.5B-Instruct` `.gguf` (`Q4_0`) file to your phone and select it inside **Settings → Choose .gguf File from Storage**.
