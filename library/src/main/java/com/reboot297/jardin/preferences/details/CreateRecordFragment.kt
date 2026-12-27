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

import android.annotation.SuppressLint
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.R
import com.reboot297.jardin.preferences.model.RecordType
import com.reboot297.jardin.preferences.view.SetStringLayout

@SuppressLint("ApplySharedPref")
class CreateRecordFragment : Fragment() {
    private lateinit var sharedPreferences: SharedPreferences

    private lateinit var valueView: EditText
    private lateinit var booleanValueView: Spinner
    private lateinit var setLayout: SetStringLayout
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.fragment_record_create, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val fileName = arguments?.getString(FILE_NAME) ?: error("Missing fileName")
        val key = arguments?.getString(KEY_NAME)
        if (key != null) {
            requireActivity().setTitle("$fileName/$key")
        } else {
            requireActivity().setTitle("$fileName/{new value}")
        }
        sharedPreferences = requireContext().getSharedPreferences(fileName, MODE_PRIVATE)

        val keyView = view.findViewById<EditText>(R.id.keyView)
        keyView.setText(key)
        booleanValueView = view.findViewById(R.id.booleanValueView)
        valueView = view.findViewById(R.id.textValueView)
        setLayout = view.findViewById(R.id.setLayout)

        var type: RecordType? = null

        val typeSpinner = view.findViewById<Spinner>(R.id.typeView)
        typeSpinner.onItemSelectedListener =
            object : OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long,
                ) {
                    type =
                        when (typeSpinner.selectedItem) {
                            "Integer" -> RecordType.INTEGER
                            "Long" -> RecordType.LONG
                            "Float" -> RecordType.FLOAT
                            "Boolean" -> RecordType.BOOLEAN
                            "String" -> RecordType.STRING
                            "String Set" -> RecordType.SET
                            else -> null
                        }
                    type?.let {
                        updateValueView(it)
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }

        saveButton = view.findViewById(R.id.saveButton)
        saveButton.setOnClickListener {
            val key = keyView.text.toString()
            if (key.isBlank()) {
                Toast.makeText(requireContext(), "The key is blank", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (sharedPreferences.contains(key)) {
                Toast.makeText(requireContext(), "The key already exists", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val success =
                when (type) {
                    RecordType.INTEGER -> {
                        saveInt(key)
                    }

                    RecordType.LONG -> {
                        saveLong(key)
                    }

                    RecordType.FLOAT -> {
                        saveFloat(key)
                    }

                    RecordType.BOOLEAN -> {
                        sharedPreferences.edit(commit = true) {
                            putBoolean(key, booleanValueView.selectedItem == "true")
                        }
                        true
                    }

                    RecordType.STRING -> {
                        val value = valueView.text.toString()
                        sharedPreferences.edit(commit = true) {
                            putString(key, value)
                        }
                        true
                    }

                    RecordType.SET -> {
                        val values = setLayout.getData()
                        sharedPreferences.edit(commit = true) {
                            putStringSet(key, values)
                        }
                        true
                    }

                    else -> {
                        false
                    }
                }

            if (success) {
                parentFragmentManager.popBackStack()
            }
        }

        cancelButton = view.findViewById(R.id.cancelButton)
        cancelButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun saveInt(key: String): Boolean {
        val value = valueView.text.toString().toIntOrNull()
        return if (value != null) {
            sharedPreferences.edit(commit = true) {
                putInt(key, value)
            }
            true
        } else {
            showInvalidValueWarning()
            false
        }
    }

    private fun saveLong(key: String): Boolean {
        val value = valueView.text.toString().toLongOrNull()
        return if (value != null) {
            sharedPreferences.edit(commit = true) {
                putLong(key, value)
            }
            true
        } else {
            showInvalidValueWarning()
            false
        }
    }

    private fun saveFloat(key: String): Boolean {
        val value = valueView.text.toString().toFloatOrNull()
        return if (value != null) {
            sharedPreferences.edit(commit = true) {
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

    private fun updateValueView(type: RecordType) {
        when (type) {
            RecordType.INTEGER -> {
                valueView.inputType =
                    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
                valueView.setHint(R.string.create_pref_int_value_hint)
                valueView.setText("")
                valueView.isVisible = true
                booleanValueView.isVisible = false
                setLayout.isVisible = false
            }

            RecordType.LONG -> {
                valueView.inputType =
                    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_SIGNED
                valueView.setHint(R.string.create_pref_long_value_hint)
                valueView.setText("")
                valueView.isVisible = true
                booleanValueView.isVisible = false
                setLayout.isVisible = false
            }

            RecordType.FLOAT -> {
                valueView.inputType =
                    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
                valueView.setHint(R.string.create_pref_float_value_hint)
                valueView.setText("")
                valueView.isVisible = true
                booleanValueView.isVisible = false
                setLayout.isVisible = false
            }

            RecordType.BOOLEAN -> {
                valueView.isVisible = false
                booleanValueView.setSelection(0)
                booleanValueView.isVisible = true
                setLayout.isVisible = false
            }

            RecordType.STRING -> {
                valueView.inputType = InputType.TYPE_CLASS_TEXT
                valueView.setHint(R.string.create_pref_string_value_hint)
                valueView.setText("")
                valueView.isVisible = true
                booleanValueView.isVisible = false
                setLayout.isVisible = false
            }

            RecordType.SET -> {
                valueView.isVisible = false
                booleanValueView.isVisible = false
                setLayout.isVisible = true
            }
        }
    }

    companion object {
        private const val FILE_NAME = "file"

        private const val KEY_NAME = "key"

        fun newInstance(
            fileName: String,
            key: String? = null,
        ): Fragment =
            CreateRecordFragment().apply {
                arguments =
                    bundleOf(
                        FILE_NAME to fileName,
                        KEY_NAME to key,
                    )
            }
    }
}
