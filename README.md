# MK MUSIFY starter

## Option A: build online (no SDK on your PC)
1. Create a private GitHub repository and upload everything in this folder, including `.github` (GitHub Desktop keeps it).
2. Open the Actions tab, pick "Build APK" and wait for it to finish.
3. Download the `mkmusify-debug` artifact, unzip it, copy the APK to your Moto G85 and open it. Allow installs from that source when Android asks.

## Option B: build on your PC (large downloads, roughly 1-2 GB)
1. Install JDK 17 and the Android "command line tools only" package. Unzip the tools to `C:\Android\cmdline-tools\latest`.
2. Run `C:\Android\cmdline-tools\latest\bin\sdkmanager "platform-tools" "platforms;android-36" "build-tools;36.0.0"`
3. Create `local.properties` here containing `sdk.dir=C\:\\Android`
4. On the phone: tap Build number 7 times, then turn on USB debugging.
5. Run `gradlew.bat installDebug`, then open MK MUSIFY. The first build downloads more and is slow.

## Test
Play a track, lock the phone, and use the lock screen controls.
