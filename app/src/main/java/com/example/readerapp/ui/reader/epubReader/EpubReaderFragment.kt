package com.example.readerapp.ui.reader.epubReader

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.domain.model.ReaderSettings
import com.example.readerapp.ui.reader.ReaderSettingsBottomSheetFragment
import com.example.readerapp.ui.reader.ReaderViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val ARG_BOOK_ID = "bookId"

@AndroidEntryPoint
class EpubReaderFragment : Fragment() {

    companion object {
        fun newInstance(bookId: Long) : EpubReaderFragment {
            return EpubReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }

    private var isPageLoaded = false


    private val viewModel: EpubReaderViewModel by activityViewModels()
    private lateinit var webView: WebView
    private var bookId: Long = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bookId = requireArguments().getLong(ARG_BOOK_ID)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_epub_reader, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        showText(view)

        webView = view.findViewById(R.id.bookWebView)
        webView.settings.javaScriptEnabled = true

        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false

        var downX = 0f
        webView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                }

                MotionEvent.ACTION_UP -> {
                    val diffX = event.x - downX

                    if (viewModel.settings.value.isPaged) {
                        if (kotlin.math.abs(diffX) > 100) {
                            if (diffX < 0) nextPage()
                            else prevPage()
                        }
                        return@setOnTouchListener true
                    }
                }
            }

            false
        }

        webView.evaluateJavascript("document.body.scrollWidth") {
            Log.d("WIDTH", it)
        }

        setupReaderSettings(view)
    }

    private fun showText(view: View) {
        lifecycleScope.launch {
            val html = viewModel.getEpubHtmlByBookId(bookId)

            view.findViewById<WebView>(R.id.bookWebView).loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
        }
    }

    fun setupReaderSettings(view: View) {
        view.findViewById<Button>(R.id.readerSettingsBtn).setOnClickListener {
            ReaderSettingsBottomSheetFragment().show(
                parentFragmentManager,
                "ReaderSettings"
            )
        }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                isPageLoaded = true
            }
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { settings ->
                    applySettings(settings)
                }
            }
        }
    }

    private fun applySettings(settings: ReaderSettings) {
        if (!isPageLoaded) return

        val js = """
            (function() {
                const body = document.body;
            
                // базовые настройки
                body.style.fontSize = '${settings.fontSize}px';
//                body.style.paddingLeft = '${settings.horizontalPadding}px';
//                body.style.paddingRight = '${settings.horizontalPadding}px';
                body.style.lineHeight = '${settings.lineSpacing}';
                body.style.fontFamily = '${settings.fontFamily}';
           
            
                if (${settings.isPaged}) {
                    body.style.margin = '0';
                    body.style.height = '100vh';
                    body.style.overflowX = 'scroll';
                    body.style.overflowY = 'hidden';
                    
                    body.style.display = 'block';
                    body.style.width = '100vw';
                    body.style.maxWidth = '100vw';
                    
            
                    body.style.webkitColumnWidth = window.innerWidth + 'px';
                    body.style.webkitColumnGap = '0px';
                    
                    body.style.columnWidth = window.innerWidth + 'px';
                    body.style.columnGap = '0px';
            
                    document.documentElement.style.overflow = 'hidden';
                } else {
                    body.style.height = 'auto';
                    body.style.overflow = 'auto';
            
                    body.style.columnWidth = 'auto';
                    body.style.columnGap = 'normal';
                    
                    body.style.scrollSnapType = 'none';
                    document.documentElement.style.overflow = 'auto';
                }
            })();
            """.trimIndent()

        webView.evaluateJavascript(js, null)
        webView.evaluateJavascript(
            "document.body.scrollWidth / window.innerWidth"
        ) {
            Log.d("PAGES", it)
        }
    }

    private val gestureDetector by lazy {
        GestureDetector(requireContext(), object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                return true
            }
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (e1 == null) return false

                val diffX = e2.x - e1.x

                if (kotlin.math.abs(diffX) > 1) {
                    if (diffX < 0) {
                        nextPage()
                    } else {
                        prevPage()
                    }
                    return true
                }
                return false
            }
        })
    }

    private fun nextPage() {
        Log.d("PAGE", "NEXT")
        webView.evaluateJavascript(
            """
            (function() {
                const pageWidth = window.innerWidth;
                const currentPage = Math.round(window.scrollX / pageWidth);
                const nextPage = currentPage + 1;
    
                window.scrollTo({
                    left: nextPage * pageWidth,
                    behavior: 'auto'
                });
            })();
            """.trimIndent(),
            null
        )
    }

    private fun prevPage() {
        webView.evaluateJavascript(
            """
            (function() {
                const pageWidth = window.innerWidth;
                const currentPage = Math.round(window.scrollX / pageWidth);
                const prevPage = currentPage - 1;
                window.scrollTo({
                    left: prevPage * pageWidth,
                    behavior: 'instant'
                });
            })();
            """.trimIndent(),
            null
        )
    }

}