/*
 * Copyright (c) 2025. Viktor Pop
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

import android.os.Bundle
import android.os.Process
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.details.CreateRecordFragment
import com.reboot297.jardin.preferences.details.RecordBooleanFragment
import com.reboot297.jardin.preferences.details.RecordSetFragment
import com.reboot297.jardin.preferences.details.RecordTextFragment

class PreferencesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jardin_preferences)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.containerLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (savedInstanceState == null) {
            val path = PreferencesConfig.prefsPath
            if (path != null) {
                val fileName = path.fileName
                val keys = path.preferenceNames
                if (keys.size == 1) {
                    openRecordScreen(fileName, keys.first())
                } else {
                    openFragment(FileFragment.newInstance(fileName, *keys.toTypedArray()))
                }
            } else {
                openFragment(FileListFragment.newInstance())
            }
        }
    }

    private fun openRecordScreen(
        fileName: String,
        key: String,
    ) {
        val value = getSharedPreferences(fileName, MODE_PRIVATE).all[key]
        when (value) {
            is Boolean -> openFragment(RecordBooleanFragment.newInstance(fileName, key))
            is Set<*> -> openFragment(RecordSetFragment.newInstance(fileName, key))
            null -> openFragment(CreateRecordFragment.newInstance(fileName, key))
            else -> openFragment(RecordTextFragment.newInstance(fileName, key))
        }
    }

    private fun openFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(
                R.id.containerLayout,
                fragment,
            ).commit()
    }

    override fun onStop() {
        super.onStop()
        if (PreferencesConfig.coldBootMode) {
            Process.killProcess(Process.myPid())
        }
    }
}
