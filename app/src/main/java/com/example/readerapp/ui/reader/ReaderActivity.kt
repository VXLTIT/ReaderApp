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
    private lateinit var readerContainer: FrameLayout

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reader)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reader_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, 0, 0, 0)
            insets
        }

        val bookId = intent
            .getLongExtra("bookId", -1)

        if (bookId == -1L) {
            finish()
            return
        }
        lifecycleScope.launch {
            viewModel.setBookId(bookId)
            val format: BookFormat = viewModel.getFormatByBookId(bookId)

            val readerFragment: Fragment = when (format) {
                BookFormat.PDF -> PdfReaderFragment.newInstance(bookId)
                else -> EpubReaderFragment.newInstance(bookId)
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.reader_container, readerFragment)
                .commitNow()
        }
        readerContainer = findViewById(R.id.reader_container)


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