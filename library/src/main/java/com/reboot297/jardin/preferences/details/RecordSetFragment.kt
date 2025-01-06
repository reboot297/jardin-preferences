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

package com.reboot297.jardin.preferences.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.R
import com.reboot297.jardin.preferences.model.RecordType
import com.reboot297.jardin.preferences.view.SetStringLayout

class RecordSetFragment : BaseRecordFragment() {
    private lateinit var valueView: SetStringLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.fragment_record_set, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        value = sharedPreferences.getStringSet(key, null)
        view.findViewById<TextView>(R.id.keyView).text =
            getString(R.string.details_key_label, key, RecordType.SET)
        valueView = view.findViewById(R.id.valueView)
        if (value != null) {
            @Suppress("UNCHECKED_CAST")
            valueView.initWithData(value as Set<String>)
        }

        initButtons(R.id.editButton, R.id.saveButton, R.id.cancelButton, R.id.deleteButton)
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onSaveClicked(): Boolean {
        sharedPreferences.edit {
            putStringSet(key, valueView.getData())
        }
        return true
    }

    override fun onCancelClicked() {
        if (value != null) {
            @Suppress("UNCHECKED_CAST")
            valueView.initWithData(value as Set<String>)
        }
    }

    override fun updateVisibility() {
        super.updateVisibility()
        valueView.isEnabled = isEditMode
    }

    companion object {
        fun newInstance(
            fileName: String,
            key: String,
        ): Fragment =
            RecordSetFragment()
                .apply {
                    arguments =
                        bundleOf(
                            FILE_NAME to fileName,
                            KEY to key,
                        )
                }
    }
}
