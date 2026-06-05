package com.sirket.zplprintmanager.ui.printer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sirket.zplprintmanager.data.model.Printer
import com.sirket.zplprintmanager.databinding.ItemPrinterBinding

class PrinterAdapter(
    private val onPrinterClick: (Printer) -> Unit,
    private val onEditClick: (Printer) -> Unit,
    private val onDeleteClick: (Printer) -> Unit
) : ListAdapter<Printer, PrinterAdapter.PrinterViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrinterViewHolder {
        val binding = ItemPrinterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PrinterViewHolder(binding, onPrinterClick, onEditClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: PrinterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PrinterViewHolder(
        private val binding: ItemPrinterBinding,
        private val onPrinterClick: (Printer) -> Unit,
        private val onEditClick: (Printer) -> Unit,
        private val onDeleteClick: (Printer) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(printer: Printer) {
            binding.apply {
                // Gösterilen adı: DisplayName varsa onu göster, yoksa orijinal name'i göster
                printerName.text = printer.displayName ?: printer.name
                printerMac.text = printer.macAddress

                // Show default chip if printer is default
//                if (printer.isDefault) {
//                    defaultChip.visibility = android.view.View.VISIBLE
//                } else {
                    defaultChip.visibility = android.view.View.GONE
//                }

                root.setOnClickListener { onPrinterClick(printer) }
                editButton.setOnClickListener { onEditClick(printer) }
                deleteButton.setOnClickListener { onDeleteClick(printer) }
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Printer>() {
        override fun areItemsTheSame(oldItem: Printer, newItem: Printer) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Printer, newItem: Printer) =
            oldItem == newItem
    }
}