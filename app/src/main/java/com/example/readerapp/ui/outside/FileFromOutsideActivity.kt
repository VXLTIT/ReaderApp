package com.example.readerapp.ui.outside

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.BookUtils
import com.example.readerapp.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class FileFromOutsideActivity : AppCompatActivity() {

    private val viewModel: OutsideFileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //setContentView(R.layout.activity_file_from_outside)


        lifecycleScope.launch {
            val bookId = handleIntent(intent)

            if (bookId != -1L && bookId != null) {
                BookUtils.openBookInReader(this@FileFromOutsideActivity, bookId)
            }

            finish()

        }


    }

    suspend fun handleIntent(intent: Intent): Long? {
        var uri: Uri? = null
        var bookId: Long? = -1

        when (intent.action) {
            Intent.ACTION_VIEW -> {
                uri = intent.data
            }

            Intent.ACTION_SEND -> {
                uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            }
        }

        uri?.let {
            bookId = viewModel.processFile(uri)
        }

        return bookId

    }
}
