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
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.view.isVisible
import com.reboot297.jardin.preferences.R

class SetStringLayout : LinearLayout {
    private lateinit var contentLayout: LinearLayout
    private lateinit var addButton: Button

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
        inflate(context, R.layout.view_set_layout, this)
        contentLayout = findViewById(R.id.contentLayout)

        addEditText()

        addButton = findViewById(R.id.addButton)
        addButton.setOnClickListener {
            addEditText()
        }
    }

    fun initWithData(set: Set<String>) {
        contentLayout.removeAllViews()
        for (text in set) {
            addEditText(text)
        }
    }

    fun getData(): Set<String> {
        val set = mutableSetOf<String>()
        for (i in 0..<contentLayout.childCount) {
            val view = contentLayout.getChildAt(i)
            set.add((view as SetStringItemLayout).getText())
        }
        return set
    }

    private fun addEditText(text: String? = null) {
        val item = SetStringItemLayout(context)
        item.layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT)
        text?.let { item.initWithText(it) }
        contentLayout.addView(item)
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        addButton.isEnabled = enabled
        addButton.isVisible = enabled
        for (i in 0..<contentLayout.childCount) {
            val view = contentLayout.getChildAt(i)
            view.isEnabled = enabled
        }
    }
}
