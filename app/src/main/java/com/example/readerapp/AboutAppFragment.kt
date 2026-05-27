package com.example.readerapp

import android.content.Intent
import android.net.Uri
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.net.toUri

class AboutAppFragment : Fragment() {

    companion object {
        fun newInstance() = AboutAppFragment()
    }

    private val viewModel: AboutAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_about_app, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvVersion).text =
            getString(R.string.Version_num, BuildConfig.VERSION_NAME)

        view.findViewById<View>(R.id.btnWebsite).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, "https://github.com/VXLTIT".toUri())
            startActivity(intent)
        }

        view.findViewById<View>(R.id.btnContact).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = "mailto:support@readerapp.com".toUri()
                putExtra(Intent.EXTRA_SUBJECT, "ReaderAppD Feedback")
            }
            startActivity(intent)
        }
    }
}