package com.example.readerapp.ui.reader

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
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
import com.example.readerapp.ui.other.OtherFragment
import com.example.readerapp.ui.reader.ReaderViewModel
import com.example.readerapp.ui.reader.epubReader.EpubReaderFragment
import com.example.readerapp.ui.reader.txtReader.TxtReaderFragment
import com.example.readerapp.ui.reader.txtReader.TxtReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class ReaderActivity : AppCompatActivity() {

    private val viewModel: ReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reader)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.reader_root)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bookId = intent
            .getLongExtra("bookId", -1)

        if (bookId == -1L) {
            finish()
            return
        }



        lifecycleScope.launch {
            val format: BookFormat = viewModel.getFormatByBookId(bookId)

            val readerFragment: Fragment = when (format) {
                BookFormat.TXT -> TxtReaderFragment.newInstance(bookId)
                BookFormat.EPUB -> EpubReaderFragment.newInstance(bookId)
                else -> {
                    // Можно показать ошибку или фрагмент "неподдерживаемый формат"
                    TxtReaderFragment.newInstance(bookId) // fallback или обработка ошибки
                }
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.reader_container, readerFragment)
                .commit()
        }





        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

    }


}