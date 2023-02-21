package com.tanti.tantiapp.ui.view.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tanti.tantiapp.data.model.IncomeModel
import com.tanti.tantiapp.databinding.IncomeItemBinding
import com.tanti.tantiapp.shared.ItemClickListener

class IncomesAdapter(
    var incomesList: List<IncomeModel>,
) : RecyclerView.Adapter<IncomesAdapter.ViewHolder>() {
    lateinit var itemClickListener: ItemClickListener

    inner class ViewHolder(val binding: IncomeItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = IncomeItemBinding
            .inflate(LayoutInflater.from(parent.context), parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder){
            with(incomesList[position]){
                binding.incomeAmount.text = "S/ $amount"
                binding.incomeName.text = "$name"

                binding.incomeItem.setOnLongClickListener {
                    itemClickListener.onItemClick(it, position)
                    true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return incomesList.size
    }

    fun update(incomes: List<IncomeModel>) {
        incomesList = incomes
    }

    fun clickListener(itemClickListener: ItemClickListener) {
        this.itemClickListener = itemClickListener
    }
}