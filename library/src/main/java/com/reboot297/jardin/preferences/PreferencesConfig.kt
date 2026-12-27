/*
 * Copyright (c) 2026. Viktor Pop
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *            http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.reboot297.jardin.preferences

/**
 * Path to shared preferences, which ae available for user.
 *
 * @param fileName name of the shared preferences file, without extension.
 * @param preferenceNames keys of entries available for user. In case of empty list - all preferences in the file will be available.
 */
data class PrefsPath(
    val fileName: String,
    val preferenceNames: List<String> = listOf(),
)

/**
 * This class contains configuration of the app.
 * It recommended be called only one time, at the launch of application.
 */
object PreferencesConfig {
    private var isInitialized: Boolean = false

    internal var editingMode: Boolean = false
    internal var coldBootMode: Boolean = true
    internal var prefsPath: PrefsPath? = null

    /**
     * Init configuration.
     *
     * @param allowEditing "true" - means that user would be able to add, remove and modify
     * all available preferences.
     *
     * @param allowColdBoot "true" - means that application process will be killed when user close
     * or hide preference editing activity. It helps emulate cold start of the application after value was changed.
     *
     * @param prefsPath With this path developer can configure, which files and entries
     * will be available and displayed for user. null - means that all preferences will be available.
     *
     * @throws IllegalStateException if this method called second time.
     * It is designed in such way to avoid potential bugs and unpredictable behavior in your app
     * when overriding this configuration.
     */
    @Synchronized
    @JvmOverloads
    @JvmStatic
    fun init(
        allowEditing: Boolean = false,
        allowColdBoot: Boolean = true,
        prefsPath: PrefsPath? = null,
    ) {
        if (isInitialized) {
            throw IllegalStateException("Preferences config already initialized.")
        }
        isInitialized = true

        this.editingMode = allowEditing
        this.coldBootMode = allowColdBoot
        this.prefsPath = prefsPath
    }
}
