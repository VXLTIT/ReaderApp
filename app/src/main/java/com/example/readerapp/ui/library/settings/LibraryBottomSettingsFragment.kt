package com.example.readerapp.ui.library.settings

import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.readerapp.R
import com.example.readerapp.domain.model.BookSort
import com.example.readerapp.domain.model.LibraryViewMode
import com.example.readerapp.ui.library.LibraryViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import androidx.core.graphics.toColorInt

class LibraryBottomSettingsFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance() = LibraryBottomSettingsFragment()
    }

    private val viewModel: LibraryViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.prepareTagSelection()

        setupViewModeChips(view)
        setupSortChips(view)
        setupFilterChips(view)
        setupTags(view)
        setupApply(view)
        observeApplyVisibility(view)
        setupStaticChipsStyle(view)
    }

    private fun setupApply(view: View) {
        view.findViewById<View>(R.id.btnApply).setOnClickListener {
            viewModel.applySelectedTags()
            dismiss()
        }
    }

    private fun setupStaticChipsStyle(view: View) {
        val chipIds = listOf(
            R.id.list_mode, R.id.grid_mode,
            R.id.sortNewest, R.id.sortOldest, R.id.sortByNameASC,
            R.id.onlyFavorites
        )

        chipIds.forEach { id ->
            view.findViewById<Chip>(id)?.let { chip ->
                chip.shapeAppearanceModel = chip.shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(24f)
                    .build()

                chip.isCloseIconVisible = false

                updateChipStyle(chip)
            }
        }
    }

    private fun setupViewModeChips(view: View) {
        val group = view.findViewById<ChipGroup>(R.id.view_mode_group)

        viewModel.viewMode.observe(viewLifecycleOwner) { mode ->
            val chipId = if (mode == LibraryViewMode.LIST) R.id.list_mode else R.id.grid_mode
            group.check(chipId)
            for (i in 0 until group.childCount) {
                (group.getChildAt(i) as? Chip)?.let { updateChipStyle(it) }
            }
        }

        group.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            when (selectedId) {
                R.id.list_mode -> viewModel.setViewMode(LibraryViewMode.LIST)
                R.id.grid_mode -> viewModel.setViewMode(LibraryViewMode.GRID)
            }
            // Перерисовываем стили всех чипов в этой группе
            for (i in 0 until group.childCount) {
                (group.getChildAt(i) as? Chip)?.let { updateChipStyle(it) }
            }
        }
    }

    // 3. Обновляем сортировку (Sort)
    private fun setupSortChips(view: View) {
        val group = view.findViewById<ChipGroup>(R.id.sortGroupChips)

        group.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull()
            when (selectedId) {
                R.id.sortNewest -> viewModel.updateSort(BookSort.DATE_DESC)
                R.id.sortOldest -> viewModel.updateSort(BookSort.DATE_ASC)
                R.id.sortByNameASC -> viewModel.updateSort(BookSort.TITLE_ASC)
            }
            // Перерисовываем стили всех чипов в группе
            for (i in 0 until group.childCount) {
                (group.getChildAt(i) as? Chip)?.let { updateChipStyle(it) }
            }
        }
    }

    // 4. Обновляем фильтр (Favorites)
    private fun setupFilterChips(view: View) {
        val chipFavorites = view.findViewById<Chip>(R.id.onlyFavorites)
        chipFavorites.setOnCheckedChangeListener { _, isChecked ->
            updateChipStyle(chipFavorites)
            // viewModel.setOnlyFavorites(isChecked)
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
            chip.chipIconTint = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        } else {
            chip.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_background)
            )
            chip.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.secondary_text))
            chip.chipStrokeColor = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_stroke)
            )
            chip.chipStrokeWidth = 3f
            chip.chipIconTint = android.content.res.ColorStateList.valueOf(
                androidx.core.content.ContextCompat.getColor(context, R.color.card_stroke)
            )
        }
    }


    private fun setupTags(view: View) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.tagsGroup)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                combine(
                    viewModel.tags,
                    viewModel.selectedTagsTemp
                ) { tags, selected ->
                    tags to selected
                }.collect { (tags, selected) ->
                    chipGroup.removeAllViews()

                    tags.forEach { tag ->
                        val chip = Chip(requireContext()).apply {
                            text = tag.name
                            isCheckable = true
                            isChecked = tag.tagId in selected

                            updateChipStyle(this)
                            setOnClickListener {
                                viewModel.toggleTag(tag.tagId)
                                updateChipStyle(this)
                            }
                        }

                        chipGroup.addView(chip)
                    }
                }
            }
        }
    }

    private fun observeApplyVisibility(view: View) {
        val btnApply = view.findViewById<View>(R.id.btnApply)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.hasTagChanges.collect { hasChanges ->
                btnApply.visibility = if (hasChanges) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_library_bottom_settings, container, false)
    }


}