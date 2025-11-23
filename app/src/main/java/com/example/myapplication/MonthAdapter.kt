package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class MonthAdapter(
    private val months: List<String>,         // ["Tháng 1" hoặc "Jan"...]
    private var selectedMonth: Int,           // 0..11
    private val onMonthSelected: (Int) -> Unit
) : RecyclerView.Adapter<MonthAdapter.MonthViewHolder>() {

    inner class MonthViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMonth: TextView = itemView.findViewById(R.id.tvMonth)

        init {
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION || pos == selectedMonth) return@setOnClickListener

                // Thay đổi lựa chọn
                val old = selectedMonth
                selectedMonth = pos

                // Refresh item cũ + mới
                if (old in 0 until itemCount) notifyItemChanged(old)
                notifyItemChanged(selectedMonth)

                onMonthSelected(selectedMonth)
            }

            tvMonth.setOnClickListener { itemView.performClick() }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonthViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_month, parent, false)
        return MonthViewHolder(view)
    }

    override fun onBindViewHolder(holder: MonthViewHolder, position: Int) {
        holder.tvMonth.text = months[position]

        val context = holder.itemView.context
        val isSelected = (position == selectedMonth)

        // Dùng chung background selector
        holder.tvMonth.setBackgroundResource(R.drawable.month_selector_background)

        // Dùng ColorStateList selector cho text
        holder.tvMonth.setTextColor(
            ContextCompat.getColorStateList(context, R.color.month_selector_text_color)
        )

        // Quan trọng: set state để selector biết
        holder.tvMonth.isSelected = isSelected
    }


    override fun getItemCount() = months.size
}
