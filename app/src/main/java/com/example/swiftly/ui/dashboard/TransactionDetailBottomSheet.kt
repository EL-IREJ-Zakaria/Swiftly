package com.example.swiftly.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.swiftly.data.local.entity.Transaction
import com.example.swiftly.databinding.DialogTransactionDetailsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionDetailBottomSheet(private val transaction: Transaction) : BottomSheetDialogFragment() {

    private var _binding: DialogTransactionDetailsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogTransactionDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvDetailTitle.text = transaction.title
        binding.tvDetailCategory.text = transaction.category
        
        val sdf = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        binding.tvDetailDate.text = sdf.format(Date(transaction.date))

        val amountStr = String.format(Locale.getDefault(), "$%.2f", transaction.amount)
        binding.tvDetailAmount.text = if (transaction.type == "Expense") "-$amountStr" else "+$amountStr"

        binding.btnClose.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "TransactionDetailBottomSheet"
    }
}
