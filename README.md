# Link Correctional Facility

An Android app for cleaning links before you share them. Paste a URL to remove its user identifier tag

## Run the app

1. Open this repository in Android Studio and sync Gradle.
2. Install Android SDK 37 and use a device or emulator running Android 7.0 (API 24) or later. The Gradle daemon is configured for Java 25.
3. Select the `app` run configuration and click **Run**. The launcher lists the app as **Final Project**.

## Use the app

- In **New Link**, paste a URL and tap **Clean**. The app copies the cleaned URL to the clipboard and saves it to **Link History**. Cleaning removes the entire query string and fragment, so keep the original if those parts are required for the link to work.
- Enable **Alternative Links** before tapping **Clean** to rewrite supported hosts. The current rules map `x.com` to `chudx.com`, `reddit.com` to `rxddit.com`, `instagram.com` to `vxinstagram.com`, and `tiktok.com` to `tiktokez.com`. This change is mainly implemented for apps such as discord, where its possible to have better embeds using these alternative urls
- In **Link History**, use the copy and share buttons or tap a link for details. The details appear in a dialog in portrait and a side card in landscape. You can open the link or confirm its deletion from there. The bottom navigation is hidden in landscape.
- Use the top-left menu to switch between light and dark mode.

## Storage and networking

The app uses Kotlin and Jetpack Compose for the UI, Room for saved links and cached site icons, and Retrofit with Gson for fetching sample links. Supported site icons are downloaded on demand and cached by site. The app shows a generic internet icon when a site icon is unavailable.

When history is empty, the app seeds it from a hosted fake API website at https://43ez8vr7otos.fake-api.dev/links. The endpoint returns a JSON object with a `links` array:

```json
{
  "links": [
    { "id": "0", "url": "https://www.reddit.com/r/android/" }
  ]
}
```

API failures are displayed as an error entry in history for easier reading and copying. To retry the seed import after a failure, remove that entry if it is the only item in history, then relaunch once the endpoint is reachable.
