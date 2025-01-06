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

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RelativeLayout
import androidx.core.view.isInvisible
import com.reboot297.jardin.preferences.R

class SetStringItemLayout : RelativeLayout {
    private lateinit var valueView: EditText
    private lateinit var deleteButton: ImageButton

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
        inflate(context, R.layout.view_set_item, this)
        valueView = findViewById(R.id.valueView)
        deleteButton = findViewById(R.id.deleteItemButton)
        deleteButton.setOnClickListener {
            deleteItem()
        }
    }

    fun initWithText(text: String) {
        valueView.setText(text)
    }

    fun getText(): String = valueView.text.toString()

    private fun deleteItem() {
        (parent as ViewGroup).removeView(this)
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        valueView.isEnabled = enabled
        deleteButton.isEnabled = enabled
        deleteButton.isInvisible = !enabled
    }
}
