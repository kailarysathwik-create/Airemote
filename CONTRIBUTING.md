# Contributing

Bug reports, reproducible device findings, and focused improvements are welcome.

## Get started

1. Fork the repository and clone your fork.
2. Install JDK 17 and Android SDK 34 as described in the README.
3. Create a branch for your change.
4. Run `./gradlew :app:testDebugUnitTest :app:assembleDebug` from the repository root. On Windows use `gradlew.bat`.
5. Open a pull request describing the change, its motivation, and how you verified it.

## Reporting issues

Include the device and Android version, steps to reproduce, expected behavior, and actual behavior. Remove personal data from logs and screenshots. Report security issues privately using the guidance in SECURITY.md.

## Areas to help

- Add device-specific tests for camera and gesture behavior.
- Improve pairing security and connection handling.
- Connect the phone remote flow to the main navigation.
- Improve accessibility and documentation through real device testing.

Keep changes focused and include tests for behavior changes when practical.

For browser changes, run `python -m unittest discover -s tests -v`. The [demo testing guide](.github/DEMO_TESTING.md) covers hands-on checks and feedback.

Android dependency upgrades that require a newer Gradle, Android Gradle Plugin, or Kotlin version should be planned together. Review the temporary Dependabot exclusions when updating the toolchain, then rerun the Android build and tests before removing them.
