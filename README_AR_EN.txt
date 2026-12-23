# HIVION Remote 9800

Android Studio project for a first IR test with the HIVION 9800 FTA Full HD PVR.

## Important
The key table is based on a public archived `Hivion_SAT` LIRC configuration:
- NEC-family / NEC extended timing
- 38 kHz carrier (archive default, not measured)
- 16-bit pre-data `0x0202` followed by 16-bit key code
- Timing: header 9010/4358 us, one 615/1583 us, zero 615/432 us, trail 605 us

The archive itself says the configuration was identified from timing and was not hardware-tested, and it does not establish compatibility with the exact HIVION 9800 receiver. Treat this as a test build, not a verified remote.

## Build
1. Open this folder in Android Studio.
2. Let Gradle sync (Android Gradle Plugin 8.6.1; compile SDK 35).
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on the Redmi Note 5.
5. Grant/install normally; no root or internet permission is required.

## First test
Point the top edge of the phone toward the receiver from about 0.5–1 m.
Try `POWER` only if convenient, then `MENU`, `UP`, and `OK`.
Avoid repeatedly pressing POWER. If none respond, the exact receiver may use another Hivion-family code set or timing; we will need a capture from an original compatible remote or another code set.

The app uses Android `ConsumerIrManager`; the phone must expose an IR emitter to Android.
