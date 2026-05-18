package com.example.readerapp.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.readerapp.R
import com.example.readerapp.ui.settings.SettingsViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    companion object {
        fun newInstance() = SettingsFragment()
    }

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // TODO: Use the ViewModel
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        view.findViewById<View>(R.id.btnChangeTheme).setOnClickListener {
            val themes = arrayOf("Светлая", "Темная", "Системная")
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Выберите тему")
                .setItems(themes) { _, which ->
                    // TODO make theme change
                }
                .show()
        }

        view.findViewById<View>(R.id.btnChangeLanguage).setOnClickListener {
            val languages = arrayOf("Русский", "English")
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Выберите язык")
                .setItems(languages) { _, which ->
                    // TODO make language change
                }
                .show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }
}