# Android Project - *My Water Tracker*

Submitted by: **Muketoi Celestino**

**My Water Tracker** is a health metrics app that allows users to track their water intake during the day 

## Required Features

The following **required** functionality is completed:

- [x] **At least one health metric is tracked (based on user input)**
  - Chosen metric(s): `Water Intake`
- [x] **There is a "create entry" UI that prompts users to make their daily entry**
- [x] **New entries are saved in a database and then updated in the RecyclerView**
- [x] **On application restart, previously entered entries are preserved (i.e., are *persistent*)**
 
The following **optional** features are implemented:

- [x] **Create a UI for tracking averages and trends in metrics**
  - A Trends screen with a 7-day bar chart, daily average, best day, day streak and a week-over-week comparison
- [x] **Improve and customize the user interface through styling and coloring**
  - Material 3 theme with a water-blue palette, cards, floating action button, outlined inputs, and a dark mode
- [x] **Implement orientation responsivity**
  - The main screen has a dedicated landscape layout (goal card beside the history list)
- [ ] **Add a daily photo feature**

The following **additional** features are implemented:

- [x] **Daily goal with progress** - set your own goal (default 64 oz) as a typed amount or as a number of cups or any of your containers (e.g. 3 x Pink Owala), and see today's progress on the main screen
- [x] **Containers** - add your own bottles, cups and glasses with a nickname and a size (e.g. "Pink Owala, 24 oz"), then pick one from a dropdown and log how much you drank - a whole bottle, several, or part of one (1/4, 1/3, 1/2, 2/3, 3/4, or type your own like 1 1/2)
- [x] **oz / ml toggle** - tap the unit button in the toolbar to switch every amount, the goal and the trends between ounces and millilitres (amounts are stored in ml, so nothing is lost); the goal card also shows the goal in oz, ml and cups at a glance
- [x] **Input validation** - empty or non-numeric amounts are rejected; the amount is stored as a number
- [x] **Time picker** - choose when you drank, instead of typing the time
- [x] **Database migrations** - Room v1 to v2 and v2 to v3 keep existing entries (and the saved goal) when upgrading
- [x] **Unit tests** for the trends calculations, unit conversions and partial-amount parsing (`StatsTest`, `VolumeTest`, `QuantityTest`)
- [x] **Splash screen and app icon** - a water-drop logo shows while the app starts (light and dark variants) and replaces the default launcher icon

## Video Walkthrough

Here's a walkthrough of implemented user stories:

<img src='walkthrough.gif' title='Video Walkthrough' width='' alt='Video Walkthrough' />

<!-- Replace this with whatever GIF tool you used! -->
GIF created with LiceCap  
<!-- Recommended tools:
[Kap](https://getkap.co/) for macOS
[ScreenToGif](https://www.screentogif.com/) for Windows
[peek](https://github.com/phw/peek) for Linux. -->

## Notes

Updates since the first version:

- Fixed saving: entries are now validated, saved from an app-wide coroutine scope (so closing the screen can't cancel the write), and the add screen returns to the list instead of stacking a new copy of it.
- Amount is stored as an `Int` and time as a timestamp, which is what makes daily totals and trends possible. Old entries are migrated; their free-text times could not be parsed, so they were given the migration time and keep their original order.
- Room was bumped to 2.4.3 because 2.4.2 would not generate code for `suspend` DAO methods with Kotlin 1.7.10.
- Added a splash screen using the `androidx.core:core-splashscreen` library, with a custom water-drop logo and matching launcher icon. On Android 6-7 (API 23-25) the home-screen icon is still the old image, because those versions do not support adaptive icons.
- Amounts moved from whole cups to millilitres (1 cup = 8 fl oz), and entries remember the container they came from. The database migration (v2 to v3) converts old entries and your old goal, and adds a starter "Cup" container. It was tested on an emulator with real old data.
- Build tooling was upgraded to Android Gradle Plugin 7.4.2 and Gradle 7.5 (the package name now lives in `namespace` in `app/build.gradle`).

Known gaps: no daily photo feature yet, and the v1 to v2 migration has not been tried on a device with real old data.

## License

    Copyright 2022, Muketoi Celestino

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
