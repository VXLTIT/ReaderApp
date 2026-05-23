package com.example.readerapp.ui.reader

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import com.example.readerapp.data.model.BookFormat
import com.example.readerapp.ui.reader.epubReader.HtmlReaderFragment
import com.example.readerapp.ui.reader.pdfReader.PdfReaderFragment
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
                else -> HtmlReaderFragment.newInstance(bookId)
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