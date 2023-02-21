package com.tanti.tantiapp.ui.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tanti.tantiapp.data.model.ExpenseModel
import com.tanti.tantiapp.databinding.ExpenseItemBinding
import com.tanti.tantiapp.shared.ItemClickListener

class ExpensesAdapter(
    var expensesList: List<ExpenseModel>,
) : RecyclerView.Adapter<ExpensesAdapter.ViewHolder>() {
    lateinit var itemClickListener: ItemClickListener

    inner class ViewHolder(val binding: ExpenseItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ExpenseItemBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder){
            with(expensesList[position]){
                binding.expenseAmount.text = "S/ $amount"
                binding.expenseName.text = "$name"

                binding.expenseItem.setOnLongClickListener {
                    itemClickListener.onItemClick(it, position)
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return expensesList.size
    }

    fun update(expenses: List<ExpenseModel>) {
        expensesList = expenses
    }

    fun clickListener(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }
}