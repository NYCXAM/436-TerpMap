# TerpMap

CMSC436 Android application.

## Firebase Setup

This branch already includes the Firebase config (`app/google-services.json`).

In the [Firebase Console](https://console.firebase.google.com/):

1. Open the `terpmap-77042` project.
2. Go to Authentication → Sign-in method and enable Anonymous.
3. Open Realtime Database and make sure the rules allow signed-in
   users to read posts and create posts with their own `authorId`.

Then sync Gradle in Android Studio and run the app.
Create a post to check that it shows up under `/posts` in Firebase.
