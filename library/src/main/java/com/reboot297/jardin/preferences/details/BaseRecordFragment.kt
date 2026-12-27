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

import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.annotation.IdRes
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.PreferencesConfig
import com.reboot297.jardin.preferences.R

abstract class BaseRecordFragment : Fragment() {
    private lateinit var deleteButton: Button
    private lateinit var editButton: Button
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    protected lateinit var sharedPreferences: SharedPreferences

    protected var isEditMode: Boolean = false

    protected lateinit var fileName: String
    protected lateinit var key: String
    protected var value: Any? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fileName = arguments?.getString(FILE_NAME) ?: error("Missing fileName")
        key = arguments?.getString(KEY) ?: error("Missing Key")
        sharedPreferences = requireContext().getSharedPreferences(fileName, MODE_PRIVATE)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().setTitle("$fileName/$key")

        editButton.setOnClickListener {
            isEditMode = true
            updateVisibility()
        }

        saveButton.setOnClickListener {
            if (onSaveClicked()) {
                isEditMode = false
                updateVisibility()
            }
        }

        cancelButton.setOnClickListener {
            isEditMode = false
            onCancelClicked()
            updateVisibility()
        }

        deleteButton.setOnClickListener { showDeleteRecordDialog() }

        updateVisibility()
    }

    protected fun initButtons(
        @IdRes editButtonResId: Int,
        @IdRes saveButtonResId: Int,
        @IdRes cancelButtonResId: Int,
        @IdRes deleteButtonResId: Int,
    ) {
        view?.run {
            editButton = findViewById(editButtonResId)
            saveButton = findViewById(saveButtonResId)
            cancelButton = findViewById(cancelButtonResId)
            deleteButton = findViewById(deleteButtonResId)

            editButton.isEnabled = PreferencesConfig.editingMode
            editButton.alpha = if (PreferencesConfig.editingMode) {
                1f
            } else {
                0f
            }
        }
    }

    private fun showDeleteRecordDialog() {
        AlertDialog
            .Builder(requireContext())
            .setTitle(getString(R.string.dialog_remove_record_title, key))
            .setPositiveButton(R.string.dialog_button_delete) { _, _ -> deleteRecord() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun deleteRecord() {
        sharedPreferences.edit {
            remove(key)
        }

        parentFragmentManager.popBackStack()
    }

    abstract fun onCancelClicked()

    abstract fun onSaveClicked(): Boolean

    open fun updateVisibility() {
        if (isEditMode) {
            deleteButton.isVisible = true
            editButton.isVisible = false
            saveButton.isVisible = true
            cancelButton.isVisible = true
        } else {
            deleteButton.isVisible = false
            editButton.isVisible = true
            saveButton.isVisible = false
            cancelButton.isVisible = false
        }
    }

    companion object {
        const val FILE_NAME = "file"
        const val KEY = "key"
    }
}
