package com.example.readerapp.ui.reader.txtReader

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.readerapp.R

class TxtReaderFragment : Fragment() {

    companion object {
        fun newInstance() = TxtReaderFragment()
    }

    private val viewModel: TxtReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_txt_reader, container, false)
    }
}