# NET SPEED PRO

This package contains:
- `web/`: responsive installable PWA for modern browsers.
- `android/`: Android Studio starter project with a WebView shell and a native bridge for available SIM/cell information.

## Web version
Deploy the contents of `web/` to an HTTPS static host. Open the site in Chrome and choose **Add to Home screen**. The real speed test uses Cloudflare's public speed-test endpoints and needs internet access.

## Android build
Open the `android/` folder in Android Studio, allow Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s). This is source code, not a prebuilt APK.

## Important Android notes
- Runtime permissions are requested for phone state and location. Users can deny them; the app must continue without radio details.
- Android carrier/cell APIs vary by OS, device and carrier. Some identifiers and 5G state may be restricted or unavailable.
- The sample native bridge reads the strongest currently reported cell record and active subscription carrier names when permitted. It does not claim to enumerate all nearby towers.
- Tower map pins are intentionally not fabricated. Integrate a vetted tower database/provider before displaying tower coordinates. Device GPS is not a tower location.
- For production, add a privacy policy, clear permission rationale, test across Android versions and devices, and review carrier/location-data regulations.

## Build an APK automatically (no local Android Studio required)
1. Create a GitHub repository and upload the contents of this package.
2. In GitHub, open **Actions** and select **Build NET SPEED PRO APK**.
3. Choose **Run workflow** (or push to the `main` branch).
4. When the workflow completes, open its run and download the `NET-SPEED-PRO-debug-APK` artifact.
5. Extract the artifact to get `app-debug.apk`, then install it on your Android phone. You may need to allow installation from that source.

The workflow creates a debug APK for testing. A release APK for public distribution should be signed with your own private signing key.
