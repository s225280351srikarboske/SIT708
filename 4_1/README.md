# Personal Event Planner App

This Android app was created for Deakin SIT708 Pass Task 4.1. It lets a user create, view, update, and delete upcoming events using local Room database storage.

## Features

- Add events with title, category, location, date, and time.
- View all upcoming events in a RecyclerView.
- Events are sorted by nearest date/time first.
- Edit existing events with prefilled form data.
- Delete events immediately from the Room database.
- Local persistence remains after closing and reopening the app.
- Bottom navigation switches between Event List and Add Event screens.
- Validation prevents empty titles, missing dates, and past dates for new events.
- Toasts and Snackbars show save, update, delete, and validation feedback.

## Tech Stack

- Kotlin
- XML layouts
- Single Activity with Fragments
- Jetpack Navigation Component
- BottomNavigationView
- Room Persistence Library
- RecyclerView
- ViewModel and LiveData
- Kotlin Coroutines
- Material Components

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/a4_1/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── AppDatabase.kt
│   │   ├── Event.kt
│   │   └── EventDao.kt
│   ├── repository/
│   │   └── EventRepository.kt
│   ├── ui/
│   │   ├── AddEditEventFragment.kt
│   │   ├── EventAdapter.kt
│   │   └── EventListFragment.kt
│   └── viewmodel/
│       └── EventViewModel.kt
└── res/
    ├── drawable/
    ├── layout/
    ├── menu/
    ├── navigation/
    └── values/
```

## How to Run

1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Select an emulator or connected Android device.
4. Click Run.
5. Use the Add Event tab to create an event, then return to Event List to edit or delete it.

## Demo Video Checklist

1. Start on the Event List screen and show the empty state.
2. Open Add Event from the bottom navigation.
3. Try saving with an empty title to show validation.
4. Pick a future date/time, enter event details, and save.
5. Show the event in the list.
6. Add another future event with an earlier date/time to show sorting.
7. Tap edit, change a field, and save the update.
8. Delete an event and show the delete feedback.
9. Close and reopen the app to show Room persistence.

## Main Files

- `MainActivity.kt`: Hosts the NavController and BottomNavigationView.
- `Event.kt`: Room entity for event data.
- `EventDao.kt`: Database insert, update, delete, and sorted upcoming event query.
- `AppDatabase.kt`: Room database singleton.
- `EventRepository.kt`: Simple data layer between DAO and ViewModel.
- `EventViewModel.kt`: Exposes LiveData and CRUD functions to the UI.
- `EventListFragment.kt`: Displays upcoming events and handles edit/delete actions.
- `AddEditEventFragment.kt`: Handles both creating and updating events with validation.
- `EventAdapter.kt`: RecyclerView adapter for event cards.
- `nav_graph.xml`: Jetpack Navigation graph for list and add/edit screens.
- `bottom_nav_menu.xml`: Bottom navigation menu with Event List and Add Event tabs.
