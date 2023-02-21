package com.tanti.tantiapp.ui.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tanti.tantiapp.data.model.BudgetModel
import com.tanti.tantiapp.databinding.BudgetItemBinding
import com.tanti.tantiapp.shared.ItemClickListener

class BudgetAdapter(
    var budgetList: List<BudgetModel>,
) : RecyclerView.Adapter<BudgetAdapter.ViewHolder>() {
    lateinit var itemClickListener: ItemClickListener

    inner class ViewHolder(val binding: BudgetItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = BudgetItemBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder){
            with(budgetList[position]){
                binding.budgetAmount.text = "S/ $amount"
                binding.budgetName.text = "$name"

                binding.budgetItem.setOnLongClickListener {
                    itemClickListener.onItemClick(it, position)
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return budgetList.size
    }

    fun update(budget: List<BudgetModel>) {
        budgetList = budget
    }

    fun clickListener(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }
}