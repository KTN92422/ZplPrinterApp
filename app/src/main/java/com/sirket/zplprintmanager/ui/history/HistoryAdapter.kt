package com.sirket.zplprintmanager.ui.history

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.View
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sirket.zplprintmanager.R
import com.sirket.zplprintmanager.data.model.PrintLog
import com.sirket.zplprintmanager.databinding.ItemLogBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val onLogClick: (PrintLog) -> Unit
) : ListAdapter<PrintLog, HistoryAdapter.LogViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding, onLogClick)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LogViewHolder(
        private val binding: ItemLogBinding,
        private val onLogClick: (PrintLog) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(log: PrintLog) {
            binding.apply {
                val context = binding.root.context

                // Label Name
                labelNameLog.text = log.labelName

                // Status with icon and color
                val isSuccess = log.status == "SUCCESS"
                statusLog.text = if (isSuccess) "Başarılı" else "Başarısız"
                statusLog.setTextColor(
                    if (isSuccess)
                        context.getColor(R.color.success_green)
                    else
                        context.getColor(R.color.md_theme_light_error)
                )

                // Status Icon
                statusIcon.setImageResource(
                    if (isSuccess)
                        android.R.drawable.ic_menu_view // Placeholder - should be a checkmark icon
                    else
                        android.R.drawable.ic_dialog_alert // Placeholder - should be an error icon
                )
                statusIcon.setColorFilter(
                    if (isSuccess)
                        context.getColor(R.color.success_green)
                    else
                        context.getColor(R.color.md_theme_light_error)
                )

                // Timestamp
                val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))
                val date = Date(log.timestamp)
                timestampLog.text = dateFormat.format(date)

                // Error Message
                if (!log.errorMessage.isNullOrEmpty() && !isSuccess) {
                    errorMessageLog.visibility = View.VISIBLE
                    errorMessageLog.text = log.errorMessage
                } else {
                    errorMessageLog.visibility = View.GONE
                }

                root.setOnClickListener { onLogClick(log) }
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<PrintLog>() {
        override fun areItemsTheSame(oldItem: PrintLog, newItem: PrintLog) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: PrintLog, newItem: PrintLog) =
            oldItem == newItem
    }
}