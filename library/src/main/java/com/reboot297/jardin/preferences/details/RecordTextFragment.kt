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
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.R
import com.reboot297.jardin.preferences.model.RecordType
import java.util.Locale

class RecordTextFragment : BaseRecordFragment() {
    private lateinit var valueView: EditText
    private var type: Any? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.fragment_record_text, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        value = sharedPreferences.all[key]
        type =
            when (value) {
                is Int -> RecordType.INTEGER
                is Long -> RecordType.LONG
                is Float -> RecordType.FLOAT
                is String -> RecordType.STRING
                else -> error("unsupported type")
            }

        view.findViewById<TextView>(R.id.keyView).text =
            getString(R.string.details_key_label, key, type)

        valueView = view.findViewById(R.id.valueView)
        if (type == RecordType.FLOAT) {
            valueView.setText(String.format(Locale.getDefault(), "%f", value))
        } else {
            valueView.setText(value.toString())
        }
        when (type) {
            RecordType.INTEGER -> InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            RecordType.LONG -> InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
            RecordType.FLOAT -> InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
            RecordType.STRING -> InputType.TYPE_CLASS_TEXT
            else -> null
        }?.let {
            valueView.inputType = it
        }

        initButtons(R.id.editButton, R.id.saveButton, R.id.cancelButton, R.id.deleteButton)
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onSaveClicked(): Boolean =
        when (type) {
            RecordType.INTEGER -> {
                saveInt()
            }

            RecordType.LONG -> {
                saveLong()
            }

            RecordType.FLOAT -> {
                saveFloat()
            }

            RecordType.STRING -> {
                sharedPreferences.edit {
                    putString(key, valueView.text.toString())
                }
                true
            }

            else -> {
                false
            }
        }

    override fun onCancelClicked() {
        valueView.setText(value.toString())
    }

    override fun updateVisibility() {
        super.updateVisibility()
        valueView.isEnabled = isEditMode
    }

    private fun saveInt(): Boolean {
        val value = valueView.text.toString().toIntOrNull()
        return if (value != null) {
            sharedPreferences.edit {
                putInt(key, value)
            }
            true
        } else {
            showInvalidValueWarning()
            false
        }
    }

    private fun saveLong(): Boolean {
        val value = valueView.text.toString().toLongOrNull()
        return if (value != null) {
            sharedPreferences.edit {
                putLong(key, value)
            }
            true
        } else {
            showInvalidValueWarning()
            false
        }
    }

    private fun saveFloat(): Boolean {
        val value = valueView.text.toString().toFloatOrNull()
        return if (value != null) {
            sharedPreferences.edit {
                putFloat(key, value)
            }
            true
        } else {
            showInvalidValueWarning()
            false
        }
    }

    private fun showInvalidValueWarning() =
        Toast
            .makeText(
                requireContext(),
                R.string.warning_invalid_value,
                Toast.LENGTH_LONG,
            ).show()

    companion object {
        fun newInstance(
            fileName: String,
            key: String,
        ): Fragment =
            RecordTextFragment().apply {
                arguments =
                    bundleOf(
                        FILE_NAME to fileName,
                        KEY to key,
                    )
            }
    }
}
