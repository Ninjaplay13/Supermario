# Super Mario Coin Rush

A native Android arcade game written in Kotlin.

- Touch the left or right side of the screen to move Mario.
- Collect randomly falling coins to increase the score.
- Every 10 coins advances one level and increases coin speed.
- Tap the top-right Exit button to leave the game.

## Build
Requires Java 17 and Android SDK 35. Run `gradle assembleRelease`.
The APK is generated in `app/build/outputs/apk/release/`.

## GitHub Actions
Pushes to `main` build and upload an APK artifact retained for 7 days.
To publish a versioned GitHub Release with the APK attached, open **Actions → Android Build and Release → Run workflow**, enter version `1.0.0`, and run it.
