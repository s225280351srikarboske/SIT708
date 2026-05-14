# SIT708 Pass Task 9.1 - Lost and Found Map Mobile App

This Android Studio app is a Java-based Lost and Found application with geo features, Google Maps, and Google Places autocomplete.

## Files Added / Updated
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/example/a9_1/MainActivity.java`
- `app/src/main/java/com/example/a9_1/CreateAdvertActivity.java`
- `app/src/main/java/com/example/a9_1/MapActivity.java`
- `app/src/main/java/com/example/a9_1/AdvertListActivity.java`
- `app/src/main/java/com/example/a9_1/DBHelper.java`
- `app/src/main/java/com/example/a9_1/Advert.java`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/res/layout/activity_create_advert.xml`
- `app/src/main/res/layout/activity_map.xml`
- `app/src/main/res/layout/activity_list.xml`
- `app/src/main/res/values/strings.xml`

## Setup
1. Open the project in Android Studio.
2. Replace `YOUR_GOOGLE_MAPS_API_KEY` in `app/src/main/AndroidManifest.xml` with your real Google Maps API key.
3. Ensure Maps SDK and Places API are enabled in Google Cloud Console.
4. Build the app.

## Testing Steps
1. Launch the app.
2. Tap `Create a new advert`.
3. Choose Lost or Found, fill all fields, tap the location field, and select a place.
4. Optionally tap `Get Current Location` to use GPS and reverse geocoding.
5. Save the advert.
6. Tap `Show all lost and found items` to verify the list.
7. Tap `Show on map` to see markers.
8. Enter a radius in km and tap `Filter Radius` to see items within your current location.

## GitHub Submission Steps
1. Commit all changed files with a clear message, for example: `Add Lost and Found Map app features`.
2. Push to your repository branch.
3. Verify the repository includes `README.md`, `app/build.gradle.kts`, `AndroidManifest.xml`, all Java files, and XML layout files.
4. Submit the repository link.
