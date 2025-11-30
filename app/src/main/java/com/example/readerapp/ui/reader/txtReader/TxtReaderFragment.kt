package com.example.readerapp.ui.reader.txtReader

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class TxtReaderFragment() : Fragment() {


    companion object {
        fun newInstance(bookId: Long) : TxtReaderFragment {
            return TxtReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }

    private val viewModel: TxtReaderViewModel by viewModels()

    private var bookId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_txt_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupWebView(view)
        showText(view)
    }

    private fun showText(view: View) {

        lifecycleScope.launch() {
            val text = viewModel.getTextByBookId(bookId)

            val html = """
            <html>
            <head>
                <meta charset="utf-8">
            </head>
            <body style="text-align:justify; font-size: 18px; line-height: 1.6; padding: 16px; margin: 0;">
                ${text!!.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>")}
            </body>
            </html>
        """.trimIndent()


            view.findViewById<WebView>(R.id.bookWebView).loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        }


    }

    private fun setupWebView(view: View) {
        val webView = view.findViewById<WebView>(R.id.bookWebView)
        webView.settings.apply {
            javaScriptEnabled = false // не нужно для простого текста
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
        }
        webView.webViewClient = WebViewClient() // предотвращает открытие ссылок вне WebView
    }
}