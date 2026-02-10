package com.aurelie.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.aurelie.data.local.MoodEntity
import com.aurelie.databinding.ItemMoodRecordBinding
import com.aurelie.databinding.ItemDailyQuoteBinding
import com.aurelie.data.remote.QuoteModel

class MoodAdapter(
    private val items: List<Any>,
    private val onMoodClick: (MoodEntity) -> Unit // MainActivity'den gelen tıklama fonksiyonu
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_QUOTE = 0
    private val TYPE_MOOD = 1

    override fun getItemViewType(position: Int): Int = if (items[position] is QuoteModel) TYPE_QUOTE else TYPE_MOOD

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_QUOTE) {
            QuoteViewHolder(ItemDailyQuoteBinding.inflate(inflater, parent, false))
        } else {
            MoodViewHolder(ItemMoodRecordBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MoodViewHolder && item is MoodEntity) {
            holder.bind(item)
            holder.itemView.setOnClickListener { onMoodClick(item) } // Tıklama olayı
        } else if (holder is QuoteViewHolder && item is QuoteModel) {
            holder.bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class MoodViewHolder(private val binding: ItemMoodRecordBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mood: MoodEntity) {
            binding.tvMoodName.text = mood.moodName
            binding.tvMoodNote.text = mood.note
            binding.tvDate.text = android.text.format.DateFormat.format("dd/MM/yyyy", mood.date)
        }
    }

    class QuoteViewHolder(private val binding: ItemDailyQuoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: QuoteModel) {
            binding.quote = item
            binding.executePendingBindings()
        }
    }
}