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
import kotlin.math.abs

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


        val gestureDetector = GestureDetector(requireContext(), SwipeGestureListener(webView))
        webView.setOnTouchListener { v, event ->
            val handled = gestureDetector.onTouchEvent(event)

            val isPaged = viewModel.settings.value.isPaged

            if (isPaged) {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        v.parent.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_MOVE -> return@setOnTouchListener true
                }
            }

            handled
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
                lifecycleScope.launch {
                    applySettings(viewModel.settings.value)
                }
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
            
                body.style.fontSize = '${settings.fontSize}px';
//                body.style.paddingLeft = '${settings.horizontalPadding}px';
//                body.style.paddingRight = '${settings.horizontalPadding}px';
                body.style.lineHeight = '${settings.lineSpacing}';
                body.style.fontFamily = '${settings.fontFamily}';
           
            
                if (${settings.isPaged}) {
                    document.documentElement.style.height = '100%';
                    document.documentElement.style.overflow = 'hidden';
                
                    document.documentElement.style.scrollBehavior = 'auto';
                    body.style.scrollBehavior = 'auto';
                
                    body.style.margin = '0';
                    body.style.padding = '0';
                    body.style.height = '100vh';
                    body.style.width = '100vw';
                    
                    body.style.columnWidth = '100vw';
                    body.style.columnGap = '0px';
                    body.style.webkitColumnWidth = '100vw';
                    body.style.webkitColumnGap = '0px';
                
                    body.style.overflowY = 'hidden';
                    body.style.overflowX = 'scroll';
                    body.style.touchAction = 'none'
                    
                } else {
                    body.style.height = 'auto';
                    
                    body.style.touchAction = 'auto';
            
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
        webView.evaluateJavascript("""
            console.log("Window Width: " + window.innerWidth);
            console.log("Body ScrollWidth: " + document.body.scrollWidth);
            console.log("Doc ScrollWidth: " + document.documentElement.scrollWidth);
            """,
            null)
    }

    class SwipeGestureListener(private val webView: WebView) :
        GestureDetector.SimpleOnGestureListener() {
            private val SWIPE_THRESHOLD = 100
            private val SWIPE_VELOCITY_THRESHOLD = 100

        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null) return false

            val diffX = e2.x - e1.x
            val diffY = e2.y - e1.y

            if (abs(diffX) > abs(diffY)) {
                if (abs(diffX) > SWIPE_THRESHOLD &&
                    abs(velocityX) > SWIPE_VELOCITY_THRESHOLD
                ) {
                    if (diffX > 0) {
                        prevPage()
                    } else {
                        nextPage()
                    }
                    return true
                }
            }
            return false
        }
        private fun nextPage() {
            Log.d("PAGE", "NEXT")
            webView.evaluateJavascript("""
        (function() {
            const step = window.innerWidth;
            document.body.scrollLeft += step;
        })();
    """.trimIndent()) {
                webView.evaluateJavascript("document.body.scrollLeft") { scroll ->
                    Log.d("SCROLL_POS", "New scroll: $scroll")
                }
            }
        }

        private fun prevPage() {
            Log.d("PAGE", "PREV")
            webView.evaluateJavascript("""
                (function() {
                const step = window.innerWidth;
                document.body.scrollLeft -= step;
            })();
            """.trimIndent(), null)
        }
    }

}

