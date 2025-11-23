package com.example.myapplication

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale
import java.text.DecimalFormat


class TransactionDialogAdapter(
    private val items: List<Transaction>
) : RecyclerView.Adapter<TransactionDialogAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivIcon)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction_dialog, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        val ctx = holder.itemView.context

        // TÊN DANH MỤC luôn theo ngôn ngữ app (VN/EN)
        holder.tvCategory.text = CategoryUtils.getDisplayName(ctx, t.category)

        // Mô tả
        holder.tvDescription.text = t.description.ifBlank { "…" }

        // Ngày
        holder.tvDate.text = t.date

        // Format tiền
        holder.tvAmount.text = formatCurrencyShort(t.amount)

        // Màu thu / chi
        holder.tvAmount.setTextColor(
            if (t.type == "expense") Color.parseColor("#EF4444")
            else Color.parseColor("#10B981")
        )

        // ICON luôn thống nhất cho cùng 1 loại dù tiếng Anh hay Việt
        holder.ivIcon.setImageResource(CategoryUtils.getIconRes(ctx, t.category))
    }

    private fun formatCurrencyShort(amount: Double): String {
        val (value, unit) = when {
            amount >= 1_000_000 -> amount / 1_000_000 to "M"   // Triệu
            amount >= 1_000     -> amount / 1_000     to "K"   // Nghìn
            else                -> amount              to ""    // Không rút gọn
        }

        val formatted = if (value % 1 == 0.0)
            DecimalFormat("#,##0").format(value)
        else
            DecimalFormat("#,##0.0").format(value)

        return formatted.replace(",", ".") + unit
    }

    override fun getItemCount() = items.size

    /**
     * Chuẩn hóa tên danh mục (VI + EN) => trả về icon tương ứng
     */
    private fun iconForCategory(category: String): Int {
        val c = category.lowercase(Locale.getDefault())

        return when {
            // Thuê nhà / Rent
            c.contains("thuê") || c.contains("rent") || c.contains("house") ->
                R.drawable.ic_rent

            // Hóa đơn điện / Electricity bill
            c.contains("điện") ||
                    c.contains("electric") ||
                    c.contains("electricity") ||
                    c.contains("power") ->
                R.drawable.ic_electricity

            // Giải trí / Entertainment
            c.contains("giải trí") ||
                    c.contains("entertain") ||
                    c.contains("movie") ||
                    c.contains("game") ->
                R.drawable.ic_entertainment

            // Các loại khác dùng icon mặc định (ba chấm)
            else -> R.drawable.ic_other
        }
    }
}
