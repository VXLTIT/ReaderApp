package com.example.readerapp.ui.reader

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.domain.ReadingTimeTracker
import com.example.readerapp.ui.other.OtherFragment
import com.example.readerapp.ui.reader.ReaderViewModel
import com.example.readerapp.ui.reader.epubReader.EpubReaderFragment
import com.example.readerapp.ui.reader.pdfReader.PdfReaderFragment
import com.example.readerapp.ui.reader.txtReader.TxtReaderFragment
import com.example.readerapp.ui.reader.txtReader.TxtReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class ReaderActivity : AppCompatActivity() {

    private val viewModel: ReaderViewModel by viewModels()
    private lateinit var topPanel: LinearLayout
    private lateinit var readerContainer: FrameLayout
    private var isTopPanelVisible = true

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reader)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reader_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        viewModel.toggleToolbarEvent.observe(this) {
            toggleTopPanel()
        }

        val bookId = intent
            .getLongExtra("bookId", -1)

        if (bookId == -1L) {
            finish()
            return
        }
        var fragment: TxtReaderFragment? = null

        lifecycleScope.launch {
            viewModel.setBookId(bookId)
            val format: BookFormat = viewModel.getFormatByBookId(bookId)

            val readerFragment: Fragment = when (format) {
                BookFormat.TXT -> TxtReaderFragment.newInstance(bookId)
                BookFormat.EPUB -> EpubReaderFragment.newInstance(bookId)
                BookFormat.PDF -> PdfReaderFragment.newInstance(bookId)
                else -> {
                    TxtReaderFragment.newInstance(bookId) // fallback или обработка ошибки
                }
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.reader_container, readerFragment)
                .commitNow()
            fragment = supportFragmentManager.findFragmentById(R.id.reader_container) as? TxtReaderFragment // TODO realize the interface that can combine the txt and epub reader
        }

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val btnMore = findViewById<ImageView>(R.id.btn_more)


        btnMore.setOnClickListener {
            val popup = PopupMenu(this, btnMore)
            popup.menuInflater.inflate(R.menu.reader_settings_menu, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    // TODO fix this method to choose the mode
                    R.id.reader_page_mode -> {
                        fragment?.togglePageMode()
                        true
                    }
                    R.id.reader_scroll_mode -> {
                        fragment?.togglePageMode()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
            true
        }

        topPanel = findViewById(R.id.top_panel)
        readerContainer = findViewById(R.id.reader_container)


    }

    private fun toggleTopPanel() {
        if (isTopPanelVisible) {
            // Скрываем панель
            topPanel.animate()
                .translationY(-topPanel.height.toFloat())
                .setDuration(200)
                .withEndAction {
                    topPanel.visibility = View.GONE
                }
                .start()
            hideSystemUI()
        } else {
            // Показываем панель
            topPanel.visibility = View.VISIBLE
            topPanel.animate()
                .translationY(0f)
                .setDuration(200)
                .start()
            showSystemUI()
        }
        isTopPanelVisible = !isTopPanelVisible
    }

    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                )
    }

    private fun showSystemUI() {
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }

    override fun onResume() {
        super.onResume()
        viewModel.startSession()
    }

    override fun onPause() {
        super.onPause()
        lifecycleScope.launch {
            viewModel.endSession()
        }
    }


}