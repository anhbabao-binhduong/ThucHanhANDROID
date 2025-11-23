package com.example.myapplication

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.DecimalFormat

class TransactionAdapter(
    private val transactions: MutableList<Transaction>,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val iconContainer: FrameLayout = itemView.findViewById(R.id.iconContainer)
        val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvTypeBadge: TextView = itemView.findViewById(R.id.tvTypeBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction_dialog, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val tx = transactions[position]
        val ctx = holder.itemView.context

        // Category
        holder.tvCategory.text = tx.category

        // Description
        if (tx.description.isBlank()) {
            holder.tvDescription.visibility = View.GONE
        } else {
            holder.tvDescription.text = tx.description
            holder.tvDescription.visibility = View.VISIBLE
        }

        // Date
        holder.tvDate.text = tx.date

        // Amount với format K/M/B
        holder.tvAmount.text = formatCurrencyWithUnits(tx.amount)

        // Type badge và màu sắc
        val isExpense = tx.type == "expense"
        val color = if (isExpense) {
            holder.tvTypeBadge.text = ctx.getString(R.string.expense_label)
            holder.tvAmount.setTextColor(Color.parseColor("#EF4444"))
            holder.tvTypeBadge.setTextColor(Color.parseColor("#EF4444"))
            holder.tvTypeBadge.background = createBadgeBackground("#FEE2E2")
            Color.parseColor("#EF4444")
        } else {
            holder.tvTypeBadge.text = ctx.getString(R.string.income_label)
            holder.tvAmount.setTextColor(Color.parseColor("#10B981"))
            holder.tvTypeBadge.setTextColor(Color.parseColor("#10B981"))
            holder.tvTypeBadge.background = createBadgeBackground("#D1FAE5")
            Color.parseColor("#10B981")
        }

        // Icon theo danh mục
        val iconRes = CategoryUtils.getIconRes(ctx, tx.category)
        holder.ivIcon.setImageResource(iconRes)
        holder.ivIcon.setColorFilter(color)

        // Icon background với màu nhạt
        holder.iconContainer.background = createIconBackground(color)

        // Click listeners
        holder.itemView.setOnClickListener {
            // Hiệu ứng ripple đã có trong layout
            showActionMenu(holder.itemView, tx)
        }

        holder.itemView.setOnLongClickListener {
            showActionMenu(holder.itemView, tx)
            true
        }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateTransactions(newTransactions: List<Transaction>) {
        transactions.clear()
        transactions.addAll(newTransactions)
        notifyDataSetChanged()
    }

    private fun showActionMenu(anchorView: View, tx: Transaction) {
        val ctx = anchorView.context
        val labels = arrayOf(
            ctx.getString(R.string.action_edit),
            ctx.getString(R.string.action_delete)
        )
        AlertDialog.Builder(ctx)
            .setTitle(
                if (tx.description.isBlank()) tx.category
                else tx.description
            )
            .setItems(labels) { _, which ->
                when (which) {
                    0 -> onEdit(tx)
                    1 -> onDelete(tx)
                }
            }
            .show()
    }

    // Format tiền tệ với đơn vị K/M/B
    private fun formatCurrencyWithUnits(amount: Double): String {
        val (value, unit) = when {
            amount >= 1_000_000_000 -> amount / 1_000_000_000 to "B"
            amount >= 1_000_000 -> amount / 1_000_000 to "M"
            amount >= 1_000 -> amount / 1_000 to "K"
            else -> amount to ""
        }

        val formattedValue = if (value % 1 == 0.0) {
            DecimalFormat("#,##0").format(value)
        } else {
            DecimalFormat("#,##0.0").format(value)
        }.replace(",", ".")

        return if (unit.isNotEmpty()) "$formattedValue$unit" else formattedValue
    }

    // Tạo background cho icon (hình tròn với màu nhạt)
    private fun createIconBackground(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(20, Color.red(color), Color.green(color), Color.blue(color)))
        }
    }

    // Tạo background cho badge Chi/Thu
    private fun createBadgeBackground(colorHex: String): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(Color.parseColor(colorHex))
        }
    }

    // Map icon theo tên danh mục (hỗ trợ VI + EN)
    private fun iconForCategory(name: String?): Int {
        val key = (name ?: "").trim().lowercase()
        return when (key) {
            // --- Expense (VI + EN) ---
            "thuê nhà", "nhà", "nhà cửa", "rent", "house", "housing" ->
                R.drawable.ic_home

            "hóa đơn điện", "điện", "electricity", "power bill", "electric bill" ->
                R.drawable.ic_electric

            "hóa đơn nước", "nước", "water", "water bill" ->
                R.drawable.ic_water

            "hóa đơn internet", "internet", "điện thoại", "phone", "wifi", "mobile" ->
                R.drawable.ic_wifi

            "ăn uống", "đồ ăn", "thức ăn", "food", "dining", "eat out" ->
                R.drawable.ic_food

            "mua sắm", "shopping", "purchase" ->
                R.drawable.ic_shopping

            "di chuyển", "giao thông", "xăng xe", "transport", "transportation", "commute" ->
                R.drawable.ic_transport

            "giải trí", "vui chơi", "entertain", "entertainment", "movies" ->
                R.drawable.ic_entertain

            "y tế", "sức khỏe", "health", "medical" ->
                R.drawable.ic_health

            "giáo dục", "học tập", "education", "study" ->
                R.drawable.ic_education

            "khác", "other", "misc", "miscellaneous" ->
                R.drawable.more

            // --- Income (VI + EN) ---
            "lương", "salary", "wage", "payroll" ->
                R.drawable.ic_salary

            "thưởng", "bonus", "reward" ->
                R.drawable.ic_bonus

            "đầu tư", "investment", "invest" ->
                R.drawable.ic_investment

            "kinh doanh", "business" ->
                R.drawable.ic_business

            "thu nhập khác", "other income", "side income", "freelance" ->
                R.drawable.ic_other

            else -> R.drawable.ic_other
        }
    }
}