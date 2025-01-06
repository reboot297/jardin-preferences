# Jardin-Preferences
[![Releases](https://img.shields.io/github/release/reboot297/jardin-preferences/all.svg?style=flat-square)](https://github.com/reboot297/jardin-preferences/releases)
[![Maven Central](https://img.shields.io/maven-central/v/com.reboot297/jardin-preferences?color=orange)](https://central.sonatype.com/artifact/com.reboot297/jardin-preferences)
[![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-green.svg)](https://opensource.org/licenses/Apache-2.0)

A lightweight Android library for viewing and editing SharedPreferences in your application.

Jardin Preferences is intended for debugging and development purposes, not for production use.

## Installation

Add the following dependency to your module-level build.gradle file:
```groovy
dependencies {
    implementation 'com.reboot297:jardin-preferences:1.0.0'
}
```

That's all.

After rebuilding and installing your application, an additional Activity named Preferences will be available.

<img src="docs/screenshoots/launcher.png" width="200">

## Configuration

By default, all SharedPreferences files and their entries are available for viewing. Editing is disabled.

To customize the behavior, initialize PreferencesConfig:

```kotlin
PreferencesConfig
    .init(
        allowEditing = true,
        allowColdBoot = true,
        prefsPath = PrefsPath(
            fileName = "demo",
            preferenceNames = listOf("key_string", "key_boolean")
        )
    )

```
We recommend calling init() from the onCreate() method of your Application class.

Important: Initialization must be performed only once.

### Configuration options.

| parameter | description| default value|
|--- | --- | --- |
| allowEditing | Allows users to add, remove, and edit available preference entries. | false |
| allowColdBoot | Terminates the application process after the user exits the Preferences screen. | true |
| prefsPath | Specifies the preferences file and keys available to the user. If null, all available preferences can be accessed. | null |
| prefsPath.fileName | Name of the SharedPreferences file, without its extension. | - |
| prefsPath.preferenceNames | List of preference keys available in the selected file. If empty, all entries in the file are available.| Empty list |


## UI
The library provides a minimalistic interface to keep its footprint small and avoid additional dependencies.

<img src="docs/screenshoots/list.png" width="200"> | <img src="docs/screenshoots/bool.png" width="200"> | <img src="docs/screenshoots/float.png" width="200"> | <img src="docs/screenshoots/set.png" width="200">


## License

```
Copyright 2026 Reboot297

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   https://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
