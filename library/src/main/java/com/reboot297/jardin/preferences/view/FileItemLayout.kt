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

package com.reboot297.jardin.preferences.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.view.setPadding
import com.reboot297.jardin.preferences.R
import com.reboot297.jardin.preferences.model.Record

class FileItemLayout : RelativeLayout {
    private lateinit var keyView: TextView
    private lateinit var valueView: TextView

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(
        context,
        attrs,
        defStyle,
    ) {
        init()
    }

    private fun init() {
        inflate(context, R.layout.view_file_item, this)

        keyView = findViewById(R.id.keyView)
        valueView = findViewById(R.id.valueView)

        setPadding(50)
    }

    @SuppressLint("SetTextI18n")
    fun setItem(record: Record) {
        keyView.text = record.key + " (" + record.type + ") "
        valueView.text = record.value.toString()
    }
}
