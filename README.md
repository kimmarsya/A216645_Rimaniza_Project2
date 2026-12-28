# LunaCycle — Project 2
**A216645 · Rimaniza · SDG 3: Good Health and Well-being**

LunaCycle helps users record menstrual dates and symptoms, understand their own cycle history and plan self-care. Project 2 extends the supplied Lab 5 project with nearby healthcare resource discovery and a community board. Predicted cycle dates are estimates, not medical advice.

## 10 screens / navigation
1. Today — cycle overview and quick actions.
2. Calendar — select dates, mark/unmark period dates, add or edit symptoms.
3. Add Symptom — severity, notes, save or replace the selected day's records.
4. Self Care — daily checklist and entry points to the new screens.
5. Mine — profile and cycle preferences.
6. Cycle History (Mine) — previous recorded cycles.
7. Health Insights (Mine) — symptom reports and history.
8. Reminder Settings (Mine / Today) — local period reminders.
9. Nearby Care (Self Care) — foreground location/GPS + live public API.
10. Community Self-Care (Self Care) — authenticated Firestore read/write/delete.

The original Lab 5 WildBerry visual identity, navigation, and existing 5 Room entities are retained. The calendar keeps editing and symptom actions together; the home page does not duplicate period history.

## Four technical pillars
| Requirement | Implementation | Main files |
|---|---|---|
| Room offline persistence | 5 entities: period, symptom, profile, self-care, reminder | `data/entity/`, `CycleDao.kt`, `LunaCycleDatabase.kt`, `CycleRepository.kt`, `CycleViewModel.kt` |
| REST API | Retrofit GET, Overpass API + Gson response models | `data/remote/NearbyCareApi.kt`, `NearbyCareViewModel.kt`, `NearbyCareScreen.kt` |
| Hardware sensor | LocationManager, fresh GPS fix; coarse network fallback with permission | `data/remote/DeviceLocationSource.kt`, `NearbyCareViewModel.kt` |
| Cloud | Firestore real-time listeners, anonymous Auth, create/replace/remove own habit | `CommunityViewModel.kt`, `CommunityScreen.kt`, `firestore.rules` |

## Run in Android Studio
1. Unzip this project, open the folder containing `settings.gradle.kts`.
2. Use the same compatible Android Studio/SDK/Gradle environment that ran Lab 5. The original Gradle 9.6.0, AGP 9.4.1, compile/target SDK 37 and Java toolchain configuration are preserved; min SDK 26. Install required SDK/toolchain in Android Studio if needed.
3. Sync Gradle. Allow it to download Retrofit, Gson, Firebase Auth and Firestore dependencies.
4. Select an emulator or physical Android device. Run the app in debug mode.
5. This Project 2 build uses application ID **com.example.a216645_rimaniza_project2** (Kotlin source package remains `com.example.a216645_rimaniza_lab1`). It installs separately from Lab 5; previous on-device Lab 5 records are not automatically copied. New records persist in Project 2's own Room database.
6. The local and Nearby Care screens do not require Firebase configuration. The community screen explicitly reports missing configuration until you perform the setup below.

## Firebase setup — required before the cloud demo
Follow Lecture 9's Firebase project + SDK/BoM + ViewModel workflow:

1. Open https://console.firebase.google.com/ and create a Firebase project (e.g. LunaCycle Project 2). Analytics is optional.
2. Add an Android app with exact registered package/application ID **com.example.a216645_rimaniza_project2**.
3. Download your own `google-services.json` and place it in **app/google-services.json** (not the project root). The Google Services plugin is applied automatically whenever that file exists. Do not use a different application's JSON file or service-account credentials.
4. In Firebase Authentication > Sign-in method, enable **Anonymous**.
5. In Firestore Database, create the default database in production mode. Select the location appropriate for your project. In Rules, copy **the entire `firestore.rules` file** and publish. Do not use unrestricted test-mode rules.
6. Sync Gradle again, rebuild and run. Self Care > Community Self-Care > Connect to community > choose habit > Share habit > Confirm.
7. Firestore Console > Data should show a collection named `community_habits`, containing your authenticated user's document ID and two fields: `habit` and `createdAt`.
8. Open a second emulator/device with the same APK/project and connect. Each installation gets its own anonymous UID; the live board should show the shared habit on both. Replace and remove a habit to demonstrate updates. Confirm cloud content in the console.

