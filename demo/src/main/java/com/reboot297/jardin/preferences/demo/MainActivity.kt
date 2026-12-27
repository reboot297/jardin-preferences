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

package com.reboot297.jardin.preferences.demo

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<View>(R.id.resetButton).setOnClickListener {
            setInitialValues()
        }

        updateUI()
    }

    @SuppressLint("SetTextI18n")
    private fun updateUI() {
        val sharedPreferences = getSharedPreferences("demo", Context.MODE_PRIVATE)
        findViewById<TextView>(R.id.stringView).text = sharedPreferences.getString("key_string", null).toString()
        findViewById<TextView>(R.id.intView).text = sharedPreferences.getInt("key_int", -1).toString()
        findViewById<TextView>(R.id.longView).text = sharedPreferences.getLong("key_long", -1).toString()
        findViewById<TextView>(R.id.floatView).text = sharedPreferences.getFloat("key_float", -1.0f).toString()
        findViewById<TextView>(R.id.booleanView).text = sharedPreferences.getBoolean("key_boolean", false).toString()
        findViewById<TextView>(R.id.stringSetView).text = sharedPreferences.getStringSet("key_string_set", setOf()).toString()
    }

    private fun setInitialValues() {
        val sharedPreferences = getSharedPreferences("demo", Context.MODE_PRIVATE)
        sharedPreferences.edit {
            putString("key_string", "String Value")
                .putInt("key_int", 1234)
                .putLong("key_long", 1234L)
                .putFloat("key_float", 11.145f)
                .putBoolean("key_boolean", true)
                .putStringSet("key_string_set", setOf("one", "two"))
        }

        updateUI()
    }
}
