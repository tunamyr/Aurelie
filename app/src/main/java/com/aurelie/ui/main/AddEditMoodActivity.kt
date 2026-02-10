package com.aurelie.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.aurelie.data.local.AppDatabase
import com.aurelie.data.local.MoodEntity
import com.aurelie.databinding.ActivityAddEditMoodBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddEditMoodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddEditMoodBinding
    private var existingMoodId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditMoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Düzenleme için mi gelindi kontrol et
        existingMoodId = intent.getIntExtra("MOOD_ID", -1)
        if (existingMoodId != -1) {
            binding.tvTitle.text = "Edit Your Entry"
            binding.etNote.setText(intent.getStringExtra("NOTE"))
            // Skora göre RadioButton seç
            when(intent.getIntExtra("SCORE", 3)) {
                5 -> binding.rbHappy.isChecked = true
                3 -> binding.rbNeutral.isChecked = true
                1 -> binding.rbSad.isChecked = true
            }
        }

        binding.btnSave.setOnClickListener { saveMood() }
    }

    private fun saveMood() {
        val score = when {
            binding.rbHappy.isChecked -> 5
            binding.rbSad.isChecked -> 1
            else -> 3
        }
        val name = when(score) { 5 -> "Happy"; 3 -> "Neutral"; else -> "Sad" }
        val note = binding.etNote.text.toString()

        val db = AppDatabase.getDatabase(this).moodDao()

        CoroutineScope(Dispatchers.IO).launch {
            if (existingMoodId == -1) {
                db.insertMood(MoodEntity(moodName = name, moodScore = score, date = System.currentTimeMillis(), note = note))
            } else {
                db.updateMood(MoodEntity(id = existingMoodId, moodName = name, moodScore = score, date = System.currentTimeMillis(), note = note))
            }
            finish() // Ana ekrana geri dön
        }
    }

}