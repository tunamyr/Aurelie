package com.aurelie.ui.main

import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.aurelie.R
import com.aurelie.data.local.AppDatabase
import com.aurelie.data.local.MoodEntity
import com.aurelie.data.repository.MoodRepository
import com.aurelie.databinding.ActivityMainBinding
import com.aurelie.ui.adapter.MoodAdapter
import com.aurelie.utils.Constants
import com.aurelie.viewmodel.MainViewModel
import com.aurelie.viewmodel.MainViewModelFactory
import com.aurelie.worker.ReminderWorker
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDependencies()
        setupWorker()
        setupSwipeToDelete()

        binding.fabAddMood.setOnClickListener {
            val intent = Intent(this, AddEditMoodActivity::class.java)
            startActivity(intent)
        }

        // Veri Gözlemleme
        viewModel.allMoods.observe(this) { moods ->
            setupChart(moods)
            updateRecyclerView()

            // Son eklenen duyguya göre halkanın rengini güncelle
            if (moods.isNotEmpty()) {
                binding.moodStatusCircle.setMoodColor(moods.first().moodScore)
            }
        }

        viewModel.dailyQuote.observe(this) { updateRecyclerView() }
        viewModel.getQuote()

        // Dil Değiştirme Butonu
        binding.btnChangeLanguage.setOnClickListener { toggleLanguage() }
    }

    private fun updateRecyclerView() {
        val moods = viewModel.allMoods.value ?: emptyList()
        val quote = viewModel.dailyQuote.value

        val combinedList = mutableListOf<Any>()
        if (quote != null) combinedList.add(quote)
        combinedList.addAll(moods)

        binding.recyclerView.adapter = MoodAdapter(combinedList) { selectedMood ->

            val intent = Intent(this, AddEditMoodActivity::class.java).apply {
                putExtra("MOOD_ID", selectedMood.id)
                putExtra("NOTE", selectedMood.note)
                putExtra("SCORE", selectedMood.moodScore)
            }
            startActivity(intent)
        }
    }

    // Grafik Kurulumu (Dinamik Renkli)
    private fun setupChart(moods: List<MoodEntity>) {
        if (moods.isEmpty()) { binding.moodChart.clear(); return }

        val lastTenMoods = moods.take(10).asReversed()
        val entries = lastTenMoods.mapIndexed { i, m -> Entry(i.toFloat(), m.moodScore.toFloat()) }

        val circleColors = lastTenMoods.map { getMoodColor(it.moodScore) }
        val lineColors = mutableListOf<Int>()
        for (i in 0 until lastTenMoods.size - 1) {
            lineColors.add(getMoodColor(lastTenMoods[i + 1].moodScore))
        }

        val dataSet = LineDataSet(entries, getString(R.string.mood_history_label)).apply {
            if (lineColors.isNotEmpty()) colors = lineColors
            setCircleColors(circleColors)
            lineWidth = 3f
            circleRadius = 5f
            setDrawCircleHole(false)
            setDrawValues(false)
        }

        binding.moodChart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            animateX(800)
            xAxis.setDrawGridLines(false)
            axisRight.isEnabled = false
            invalidate()
        }
    }

    private fun getMoodColor(score: Int): Int {
        return when (score) {
            5 -> Color.parseColor("#4CAF50")
            3 -> Color.parseColor("#FFC107")
            1 -> Color.parseColor("#F44336")
            else -> Color.parseColor("#6200EE")
        }
    }

    private fun toggleLanguage() {
        val currentLang = resources.configuration.locales.get(0).language
        val newLang = if (currentLang == "tr") "en" else "tr"
        val locale = Locale(newLang)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
        recreate()
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder): Boolean = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position > 0) {
                    viewModel.allMoods.value?.get(position - 1)?.let {
                        viewModel.deleteMood(it)
                        playDeleteSound()
                    }
                } else {
                    binding.recyclerView.adapter?.notifyItemChanged(0)
                }
            }
        }
        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.recyclerView)
    }

    private fun setupDependencies() {
        val db = AppDatabase.getDatabase(this)
        val rf = Retrofit.Builder().baseUrl(Constants.BASE_URL).addConverterFactory(GsonConverterFactory.create()).build()
        val api = rf.create(com.aurelie.data.remote.ApiService::class.java)
        viewModel = ViewModelProvider(this, MainViewModelFactory(MoodRepository(db.moodDao(), api)))[MainViewModel::class.java]
    }

    private fun playDeleteSound() {
        try { MediaPlayer.create(this, R.raw.success_sound).apply { start(); setOnCompletionListener { release() } } } catch (e: Exception) {}
    }

    private fun setupWorker() {
        WorkManager.getInstance(this).enqueue(OneTimeWorkRequestBuilder<ReminderWorker>().build())
    }
}