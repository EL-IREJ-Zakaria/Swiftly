package com.example.swiftly.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.swiftly.R
import com.example.swiftly.data.local.entity.Transaction
import com.example.swiftly.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter(private val onItemClick: (Transaction) -> Unit) : 
    ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TransactionViewHolder(
        private val binding: ItemTransactionBinding,
        private val onItemClick: (Transaction) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(transaction: Transaction) {
            binding.tvTransactionTitle.text = transaction.title
            
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            binding.tvTransactionDate.text = sdf.format(Date(transaction.date))
            
            val amountStr = String.format(Locale.getDefault(), "$%.2f", transaction.amount)
            if (transaction.type == "Expense") {
                binding.tvTransactionAmount.text = "-$amountStr"
                binding.tvTransactionAmount.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.holo_red_dark))
            } else {
                binding.tvTransactionAmount.text = "+$amountStr"
                binding.tvTransactionAmount.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.holo_green_dark))
            }

            // Simple icon mapping (requires actual drawables in a real app)
            // binding.ivCategoryIcon.setImageResource(getIconForCategory(transaction.category))

            binding.root.setOnClickListener { onItemClick(transaction) }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction) = oldItem == newItem
    }
}