Only fixed general habit names are allowed by the security rules. A user may write/delete only the document matching their own authenticated UID. No menstrual dates, symptoms, profile details, location or device notes are uploaded. Anonymous accounts remain available on the same installation; clearing app data or uninstalling may lose access to that account, so remove your post before doing that. This is a class-project community, not a production medical service.

## GPS + API demonstration
- Self Care > Nearby Care > Use my location. Grant foreground location permission (choose **Precise** to demonstrate GPS).
- On emulator, open Extended Controls (…) > Location > set a location in a populated area and send the location. On a real phone, enable location and use a clear signal.
- The ViewModel reads one current GPS fix; network location is a fallback, displayed honestly as NETWORK when used.
- Search coordinates are rounded to three decimals before being sent to the public OpenStreetMap Overpass API. Results are sorted by approximate straight-line distance; clinic/hospital/pharmacy filters and map links work on the returned data.
- An internet connection is required, and public Overpass service can be busy or incomplete. Use Search again if a temporary error occurs. Results are not a verified medical directory or emergency locator.
- Attribution: © OpenStreetMap contributors: https://www.openstreetmap.org/copyright

## Testing checklist (perform before submission)
- [ ] Sync Gradle, build and run on Android Studio.
- [ ] Add period dates and symptom severity/notes, fully close app, reopen in airplane mode and check Calendar/Today/Mine.
- [ ] Update/remove individual period dates and symptom entries.
- [ ] Complete a self-care task, reopen and verify saved progress.
- [ ] Test navigation to all 10 screens and back.
- [ ] Grant GPS permission and observe source + live API results; verify filters and map link.
- [ ] Deny permission, turn location off and test network failure states.
- [ ] Configure Firebase, connect, share, restart and verify Firestore persistence.
- [ ] Use two installations and confirm community board updates.
- [ ] Try deleting your own post and confirm it disappears for the second user.
- [ ] Run `./gradlew testDebugUnitTest` (query and distance tests).
- [ ] Run `./gradlew connectedDebugAndroidTest` with device attached (includes Room reopen test).

**Verification status:** source integration and archive checks only; this environment cannot download Gradle or run an Android emulator. Firebase cannot be provisioned without the owner's project. Complete the above checks on your Android Studio before recording or submitting.

## References / tools
- Project 2 Guidelines and Lecture 9 Cloud Storage (course materials).
- Firebase Android setup: https://firebase.google.com/docs/android/setup
- Anonymous authentication: https://firebase.google.com/docs/auth/android/anonymous-auth
- Firestore real-time listeners: https://firebase.google.com/docs/firestore/query-data/listen
- Firestore rules: https://firebase.google.com/docs/rules/basics
- Retrofit: https://square.github.io/retrofit/
- OpenStreetMap Overpass API: https://wiki.openstreetmap.org/wiki/Overpass_API
- Android LocationManager: https://developer.android.com/reference/android/location/LocationManager
- Jetpack Compose, Navigation, ViewModel, Room, Kotlin, Firebase Firestore.
- AI assistance: ChatGPT helped plan and implement the new screens, integration, documentation and sample tests. Student must review, test and be able to explain/modify code independently.

See `docs/DEMO_AND_SUBMISSION.md` for the recording checklist, live Q&A preparation and e-Portfolio requirements. `docs/index.html` is an editable GitHub Pages portfolio starter; complete all missing links, screenshots and reflections before publishing.
