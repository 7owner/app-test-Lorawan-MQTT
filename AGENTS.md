# Repository Guidelines

## Project Structure & Module Organization
- Android app module lives in `app/` with Kotlin source in `app/src/main/java/com/example/test_mqtt_luna`.
- UI layouts are under `app/src/main/res/layout` and device-specific variants in `app/src/main/res/layout-sw600dp`.
- MQTT/IoT helpers are in `app/src/main/java/com/example/test_mqtt_luna/mqtt`.
- Test stubs exist in `app/src/test` and `app/src/androidTest`.
- ESP32 sketches are stored alongside the app in `app/src/main/java/com/example/test_mqtt_luna/esp32_test_mqtt`.

## Build, Test, and Development Commands
- `./gradlew assembleDebug` builds the debug APK.
- `./gradlew test` runs JVM unit tests.
- `./gradlew connectedAndroidTest` runs instrumentation tests on a device/emulator.
- `./gradlew lint` checks Android lint issues.

## Coding Style & Naming Conventions
- Kotlin follows standard Android Studio formatting (4-space indent, `camelCase` for variables, `PascalCase` for classes).
- XML resources use `snake_case` (e.g., `fragment_dashboard.xml`, `ic_door_24.xml`).
- Keep UI strings in `app/src/main/res/values/strings.xml`.
- Prefer descriptive IDs for views (e.g., `text_pm25_dash`).

## Testing Guidelines
- Unit tests use JUnit (`app/src/test`). Instrumentation tests use AndroidX (`app/src/androidTest`).
- Name tests with the class under test plus `Test` suffix (e.g., `MqttManagerTest`).
- Run targeted tests with `./gradlew test --tests <TestClass>`.

## Commit & Pull Request Guidelines
- Use concise commit messages in the imperative mood (e.g., “Add MQTT config screen”).
- PRs should include a short summary, testing notes, and screenshots for UI changes.
- Link related issues or tasks when available.

## Configuration & Secrets
- MQTT credentials should be edited in-app via the Configuration screen or via defaults in `MqttPreferences`.
- Avoid committing sensitive keys outside the provided sample files.
