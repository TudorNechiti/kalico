# Kalico 🐾

A cozy Android app for Kali and Mițura. Two parts:

- **Home:** both cats live in a little room. You can pet them, feed them (drag the bowl), clean them (rub with the sponge), play with yarn, and turn the lamp off for bedtime. Needs drop slowly over time, but never below 20%. Nothing bad ever happens; an ignored cat just looks hungry or sleepy.
- **Memories:** photos of the cats, year by year, with captions in Romanian and English.

Romanian and English are both included and can be switched in **Settings**.

## Build it

Everything works from VS Code and the terminal; Android Studio isn't needed.
You need JDK 17 and the Android SDK (both already on this PC).

```bash
./gradlew assembleRelease    # the one to send: app/build/outputs/apk/release/app-release.apk
./gradlew assembleDebug      # for testing only: app/build/outputs/apk/debug/app-debug.apk
./gradlew test               # runs the care-game rules tests
```

## The signing key (back it up!)

Every APK that Mom and Grandma get must be signed with the same key. Android refuses an update signed
with a different one, and uninstalling first loses their progress.

- The key and its password are in `Documents/Kalico-signing/`, outside this project. **Keep a copy of that
  whole folder somewhere safe** (a USB stick, a password manager). If it's lost, it can't be recreated.
- The build reads the password from `keystore.properties` in this folder (git-ignored). On a new PC, copy it
  over from the backup and correct the `storeFile` path inside.
- Without `keystore.properties`, `assembleRelease` makes an `app-release-unsigned.apk`, which won't install.

## Put it on a phone

**Option A: send the APK (no cable).** Easiest, and this is how Mom and Grandma will get it.
1. Run `./gradlew assembleRelease`, then send `app/build/outputs/apk/release/app-release.apk` to the phone (WhatsApp, Google Drive, email…).
2. Tap the file on the phone. Android asks to allow installing from that app ("unknown sources"); allow it once.
   Never send them the debug APK: it's signed with a different key, so later updates wouldn't install.
3. To update later, raise `versionCode` in `app/build.gradle.kts`, build, and send the new APK the same way.
   The cats' progress is kept.

**Option B: Wi-Fi debugging, for quick testing (Android 11+).**
1. On the phone: Settings → About phone → tap *Build number* 7 times → Developer options → **Wireless debugging** → *Pair device with pairing code*.
2. On the PC (`adb` is in `%LOCALAPPDATA%\Android\Sdk\platform-tools`):
   ```bash
   adb pair <ip>:<pair-port>      # type the 6-digit code
   adb connect <ip>:<port>
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   A phone can hold either the debug or the release app, not both; switching means uninstalling first.

**Option C: the emulator.** `emulator -avd Pixel_6`, then `adb install -r …` as above.

## Add the photos

1. Download the Google Drive folder and unzip it into `raw-photos/` (this folder is git-ignored).
   It's best to have one folder per year, e.g. `raw-photos/2016/…`. Putting **kali** or **mitura** in a
   folder or file name tags the photo with that cat; no name means "both".
2. Run:
   ```bash
   python -m pip install Pillow          # once
   python tools/prepare_photos.py
   ```
   This makes small copies (max 1600 px, location data removed) in `app/src/main/assets/memories/`
   and updates `memories.json`. Photos with no year anywhere are listed so you can sort them into a year folder.
3. Write the captions in `app/src/main/assets/memories/memories.json` (`caption_ro`, `caption_en`).
   Running the script again keeps your captions.
4. Rebuild. A random photo also hangs in the frame on the Home wall; tap it to see it big.

The photos themselves are not in git, because the GitHub repo is public. Only their list and captions
(`memories.json`) are. On another computer, put the same files in `raw-photos/` and run the script again.

## Make the cats look like Kali and Mițura

The colors are in `app/src/main/java/com/kalico/app/cats/CatProfile.kt`:
fur, belly, eyes, nose, tabby stripes, calico patches, paws and muzzle.
Kali is a calico and Mițura a brown tabby.

## Where things are

| What | File |
|---|---|
| Care-game rules (decay speeds, hearts) | `app/src/main/java/com/kalico/app/care/CareEngine.kt` |
| The drawn cats | `app/src/main/java/com/kalico/app/cats/CatDrawing.kt` |
| The room | `app/src/main/java/com/kalico/app/home/RoomScene.kt` |
| Home screen and gestures | `app/src/main/java/com/kalico/app/home/HomeScreen.kt` |
| Memories timeline and viewer | `app/src/main/java/com/kalico/app/memories/` |
| Texts (EN / RO) | `app/src/main/res/values/strings.xml`, `app/src/main/res/values-ro/strings.xml` |

## Ideas for later

- Cats walking across the phone's home screen (an Android overlay; the person has to allow "display over other apps").
- A home-screen widget showing the cats.
- Spending hearts on little things: a bow, a hat, a new cat bed.
- A gentle daily reminder ("Mițura misses you 🐾").
- Purring and meowing sounds.
