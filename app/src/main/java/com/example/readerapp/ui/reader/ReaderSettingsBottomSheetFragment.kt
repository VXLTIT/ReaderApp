package com.example.readerapp.ui.reader

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.databinding.FragmentReaderSettingsBottomSheetBinding
import com.example.readerapp.domain.model.TextAlignment
import com.example.readerapp.ui.reader.epubReader.HtmlReaderViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class ReaderSettingsBottomSheetFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = ReaderSettingsBottomSheetFragment()
    }

    private val viewModel: HtmlReaderViewModel by activityViewModels()
    private var _binding: FragmentReaderSettingsBottomSheetBinding? = null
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
        binding.sliderFontSize.addOnChangeListener { _, value, _ ->
            viewModel.updateFontSize(value)
        }

        binding.switchPaged.isChecked = false

        binding.switchPaged.setOnCheckedChangeListener{ _, isChecked ->
            viewModel.updatePaged(isChecked)
        }

        binding.sliderPadding.addOnChangeListener { _, value, _ ->
            viewModel.updatePadding(value.toInt())
        }

        binding.fontChipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val font = when (checkedIds.firstOrNull()) {
                R.id.chipSerif -> "serif"
                R.id.chipSans -> "sans"
                R.id.chipMono -> "monospace"
                else -> "serif"
            }
            viewModel.updateFont(font)
        }

        binding.toggleGroupAlignment.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val alignment = when (checkedId) {
                    R.id.btnAlignLeft -> TextAlignment.LEFT
                    R.id.btnAlignCenter -> TextAlignment.CENTER
                    R.id.btnAlignRight -> TextAlignment.RIGHT
                    R.id.btnAlignJustify -> TextAlignment.JUSTIFY
                    else -> TextAlignment.LEFT
                }
                viewModel.updateAlignment(alignment)
            }
        }

        binding.resetBtn.setOnClickListener {
            viewModel.resetToDefaultSettings()
        }

    }

    private fun observeSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { settings ->
                    binding.sliderFontSize.value = settings.fontSize
                    binding.switchPaged.isChecked = settings.isPaged
                    binding.sliderPadding.value = settings.horizontalPadding.toFloat()

                    val fontChipId = when (settings.fontFamily) {
                        "serif" -> R.id.chipSerif
                        "sans" -> R.id.chipSans
                        "monospace" -> R.id.chipMono
                        else -> R.id.chipSerif
                    }
                    binding.fontChipGroup.check(fontChipId)


                    val checkedId = when (settings.alignment) {
                        TextAlignment.LEFT -> R.id.btnAlignLeft
                        TextAlignment.CENTER -> R.id.btnAlignCenter
                        TextAlignment.RIGHT -> R.id.btnAlignRight
                        TextAlignment.JUSTIFY -> R.id.btnAlignJustify
                    }
                    binding.toggleGroupAlignment.check(checkedId)


                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReaderSettingsBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}