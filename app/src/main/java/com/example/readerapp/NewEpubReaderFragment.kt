package com.example.readerapp

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.example.readerapp.ui.reader.epubReader.EpubReaderFragment
import kotlinx.coroutines.launch
import nl.siegmann.epublib.browsersupport.Navigator
import okhttp3.OkHttpClient
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.publication.asset.PublicationAsset
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.http.DefaultHttpClient
import java.io.File
import org.readium.r2.streamer.PublicationParser

private const val ARG_BOOK_ID = "bookId"


class NewEpubReaderFragment : Fragment() {

    companion object {
        fun newInstance(bookId: Long) : EpubReaderFragment {
            return EpubReaderFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_BOOK_ID, bookId)
                }
            }
        }
    }
    private var bookId: Long = -1


    private val viewModel: NewEpubReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_new_epub_reader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            val epubFile: File = viewModel.getFileByBookId(bookId)
            val asset = PublicationAsset.File(epubFile)

            // === 3. Оберните в EpubPackage ===
            val epubPackage = EpubPackage(asset)

            // === 4. Разберите в Publication ===
            val publication = PublicationParser().parse(epubPackage, requireContext())

            // === 5. Настройка (опционально) ===
            val config = R2Configuration()

            // === 6. Инициализация WebView ===
            epubWebView.init(publication, config)

        }

    }

}