# Expense Tracker

## 1. Description 



Home Page Screenshot
![alt text](https://git.uwaterloo.ca/dyli/monkey/-/blob/main/uploaded%20Images%20and%20files/Screen_Shot_2026-04-03_at_11.24.23_PM.png?ref_type=heads)

### Acknowledgements
List of third party libraries used:
* JetBrains Compose Multiplatform
* AndroidX UI/runtime libaries:
  - activity-compose:1.12.2
  - appcompat:1.7.1
  - lifecycle compose/runtime 2.9.6
* AndroidX data libaries (Andriod compatibility):
  - Rooms: room-runtime, room-compiler 2.8.4
  - SQLite bundled 2.6.2
* Ktor client stack: ktor-client-core/android/java/darwin 3.3.3
* Kotlinx libraries: 
  - kotlinx-serialization-json:1.7.3, 
  - kotlinx-datetime:0.7.1
  - kotlinx-coroutines-swing:1.10.2
* Supabase Kotlin SDK (for backend Auth, database, and storage integration): 
  - auth-kt, postgrest-kt, storage-kt 
* images/PDF/files (For OCR and export data):
  - coil-compose:2.6.0
  - okio:3.17.0
  - openpdf:1.3.30
  - org.jetbrains.skia
* Testing dependencies include:
  - org.jetbrains.kotlin:kotlin-test
  - org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1

List of external source code references used:

## 2. Project Information
[Here's our Team Reflections Page](https://git.uwaterloo.ca/dyli/monkey/-/wikis/Team-Reflections)

## 3. User Guide

### Getting started
[Here's our Team Contract](/Team%20Contract)\
[Here's our Meeting Minutes](/Meeting%20Minutes)\
[Here's our Project Proposal](https://git.uwaterloo.ca/dyli/monkey/-/wikis/Project-Proposal)

This is a Kotlin Multiplatform project that supports Android, iOS, Desktop (JVM) platforms.

* [/composeApp](./composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./composeApp/src/commonMain/kotlin) is for code that's common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple's CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/iosApp](./iosApp/iosApp) contains iOS applications. Even if you're sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

#### Build and Run Android Application

To build and run the development version of the Android app, use the run configuration from the run widget
in your IDE's toolbar or build it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:assembleDebug
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:assembleDebug
  ```
  You can also select the Build Project and Rebuild Project option from your Intellij or Andriod Studio for a quicker build/rebuild
  To run the application, make sure you are in the composeApp page and click the green play button ▶︎ to the right.
  
#### Build and Run Desktop (JVM) Application

To build and run the development version of the desktop app, use the run configuration from the run widget
in your IDE's toolbar or run it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:run
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:run
  ```

#### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE's toolbar or open the [/iosApp](./iosApp) directory in Xcode and run it from there.

## 4. Design Documents
[Here's our ERD Diagram]\
[Here's our Class Diagram](https://git.uwaterloo.ca/dyli/monkey/-/blob/main/Mermaid.js?ref_type=heads)

## 5. Grading Instructions
  After you pull our changes, please do a cold boot otherwise you won't be able to log in or create account. Furthermore, if you are using school wifi, please ensure that you have hotspot enabled. The app requests sometimes gets blocked by the university.

  Additionally, in order to use the core functionality of this app (i.e. receipt scanning, tax advisor, budget categorization) you will need to create your own `local.properties` and enter your own `sdk.dir` as well as `GEMINI_API_KEY`, the latter can be created for free with any google accounts.


---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
