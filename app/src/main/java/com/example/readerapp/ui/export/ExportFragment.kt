package com.example.readerapp.ui.export

import android.annotation.SuppressLint
import android.content.Intent
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.readerapp.databinding.FragmentExportBinding
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.graphics.toColorInt
import androidx.core.text.color
import com.example.readerapp.R

@AndroidEntryPoint
class ExportFragment : Fragment() {

    companion object {
        fun newInstance() = ExportFragment()
    }
    private var _binding: FragmentExportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ExportViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentExportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateStats()
        setupObservers()

        binding.footer.btnExport.setOnClickListener {
            val selectedCollections = binding.collectionChipGroup.checkedChipIds.map { id ->
                binding.collectionChipGroup.findViewById<Chip>(id).tag as Long
            }.toSet()

            val selectedTags = binding.tagChipGroup.checkedChipIds.map { id ->
                binding.tagChipGroup.findViewById<Chip>(id).tag as Long
            }.toSet()

            viewModel.performComplexExport(selectedCollections, selectedTags)
        }
    }

    @SuppressLint("StringFormatMatches")
    private fun setupObservers() {
        viewModel.collections.observe(viewLifecycleOwner) { list ->
            binding.collectionChipGroup.removeAllViews()
            list?.forEach { collection ->
                binding.collectionChipGroup.addView(createFilterChip(collection.name, collection.collectionId))
            }
        }

        viewModel.tags.observe(viewLifecycleOwner) { list ->
            binding.tagChipGroup.removeAllViews()
            list?.forEach { tag ->
                binding.tagChipGroup.addView(createFilterChip(tag.name, tag.tagId))
            }
        }

        viewModel.exportUri.observe(viewLifecycleOwner) { uri ->
            uri?.let {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_STREAM, it)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, getString(R.string.save_archive)))
                viewModel.resetExportUri()
            }
        }

        viewModel.filteredBooksCount.observe(viewLifecycleOwner) { count ->
            binding.footer.tvSelectionSummary.text = getString(R.string.books_selected_count, count)
        }

        viewModel.filteredBooksSize.observe(viewLifecycleOwner) { size ->
            binding.footer.tvSizeEstimate.text =
                getString(R.string.approximate_size_num, formatFileSize(size))
        }
    }

    private fun createFilterChip(label: String, id: Long): Chip {
        return Chip(requireContext()).apply {
            text = label
            isCheckable = true
            tag = id

            shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(24f)
                .build()

            isCloseIconVisible = false
            isCheckedIconVisible = true

            updateChipStyle(this)

            setOnCheckedChangeListener { _, isChecked ->
                updateChipStyle(this)
                updateStats()
            }
        }
    }

    private fun updateChipStyle(chip: Chip) {
        val context = chip.context
        val isNight = (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        if (chip.isChecked) {
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.purple_500)
            )
            chip.setTextColor(if (isNight) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            chip.chipStrokeWidth = 0f
            chip.checkedIconTint = android.content.res.ColorStateList.valueOf(
                if (isNight) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            )
        } else {
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_background)
            )
            chip.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.secondary_text))
            chip.chipStrokeColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_stroke)
            )
            chip.chipStrokeWidth = 3f
        }
    }

    private fun updateStats() {
        val selectedCollections = binding.collectionChipGroup.checkedChipIds.map { id ->
            binding.collectionChipGroup.findViewById<Chip>(id).tag as Long
        }.toSet()

        val selectedTags = binding.tagChipGroup.checkedChipIds.map { id ->
            binding.tagChipGroup.findViewById<Chip>(id).tag as Long
        }.toSet()

        viewModel.updateFilterStats(selectedCollections, selectedTags)
    }

    private fun formatFileSize(sizeInBytes: Long): String {
        if (sizeInBytes <= 0) return getString(R.string._0_B)
        val units = arrayOf(getString(R.string.B), getString(R.string.KB),
            getString(R.string.MB), getString(R.string.GB), getString(R.string.TB)
        )
        val digitGroups = (Math.log10(sizeInBytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format("%.1f %s", sizeInBytes / Math.pow(1024.0, digitGroups.toDouble()), units[digitGroups])
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}