# HTML to Chrome Test (Android)

A small experimental Android app to test whether an HTML attachment shared from WhatsApp can be handed to Android and then opened by Chrome.

This repository is separate from all other projects. It does not connect to Med List, Billmate, Med List Online, or Vercel. The app does not upload received files.

## What it tests

- Registers Android `ACTION_VIEW` handlers for `text/html` and `application/xhtml+xml`.
- Registers as an `ACTION_SEND` destination for `text/html`.
- Displays the incoming filename and content URI.
- Passes the received URI and read permission to Chrome when you tap the button.

## Important limitation

This app cannot force WhatsApp to use Android's external intent resolver. If normal WhatsApp opens an attachment internally in its own WebView and does not send an Android intent, this app cannot intercept that direct tap.

The Share-menu route may still work if WhatsApp exposes Share for the attachment and sends the file URI to Android.

## Build APK on GitHub

The GitHub Actions workflow builds the debug APK automatically whenever code is pushed to `main`. You can also start a build manually.

1. Open the repository's **Actions** tab.
2. Select **Build Android APK**.
3. Open the latest successful run.
4. Under **Artifacts**, download `html-to-chrome-test-debug-apk`.
5. Extract the ZIP and install `app-debug.apk` on your Android phone. You may need to allow installation from that download source.

The APK is a debug/test build, not a Play Store release.

## Test

### A. Android file association
1. Save an `.htm` or `.html` file on the phone.
2. Open it from a file manager.
3. If Android offers **HTML to Chrome Test**, select it.
4. Tap **Open received file in Chrome**.

### B. WhatsApp sharing
1. In normal WhatsApp, long-press an HTML attachment.
2. Choose **Share**, if available.
3. Select **HTML to Chrome Test**.
4. Check whether the app displays the filename.
5. Tap **Open received file in Chrome**.
6. Check whether the HTML page and its interactive ordering functions work.

## What to report

1. Does the test app appear in WhatsApp's Share menu?
2. Does it receive and display the filename?
3. Does Chrome open the file, or show an error?
4. Does the HTML's interactive ordering functionality still work?

The app requests no broad storage permissions and performs no network upload.
