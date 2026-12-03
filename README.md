# SchoolTimetable

Android school timetable app and home-screen widget built with Kotlin and Jetpack Glance.

## Build

Pushes to `main` run GitHub Actions and produce a debug APK artifact. Download it from the workflow run's Artifacts section.

## Widget

The widget adapts to its available height: compact mode for smaller placements and a full lesson list for larger placements. Timetable data and lesson times are in `app/src/main/java/com/schooltimetable/data/Timetable.kt`.
