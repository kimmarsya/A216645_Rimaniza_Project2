# Project 2 — VSR & submission guide

**Important:** maximum 3 minutes, upload to YouTube as Unlisted. This is a suggested recording flow; only claim features actually tested on your device.

| Time | Show | Suggested narration (Malay-English) |
|---|---|---|
| 0:00–0:20 | LunaCycle Today | "Hi, I'm Rimaniza, A216645. LunaCycle supports SDG 3, Good Health and Well-being. My app helps users track menstrual cycles, symptoms and self-care. For Project 2, I extended Lab 5 with cloud, live API and GPS." |
| 0:20–0:49 | Calendar, Add Symptom, Mine, History, Insights, Reminder | "Here users can select dates, mark period days and record symptoms with severity. The history, health insights, profile and reminders are connected to the local Room database." |
| 0:49–1:06 | Save a record, close/reopen app offline, verify | "Even without internet, my personal records remain saved because they are stored in Room on the device." |
| 1:06–1:37 | Self Care > Nearby Care; permission; GPS source, API results and filter | "The new Nearby Care screen uses the device location sensor. Retrofit sends an approximate location to the public Overpass API, then displays nearby clinics, hospitals and pharmacies. The results are live map data, not hardcoded." |
| 1:37–2:04 | Self Care > Community, share habit, confirm sync, show console/second device | "Community Self-Care uses Firebase Authentication and Firestore. I can share a general habit, update it and remove my own post. Other connected users receive updates through a real-time listener. Private health records are never shared." |
| 2:04–2:35 | NearbyCareApi, DeviceLocationSource, CommunityViewModel and Room DAO | "In the API interface, Retrofit uses GET with the query parameter. LocationManager requests a GPS fix, and the ViewModel updates the UI through StateFlow. Firestore uses set, delete and addSnapshotListener. Room uses Entity, DAO and Database to store personal data." |
| 2:35–2:50 | Show all four pillar evidence and closing | "These additions make LunaCycle more connected while keeping the same SDG and improving the navigation flow." |

Keep recording under 3:00. If API or Firebase is not working, fix it before recording rather than showing fake results. To reduce waiting time, record separate real clips and edit out dead time.

## Live Q&A: quick code locations
- Room entities: data/entity/ (5 entity classes). DAO: data/dao/CycleDao.kt.
- Why Room? Local offline persistence, different from shared cloud data.
- Where is API? data/remote/NearbyCareApi.kt: @GET, @Query, Retrofit.Builder, buildQuery.
- Change search radius: NearbyCareRepository.RADIUS_METRES (also update the display text).
- Where is sensor? data/remote/DeviceLocationSource.kt: GPS_PROVIDER, requestLocationUpdates, permission and cancellation.
- Where are network/UI state? NearbyCareViewModel.kt, MutableStateFlow, collectAsStateWithLifecycle.
- Where is cloud? CommunityViewModel.kt: signInAnonymously, collection, set, delete, addSnapshotListener.
- What can be deleted? Individual local period dates and symptom records; user's own community post. Cloud post deletion does not delete Room data.
- Why not upload the period data? It is personal health information; Firestore is used for opt-in general community habits.
- Where are screens connected? LunaCycleApp.kt (NavHost / composable routes), SelfCareScreen.kt (entry cards), MainActivity.kt (Room repository + ViewModel creation).

## e-Portfolio / GitHub
Due 27 December 2026, 11:59 PM. Repo and portfolio title must follow:
`A216645_Rimaniza_[InstructorName]_Project2`
Replace [InstructorName] with the actual lecturer name; don't include square brackets.

- Create GitHub repository using the required name. Upload source and README (exclude local.properties, build output, google-services.json).
- Use docs/index.html as a starting portfolio. Add full name, programme, lecturer, real screenshots, actual YouTube Unlisted links for Labs 1–5 and Projects 1–2, GitHub links and genuine reflections.
- Enable GitHub Pages from the main branch /docs folder if using this repo for portfolio; verify public links in an incognito window.
- Project 2 VSR is part of portfolio (not submitted directly as VSR field).
- UKMFolio New Entry: Lab Assignment Type = Project 2; SDG Number = 3; App Name = LunaCycle; VSR Link = published e-Portfolio URL.
- All seven videos should be YouTube Unlisted. Re-upload any former Drive recordings.
- Test the Firebase demo and all links. Use the course's e-Portfolio rubric to confirm complete sections, video/screenshots, reflective depth and navigation.
