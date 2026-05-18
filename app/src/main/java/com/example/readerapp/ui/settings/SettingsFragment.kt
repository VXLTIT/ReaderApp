package com.example.readerapp.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.readerapp.R
import com.example.readerapp.utils.ThemeHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    companion object {
        fun newInstance() = SettingsFragment()
    }

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupThemeSettings(view)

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

    fun setupThemeSettings(view: View) {
        val themeSummary = view.findViewById<TextView>(R.id.textCurrentTheme)

        viewModel.appTheme.observe(viewLifecycleOwner) { theme ->
            val themeName = when (theme) {
                "light" -> "Светлая"
                "dark" -> "Темная"
                else -> "Системная"
            }
            themeSummary.text = themeName

            ThemeHelper.applyTheme(theme)
        }

        view.findViewById<View>(R.id.btnChangeTheme).setOnClickListener {
            val themes = arrayOf("Светлая", "Темная", "Системная")
            val themeValues = arrayOf("light", "dark", "system")

            val currentTheme = viewModel.appTheme.value ?: "system"
            val checkedItem = themeValues.indexOf(currentTheme)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Выберите тему")
                .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                    viewModel.setTheme(themeValues[which])
                    dialog.dismiss()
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