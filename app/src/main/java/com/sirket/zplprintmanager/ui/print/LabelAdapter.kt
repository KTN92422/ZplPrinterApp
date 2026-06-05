package com.sirket.zplprintmanager.ui.print

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sirket.zplprintmanager.data.model.LabelTemplate
import com.sirket.zplprintmanager.databinding.ItemLabelBinding

class LabelAdapter(
    private val onLabelClick: (LabelTemplate) -> Unit
) : ListAdapter<LabelTemplate, LabelAdapter.LabelViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LabelViewHolder {
        val binding = ItemLabelBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LabelViewHolder(binding, onLabelClick)
    }

    override fun onBindViewHolder(holder: LabelViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LabelViewHolder(
        private val binding: ItemLabelBinding,
        private val onLabelClick: (LabelTemplate) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(label: LabelTemplate) {
            binding.apply {
                labelName.text = label.name
                labelPreview.text = "Etiketi Yazdır"
                root.setOnClickListener { 
                    onLabelClick(label) 
                }
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<LabelTemplate>() {
        override fun areItemsTheSame(oldItem: LabelTemplate, newItem: LabelTemplate) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: LabelTemplate, newItem: LabelTemplate) =
            oldItem == newItem
    }
}