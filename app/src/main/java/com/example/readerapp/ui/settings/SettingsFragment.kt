package com.example.readerapp.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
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

        setupLanguageSettings(view)
    }

    fun setupThemeSettings(view: View) {
        val themeSummary = view.findViewById<TextView>(R.id.textCurrentTheme)

        viewModel.appTheme.observe(viewLifecycleOwner) { theme ->
            val themeName = when (theme) {
                "light" -> getString(R.string.light)
                "dark" -> getString(R.string.dark)
                else -> getString(R.string.system)
            }
            themeSummary.text = themeName

            ThemeHelper.applyTheme(theme)
        }

        view.findViewById<View>(R.id.btnChangeTheme).setOnClickListener {
            val themes = arrayOf(getString(R.string.light), getString(R.string.dark), getString(R.string.system))
            val themeValues = arrayOf("light", "dark", "system")

            val currentTheme = viewModel.appTheme.value ?: "system"
            val checkedItem = themeValues.indexOf(currentTheme)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.select_theme))
                .setSingleChoiceItems(themes, checkedItem) { dialog, which ->
                    viewModel.setTheme(themeValues[which])
                    dialog.dismiss()
                }
                .show()
        }
    }

    fun setupLanguageSettings(view: View) {
        val languageSummary = view.findViewById<TextView>(R.id.textCurrentLanguage)

        val currentLocaleCode = AppCompatDelegate.getApplicationLocales()[0]?.language ?: "ru"

        languageSummary.text = when (currentLocaleCode) {
            "en" -> getString(R.string.english)
            else -> getString(R.string.russian)
        }

        view.findViewById<View>(R.id.btnChangeLanguage).setOnClickListener {
            val languages = arrayOf(getString(R.string.russian), getString(R.string.english))
            val languageCodes = arrayOf("ru", "en")

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.select_language))
                .setItems(languages) { dialog, which ->
                    val selectedLanguageCode = languageCodes[which]

                    val appLocale = LocaleListCompat.forLanguageTags(selectedLanguageCode)
                    AppCompatDelegate.setApplicationLocales(appLocale)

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