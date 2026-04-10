package com.aappultra56projihhmyroh.toneshifter.ui.adapter

import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aappultra56projihhmyroh.toneshifter.data.local.ToneShiftEntity
import com.aappultra56projihhmyroh.toneshifter.databinding.ItemToneShiftBinding
import java.text.SimpleDateFormat
import java.util.*

class ToneShiftAdapter(
    private val onSaveClick: (ToneShiftEntity) -> Unit,
    private val onDeleteClick: (ToneShiftEntity) -> Unit,
    private val onViewFull: (ToneShiftEntity) -> Unit,
    private val onViewDiff: (ToneShiftEntity) -> Unit
) : ListAdapter<ToneShiftEntity, ToneShiftAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemToneShiftBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemToneShiftBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ToneShiftEntity) {
            binding.toneLabel.text = "${item.selectedTones.uppercase()} TONE"
            binding.textPreview.text = item.rewrittenText
            
            val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
            binding.dateText.text = sdf.format(Date(item.timestamp))

            binding.viewFullButton.setOnClickListener { 
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onViewFull(item) 
            }
            binding.viewDiffButton.setOnClickListener { 
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onViewDiff(item) 
            }
            binding.moreButton.setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                // Potential popup menu here
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ToneShiftEntity>() {
        override fun areItemsTheSame(oldItem: ToneShiftEntity, newItem: ToneShiftEntity): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ToneShiftEntity, newItem: ToneShiftEntity): Boolean = oldItem == newItem
    }
}