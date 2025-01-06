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
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.R
import com.reboot297.jardin.preferences.model.RecordType

class RecordBooleanFragment : BaseRecordFragment() {
    private lateinit var valueView: Spinner

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.fragment_record_boolean, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        requireActivity().setTitle("$fileName/$key")
        value = sharedPreferences.getBoolean(key, false)
        view.findViewById<TextView>(R.id.keyView).text =
            getString(R.string.details_key_label, key, RecordType.BOOLEAN)
        valueView = view.findViewById(R.id.valueView)
        valueView.setSelection(
            if (value == true) {
                1
            } else {
                0
            },
        )

        initButtons(R.id.editButton, R.id.saveButton, R.id.cancelButton, R.id.deleteButton)
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onSaveClicked(): Boolean {
        val selectedValue: Boolean = valueView.selectedItem == "true"
        sharedPreferences.edit {
            putBoolean(key, selectedValue)
        }
        return true
    }

    override fun onCancelClicked() {
        valueView.setSelection(
            if (value == true) {
                1
            } else {
                0
            },
        )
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
            RecordBooleanFragment().apply {
                arguments =
                    bundleOf(
                        FILE_NAME to fileName,
                        KEY to key,
                    )
            }
    }
}
