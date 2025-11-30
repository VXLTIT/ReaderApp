package com.example.readerapp.ui.reader

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import com.example.readerapp.R
import com.example.readerapp.ui.other.OtherFragment
import com.example.readerapp.ui.reader.ReaderViewModel
import com.example.readerapp.ui.reader.txtReader.TxtReaderFragment
import com.example.readerapp.ui.reader.txtReader.TxtReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class ReaderActivity : AppCompatActivity() {

    private val viewModel: TxtReaderViewModel by viewModels()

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

        var fragment = TxtReaderFragment.newInstance(bookId)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

    }


}