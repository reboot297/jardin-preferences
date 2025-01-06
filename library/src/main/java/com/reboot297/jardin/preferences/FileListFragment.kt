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

import android.annotation.SuppressLint
import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView.OnItemLongClickListener
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuProvider
import androidx.core.view.setPadding
import androidx.fragment.app.ListFragment
import java.io.File

private const val SHARED_PREF_DIR = "shared_prefs"
private const val APP_PREF_FILE_NAME = "jardin"

class FileListFragment : ListFragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            updateList()
        }
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().setTitle(R.string.title_activity_preferences)
        if (PreferencesConfig.editingMode) {
            requireActivity().addMenuProvider(
                object : MenuProvider {
                    override fun onCreateMenu(
                        menu: Menu,
                        menuInflater: MenuInflater,
                    ) {
                        menuInflater.inflate(R.menu.list, menu)
                    }

                    override fun onMenuItemSelected(menuItem: MenuItem): Boolean =
                        when (menuItem.itemId) {
                            R.id.action_add -> {
                                showNewFileDialog()
                                true
                            }

                            else -> {
                                false
                            }
                        }
                },
                viewLifecycleOwner,
            )

            listView.onItemLongClickListener =
                OnItemLongClickListener { _, _, position, _ ->
                    val item = listView.getItemAtPosition(position).toString()
                    showRemoveFileDialog(item)
                    true
                }
        }
    }

    fun showNewFileDialog() {
        val margin = resources.getDimensionPixelSize(R.dimen.margin)
        val editText = EditText(requireContext())
        editText.setHint(R.string.dialog_add_file_hint)
        editText.setPadding(margin)
        AlertDialog
            .Builder(requireContext())
            .setTitle(R.string.dialog_add_file_title)
            .setView(editText)
            .setPositiveButton(android.R.string.ok) { _, _ -> createFile(editText.text.toString()) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    @SuppressLint("ApplySharedPref")
    private fun createFile(fileName: String) {
        val pref = requireContext().getSharedPreferences(fileName, MODE_PRIVATE)
        pref.edit().commit()
        updateList()
    }

    private fun showRemoveFileDialog(fileName: String) {
        AlertDialog
            .Builder(requireContext())
            .setTitle(getString(R.string.dialog_remove_file_title, fileName))
            .setPositiveButton(R.string.dialog_button_delete) { _, _ -> removeFile(fileName) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun removeFile(fileName: String) {
        requireContext().deleteSharedPreferences(fileName)
        updateList()
    }

    private fun updateList() {
        val dir = File(requireContext().applicationInfo.dataDir, SHARED_PREF_DIR)

        if (dir.exists() && dir.isDirectory) {
            val listItems =
                dir
                    .list()
                    ?.map {
                        it.replace(".xml", "")
                    }?.filterNot { it == APP_PREF_FILE_NAME } ?: emptyList()

            listAdapter =
                ArrayAdapter(
                    requireActivity(),
                    android.R.layout.simple_list_item_1,
                    listItems,
                )
        }
    }

    override fun onListItemClick(
        l: ListView,
        v: View,
        position: Int,
        id: Long,
    ) {
        super.onListItemClick(l, v, position, id)
        val item = listView.getItemAtPosition(position).toString()
        parentFragmentManager
            .beginTransaction()
            .replace(
                R.id.containerLayout,
                FileFragment.newInstance(item),
            ).addToBackStack(null)
            .commit()
    }

    companion object {
        fun newInstance() = FileListFragment()
    }
}
