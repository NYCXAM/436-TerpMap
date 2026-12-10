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

The maps key isn't in the repo so you have to add it yourself.

1. Get a key from the [Google Cloud Console](https://console.cloud.google.com/) with Maps SDK for Android turned on (or ask me for mine)
2. Put this in `local.properties`:

```
MAPS_API_KEY=your_key_here
```

3. Sync gradle and run it. If the map is just a gray grid the key isn't working

Use an emulator that has Google Play on it.
