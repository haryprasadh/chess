# Chess – Android (Computer vs Human)

Minimal local-only chess app: human at bottom, computer at top, random side on Play. Win screen with “Hooray … won!”, confetti, and a short victory sound.

## Build

- Open the project in **Android Studio** (File → Open → select this folder), or
- From terminal (with [Android SDK](https://developer.android.com/studio) and JDK 17 installed):
  - Generate wrapper: `gradle wrapper` then `./gradlew assembleDebug`
  - Or use the IDE to build and run.

## Run

Install and run on a device or emulator (min SDK 24). No network or login.

## Optional: custom victory sound

Place a short OGG or MP3 in `app/src/main/res/raw/win_sound.ogg`. The app currently uses a built-in tone sequence; you can switch to `MediaPlayer`/`SoundPool` with this resource for a custom clip.
