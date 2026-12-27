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

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.content.edit
import androidx.core.os.bundleOf
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import com.reboot297.jardin.preferences.details.CreateRecordFragment
import com.reboot297.jardin.preferences.details.RecordBooleanFragment
import com.reboot297.jardin.preferences.details.RecordSetFragment
import com.reboot297.jardin.preferences.details.RecordTextFragment
import com.reboot297.jardin.preferences.model.Record
import com.reboot297.jardin.preferences.model.RecordType
import com.reboot297.jardin.preferences.view.FileItemLayout

class FileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? = inflater.inflate(R.layout.fragment_preferences, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        val fileName = arguments?.getString(KEY_FILE_NAME) ?: error("Missing fileName")
        val keys = arguments?.getStringArray(KEY_KEYS)
        requireActivity().setTitle(fileName)
        updateItems(fileName, keys)
        if (PreferencesConfig.editingMode) {
            requireActivity().addMenuProvider(
                object : MenuProvider {
                    override fun onCreateMenu(
                        menu: Menu,
                        menuInflater: MenuInflater,
                    ) {
                        menuInflater.inflate(R.menu.file, menu)
                    }

                    override fun onMenuItemSelected(menuItem: MenuItem): Boolean =
                        when (menuItem.itemId) {
                            R.id.action_add -> {
                                openFragment(CreateRecordFragment.newInstance(fileName))
                                true
                            }

                            else -> {
                                false
                            }
                        }
                },
                viewLifecycleOwner,
            )
        }
    }

    private fun updateItems(
        name: String,
        keys: Array<String>? = null,
    ) {
        val preferences = requireContext().getSharedPreferences(name, MODE_PRIVATE)

        val records =
            preferences
                .all
                .let { records ->
                    if (keys.isNullOrEmpty()) {
                        records
                    } else {
                        records.filter { keys.contains(it.key) }
                    }
                }.map { entry ->
                    val type =
                        when (entry.value) {
                            is Int -> RecordType.INTEGER
                            is Long -> RecordType.LONG
                            is Float -> RecordType.FLOAT
                            is Boolean -> RecordType.BOOLEAN
                            is String -> RecordType.STRING
                            is Set<*> -> RecordType.SET
                            else -> error("Unknown type")
                        }
                    Record(entry.key, type, entry.value)
                }

        val container = requireView().findViewById<LinearLayout>(R.id.recordsLayout)
        container.removeAllViews()
        for (record in records) {
            val fragment: Fragment =
                when (record.type) {
                    RecordType.BOOLEAN -> RecordBooleanFragment.newInstance(name, record.key)
                    RecordType.SET -> RecordSetFragment.newInstance(name, record.key)
                    else -> RecordTextFragment.newInstance(name, record.key)
                }

            addItem(container, name, record) { openFragment(fragment) }
        }
    }

    private fun addItem(
        container: ViewGroup,
        fileName: String,
        record: Record,
        listener: () -> Unit,
    ) {
        val layout = FileItemLayout(requireContext())
        layout.setItem(record)
        container.addView(
            layout,
            LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT),
        )
        layout.setOnClickListener { listener.invoke() }
        layout.setOnLongClickListener {
            showRemoveFileDialog(fileName, record.key)
            true
        }
    }

    private fun openFragment(fragment: Fragment) {
        parentFragmentManager
            .beginTransaction()
            .replace(
                R.id.containerLayout,
                fragment,
            ).addToBackStack(null)
            .commit()
    }

    private fun showRemoveFileDialog(
        fileName: String,
        key: String,
    ) {
        AlertDialog
            .Builder(requireContext())
            .setTitle(getString(R.string.dialog_remove_record_title, key))
            .setPositiveButton(R.string.dialog_button_delete) { _, _ ->
                removeRecord(
                    fileName,
                    key,
                )
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun removeRecord(
        fileName: String,
        key: String,
    ) {
        requireContext()
            .getSharedPreferences(fileName, MODE_PRIVATE)
            .edit { remove(key) }

        val keys = arguments?.getStringArray(KEY_KEYS)
        updateItems(fileName, keys)
    }

    companion object {
        private const val KEY_FILE_NAME = "fileName"

        private const val KEY_KEYS = "keys"

        fun newInstance(
            fileName: String,
            vararg keys: String?,
        ) = FileFragment().apply {
            arguments =
                bundleOf(
                    KEY_FILE_NAME to fileName,
                    KEY_KEYS to keys,
                )
        }
    }
}
