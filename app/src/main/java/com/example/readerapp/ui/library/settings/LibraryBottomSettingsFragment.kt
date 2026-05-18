package com.example.readerapp.ui.library.settings

import android.content.res.ColorStateList
import android.graphics.Color
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.core.content.ContextCompat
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
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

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
        //setupFilterChips(view)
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
            //R.id.onlyFavorites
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
            refreshChipsStyle(group)
        }

        group.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val newMode = if (selectedId == R.id.list_mode) LibraryViewMode.LIST else LibraryViewMode.GRID

            if (viewModel.viewMode.value != newMode) {
                viewModel.setViewMode(newMode)
            }
        }
    }

    private fun setupSortChips(view: View) {
        val group = view.findViewById<ChipGroup>(R.id.sortGroupChips)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.queryFlow.map { it.sort }.distinctUntilChanged().collect { currentSort ->
                    val chipId = when (currentSort) {
                        BookSort.DATE_DESC -> R.id.sortNewest
                        BookSort.DATE_ASC -> R.id.sortOldest
                        BookSort.TITLE_ASC -> R.id.sortByNameASC
                        else -> null
                    }
                    chipId?.let {
                        group.check(it)
                        refreshChipsStyle(group)
                    }
                }
            }
        }

        group.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val newSort = when (selectedId) {
                R.id.sortNewest -> BookSort.DATE_DESC
                R.id.sortOldest -> BookSort.DATE_ASC
                R.id.sortByNameASC -> BookSort.TITLE_ASC
                else -> return@setOnCheckedStateChangeListener
            }

            if (viewModel.getCurrentSort() != newSort) {
                viewModel.updateSort(newSort)
                refreshChipsStyle(group)
            }
        }
    }

    private fun refreshChipsStyle(group: ChipGroup) {
        for (i in 0 until group.childCount) {
            (group.getChildAt(i) as? Chip)?.let { updateChipStyle(it) }
        }
    }

//    private fun setupFilterChips(view: View) {
//        val chipFavorites = view.findViewById<Chip>(R.id.onlyFavorites)
//        chipFavorites.setOnCheckedChangeListener { _, isChecked ->
//            updateChipStyle(chipFavorites)
//            // viewModel.setOnlyFavorites(isChecked)
//        }
//    }
    private fun updateChipStyle(chip: Chip) {
        val context = chip.context
        val isNight = (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        if (chip.isChecked) {
            chip.chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.purple_500)
            )
            chip.setTextColor(if (isNight) Color.BLACK else android.graphics.Color.WHITE)
            chip.chipStrokeWidth = 0f
            chip.chipIconTint = ColorStateList.valueOf(if (isNight) Color.BLACK else Color.WHITE)
        } else {
            chip.chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.card_background)
            )
            chip.setTextColor(ContextCompat.getColor(context, R.color.secondary_text))
            chip.chipStrokeColor = ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.card_stroke)
            )
            chip.chipStrokeWidth = 3f
            chip.chipIconTint = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.secondary_text))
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