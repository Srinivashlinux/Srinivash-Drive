# Drive Manager (starter Android app)

A YouTube/file-manager style app that signs into a Google account, browses
Drive files by category (Images / Videos / Documents), streams videos with
seek support, and uploads files.

## What's included
- **Google Sign-In** with Drive scope (`SignInManager.kt`)
- **Drive API repository** — list by category, upload, get a streamable URL (`DriveRepository.kt`)
- **Navigation drawer** with Images / Videos / Documents / Upload / Sign in-out (`MainActivity.kt`)
- **Grid browser** with thumbnails via Coil (`FileListScreen.kt`)
- **Video streaming** via ExoPlayer/Media3, using Range requests against the
  Drive `alt=media` endpoint with your OAuth token in the header — this is
  what makes playback start immediately and let you seek, instead of
  downloading the whole file first (`VideoPlayerScreen.kt`)

## Before you build
1. Finish the Google Cloud Console setup (see chat) — enable Drive API,
   configure the OAuth consent screen, and register your app's package name
   (`com.example.drivemanager`) + SHA-1 debug fingerprint under an **Android**
   OAuth client.
2. Open this folder in Android Studio (Koala or newer). Let it sync Gradle —
   this needs internet access to pull dependencies the first time.
3. Run on a device/emulator with Google Play Services (physical device is
   easiest for Google Sign-In testing).

## Notes / what to build next
- **Thumbnails**: Drive only returns `thumbnailLink` reliably for files it
  has generated a preview for. If it's null the grid shows a generic icon —
  you could swap in Glide/Coil video-frame extraction for local thumbnails.
- **Access tokens expire** (~1hr). `credential.token` in `DriveRepository`
  triggers a refresh automatically when accessed on a background thread,
  but calling it from the main thread (as in `currentAccessToken()`) will
  throw — move that call to a coroutine/IO thread before shipping.
- **Documents/Images tap action** is stubbed (`/* open document */`) — wire
  it to either an in-app viewer or an intent to open with another app via
  the streamable URL.
- **Pagination**: `listFiles` only pulls the first 100 results per category;
  add `nextPageToken` handling for large Drives.
- **Scopes**: currently requests full `DriveScopes.DRIVE` (read/write
  everything). If you only want the app to see files it created/uploaded,
  switch to `DriveScopes.DRIVE_FILE` — much easier to get past Google's
  verification review later.
- **Play Store note**: broad Drive scopes require Google's OAuth verification
  review before public release (not needed while testing with your own
  account as a "test user").
