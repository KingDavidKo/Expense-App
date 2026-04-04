# Expense Tracker

## 1. Description 

## 2. Project Information

## 3. User Guide

## 4. Design Documents

## 5. Grading Instructions
  After you pull our changes, please do a cold boot otherwise you won't be able to log in or create account. Furthermore, if you are using school wifi, please ensure that you have hotspot enabled. The app requests sometimes gets blocked by the university.

  Additionally, in order to use the core functionality of this app (i.e. receipt scanning, tax advisor, budget categorization) you will need to create your own `local.properties` and enter your own `sdk.dir` as well as `GEMINI_API_KEY`, the latter can be created for free with any google accounts.


## Getting started
[Here's our Team Contract](/Team%20Contract)\
[Here's our Meeting Minutes](/Meeting%20Minutes)\
[Here's our Project Proposal](https://git.uwaterloo.ca/dyli/monkey/-/wikis/Project-Proposal)\
[Here's our UML Diagram](https://git.uwaterloo.ca/dyli/monkey/-/blob/main/Mermaid.js?ref_type=heads)



This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM).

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

### Build and Run Android Application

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
  
### Build and Run Desktop (JVM) Application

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

### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE's toolbar or open the [/iosApp](./iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
