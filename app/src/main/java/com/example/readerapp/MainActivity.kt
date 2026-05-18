package com.example.readerapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.data.repository.SettingsRepository
import com.example.readerapp.ui.library.LibraryFragment
import com.example.readerapp.ui.mainpage.MainPageFragment
import com.example.readerapp.ui.other.OtherFragment
import com.example.readerapp.utils.ThemeHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository // TODO maybe it's wrong?

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        observeTheme()
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigation.selectedItemId = R.id.nav_home

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, MainPageFragment())
            .commit()

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(MainPageFragment())
                    true
                }
                R.id.nav_library -> {
                    replaceFragment(LibraryFragment())
                    true
                }
                R.id.nav_other -> {
                    replaceFragment(OtherFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun observeTheme() {
        lifecycleScope.launch {
            val theme = settingsRepository.appTheme.first()
            ThemeHelper.applyTheme(theme)
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null) // TODO think about this
            .commit()
    }
}