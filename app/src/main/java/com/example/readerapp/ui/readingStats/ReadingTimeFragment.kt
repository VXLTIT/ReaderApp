package com.example.readerapp.ui.readingStats

import android.graphics.Color
import androidx.fragment.app.viewModels
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.readerapp.R
import com.example.readerapp.data.model.ReadingTimeEntry
import com.example.readerapp.ui.adapter.ReadingTimeAdapter
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.core.graphics.toColorInt
import com.example.readerapp.data.model.DailyStat
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class ReadingTimeFragment : Fragment() {

    companion object {
        fun newInstance() = ReadingTimeFragment()
    }

    private val viewModel: ReadingTimeViewModel by viewModels()
    private lateinit var barChart: BarChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_reading_time, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = ReadingTimeAdapter()
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        barChart = view.findViewById(R.id.barChart)
        val btnCalendar = view.findViewById<ImageView>(R.id.btnCalendar)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        setupChart()

        btnCalendar.setOnClickListener { showDateRangePicker() }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.bookStats.collect { timeElements ->
                        adapter.submitList(timeElements)
                    }
                }
                launch {
                    viewModel.dailyStats.collect { stats ->
                        updateChartData(stats)
                    }
                }
                //Log.d("DAO", "Данные: ${viewModel.readingTimeList}")
            }
        }
    }

    private fun showDateRangePicker() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(getString(R.string.select_period))
            .build()

        picker.addOnPositiveButtonClickListener { range ->
            viewModel.setDateRange(range.first, range.second)
        }
        picker.show(childFragmentManager, "range_picker")
    }

    private fun setupChart() {
        barChart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setScaleEnabled(false)
            setPinchZoom(false)
            setDrawGridBackground(false)
            setDrawBarShadow(true)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                setDrawAxisLine(false)
                textColor = Color.GRAY
                yOffset = 10f
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = "#E5E5EA".toColorInt()
                setDrawAxisLine(false)
                textColor = Color.GRAY
                axisMinimum = 0f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float) = "${value.toInt()} м"
                }
            }
            axisRight.isEnabled = false
        }
    }

    private fun updateChartData(stats: List<DailyStat>) {
        if (stats.isEmpty()) {
            barChart.clear()
            return
        }

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()
        val sdf = SimpleDateFormat("dd.MM", Locale.getDefault())

        stats.forEachIndexed { index, stat ->
            val minutes = stat.dailyTotal / 60000f
            entries.add(BarEntry(index.toFloat(), minutes))
            labels.add(sdf.format(Date(stat.dayTimestamp)))
        }

        val dataSet = BarDataSet(entries, getString(R.string.minutes)).apply {
            color = "#34C759".toColorInt()
            setDrawValues(false)
            highLightColor = "#248A3D".toColorInt()
        }

        barChart.apply {
            data = BarData(dataSet)
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                labelCount = labels.size
                setGranularity(1f)
                isGranularityEnabled = true
            }
            animateY(500)
            invalidate()
        }
    }

}