# TerpMap

CMSC436 Android application.

## Firebase Setup

This has the Firebase config in (`app/google-services.json`).

In the [Firebase Console](https://console.firebase.google.com/):

1. Open the `terpmap-77042'
2. Make sure anonymous is enabled
3. Make sure the rules allow signed-in users to read posts and create posts

Sync gradle and then run the app
Create a post to check that it shows up.

## Google Maps Setup

The Maps API key is not committed. Each developer adds their own:

1. In the [Google Cloud Console](https://console.cloud.google.com/), pick a
   project and enable **Maps SDK for Android**.
2. Under APIs & Services → Credentials, create an API key.
3. Add this line to `local.properties` in the project root (the file is
   git-ignored):

   ```
   MAPS_API_KEY=your_key_here
   ```

4. Sync Gradle and rebuild. Without a key the app still builds, but the
   map shows as a blank grid.

Use an emulator image that includes Google Play services.
