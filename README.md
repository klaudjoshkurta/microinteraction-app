# Micro Interaction

An Android reference library for small, interactive Jetpack Compose examples. Open a demo, try the gesture, then tap **Info** to see how it works. The sheet links to the Android APIs and the design reference for each example.

<img src="docs/home.png" alt="Home screen showing six demos with gesture hints" width="270">

## Explore the demos

| Demo and source code | Try it | Implementation detail |
| --- | --- | --- |
| [Duration Editor](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/durationeditor/DurationEditorScreen.kt) | Tap the pencil, replace a value and confirm. | A shared spring controls field widths, gaps and corners. |
| [Signature Pad](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/signaturepad/SignaturePadScreen.kt) | Draw, finish and reopen the pad. | The active stroke and completed paths render on separate layers. Ink stays in memory. |
| [Scribble Checklist](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/scribblechecklist/ScribbleChecklistScreen.kt) | Tap a row twice to reverse the stroke. | `PathMeasure` reveals a curve fitted to each line of text. |
| [Ink Fill Filters](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/inkfillfilters/InkFillFiltersScreen.kt) | Select both filters, then remove the first. | A moving clip changes the label color as the ink passes. Counts are sample data. |
| [Date Scrubber](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/datescrubber/DateScrubberScreen.kt) | Swipe the ruler, then tap Today. | Drag velocity and tick spacing determine the landing date. |
| [Ratio Slider](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/ratioslider/RatioSliderScreen.kt) | Drag the divider toward either edge. | Measured text widths determine when both labels move above the bars. |
| [Peel to Delete](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/peel/PeelScreen.kt) | Pull a note left past 60% and release. | A moving clip and shaded fold reveal the delete action. |
| [Liquid Volume](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/liquidvolume/LiquidVolumeScreen.kt) | Drag up or down, then lift your finger. | Drag speed sets the wave height. A damped spring settles the surface. Device audio stays unchanged. |
| [Zipper Toggle](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/zipper/ZipperScreen.kt) | Zip up to switch on or down to switch off. | Staggered teeth follow the pull, with haptic ticks during the drag. |

## Run locally

Open the repository root in Android Studio with Android SDK Platform 37 installed. Use the bundled JDK 21 for Gradle, sync the project, and run the **app** configuration on an emulator or device running Android 7.0 (API 24) or newer.

The project includes the Gradle wrapper. From the repository root in PowerShell, build and run local checks with

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To run the Compose UI tests with an emulator or device connected, use

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

On macOS or Linux, replace `.\gradlew.bat` with `./gradlew`.

## Add an interaction

1. Create a package under [ui](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/). Keep each example in up to three Kotlin files. Start with `NameScreen.kt` and add `NameUiState.kt` or `NameViewModel.kt` only when needed.
2. Add a title, short gesture hint, description and implementation notes to [strings.xml](app/src/main/res/values/strings.xml). Use the existing string arrays as examples for inline Android documentation links.
3. In [AppNavigation.kt](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/navigation/AppNavigation.kt), declare a serializable `NavKey` and add an `Interaction` to the registry. Supply a `HomeItem` with the title, hint and icon. The registry order determines the order on Home.
4. Include an `InteractionSourceCredit` for designs based on someone else’s work. Omit it for original interactions.
5. Exercise the gesture, check that the info links open, and verify both toolbar and system Back. Add focused regression tests under [androidTest](app/src/androidTest/java/com/klaudjoshkurta/microinteraction/).

Navigation 3 supplies the shared [top bar and info sheet](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/components/AppTopBar.kt). Keep navigation files in `ui.navigation`. The [theme](app/src/main/java/com/klaudjoshkurta/microinteraction/ui/theme/Theme.kt) provides Material 3 Expressive motion through `MaterialTheme.motionScheme`.
