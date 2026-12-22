package com.example.leanmasscalculator


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.leanmasscalculator.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryAdapter(
    private val entries: MutableList<LBMHistory>,
    private val onDeleteClick: (LBMHistory) -> Unit
        ): RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {
    class HistoryViewHolder(val binding: ItemHistoryBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HistoryViewHolder(binding)
    }
    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val entry = entries[position]
        val b = holder.binding
        val context = b.root.context

        val dateFormatted = entry.date?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault()).format(it)
        } ?: "No date"

        b.tvDate.text    = dateFormatted
        b.tvLBM.text     = String.format(Locale.getDefault(), "%.1f kg", entry.lbm)
        b.tvWeight.text = context.getString(R.string.history_weight_format, entry.weight.toString())
        b.tvHeight.text = context.getString(R.string.history_height_format, entry.height.toString())
        b.tvGender.text = context.getString(R.string.history_gender_format, entry.gender)

        if (entry.isSatisfait) {
            b.chipStatus.text = context.getString(R.string.status_satisfactory)
            b.chipStatus.setChipBackgroundColorResource(R.color.green_light)
        } else {
            b.chipStatus.text = context.getString(R.string.status_to_monitor)
            b.chipStatus.setChipBackgroundColorResource(R.color.orange_light)
        }

        b.btnDelete.setOnClickListener { onDeleteClick(entry) }
    }
    override fun getItemCount() = entries.size

    fun removeItem(entry: LBMHistory) {
        val index = entries.indexOf(entry)
        if (index != -1) {
            entries.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun clearAll() {
        val size = entries.size
        entries.clear()
        notifyItemRangeRemoved(0, size)
    }
}