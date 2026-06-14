package com.example.readerapp.ui.reader.pdfReader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.databinding.FragmentPdfSettingsBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class PdfSettingsBottomSheetFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = PdfSettingsBottomSheetFragment()
    }

    private val viewModel: PdfReaderViewModel by activityViewModels()
    private var _binding: FragmentPdfSettingsBottomSheetBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeSettings()
    }

    fun setupUI() {
        binding.switchPaged.isChecked = false

        binding.switchPaged.setOnCheckedChangeListener{ _, isChecked ->
            viewModel.updatePaged(isChecked)
        }

        binding.resetBtn.setOnClickListener {
            viewModel.updatePaged(false)
        }

    }

    private fun observeSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { settings ->
                    binding.switchPaged.isChecked = settings.isPaged
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPdfSettingsBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}