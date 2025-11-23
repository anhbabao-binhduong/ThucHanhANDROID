//package com.example.myapplication
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.core.content.ContextCompat
//import androidx.recyclerview.widget.RecyclerView
//
//data class Income(
//    val id: String = "",
//    val amount: Double = 0.0,
//    val description: String = "",
//    val category: String = "",
//    val date: String = "",
//    val monthYear: String = "",
//    val timestamp: Long = 0
//)
//
//class IncomeAdapter(private var incomes: List<Income>) :
//    RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder>() {
//
//    private val incomeCategories = listOf(
//        CategoryItem("Lương", R.drawable.ic_salary),
//        CategoryItem("Thưởng", R.drawable.ic_bonus),
//        CategoryItem("Đầu tư", R.drawable.ic_investment),
//        CategoryItem("Kinh doanh", R.drawable.ic_business),
//        CategoryItem("Thu nhập khác", R.drawable.ic_other)
//    )
//
//    class IncomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
//        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
//        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
//        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
//        val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_expense, parent, false)
//        return IncomeViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
//        val income = incomes[position]
//        holder.tvDescription.text = income.description
//        holder.tvCategory.text = income.category
//        holder.tvAmount.text = "%,.0f VNĐ".format(income.amount).replace(",", ".")
//        holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_positive))
//        holder.tvDate.text = income.date
//
//        // Tìm icon tương ứng
//        val categoryItem = incomeCategories.find { it.name == income.category }
//        holder.ivIcon.setImageResource(categoryItem?.icon ?: R.drawable.ic_other)
//    }
//
//    override fun getItemCount(): Int = incomes.size
//
//    fun updateIncomes(newIncomes: List<Income>) {
//        incomes = newIncomes
//        notifyDataSetChanged()
//    }
//}

//
//package com.example.myapplication
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.core.content.ContextCompat
//import androidx.recyclerview.widget.RecyclerView
//
//data class Income(
//    val id: String = "",
//    val amount: Double = 0.0,
//    val description: String = "",
//    val category: String = "",
//    val date: String = "",
//    val monthYear: String = "",
//    val timestamp: Long = 0
//)
//
//class IncomeAdapter(
//    private var incomes: MutableList<Income>,
//    private val onEdit: (Income) -> Unit,
//    private val onDelete: (Income) -> Unit
//) : RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder>() {
//
//    private val incomeCategories = listOf(
//        CategoryItem("Lương", R.drawable.ic_salary),
//        CategoryItem("Thưởng", R.drawable.ic_bonus),
//        CategoryItem("Đầu tư", R.drawable.ic_investment),
//        CategoryItem("Kinh doanh", R.drawable.ic_business),
//        CategoryItem("Thu nhập khác", R.drawable.ic_other)
//    )
//
//    class IncomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
//        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
//        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
//        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
//        val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_expense, parent, false)
//        return IncomeViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
//        val income = incomes[position]
//        holder.tvDescription.text = income.description
//        holder.tvCategory.text = income.category
//        holder.tvAmount.text = "%,.0f VNĐ".format(income.amount).replace(",", ".")
//        holder.tvAmount.setTextColor(
//            ContextCompat.getColor(holder.itemView.context, R.color.green_positive)
//        )
//        holder.tvDate.text = income.date
//
//        val categoryItem = incomeCategories.find { it.name == income.category }
//        holder.ivIcon.setImageResource(categoryItem?.icon ?: R.drawable.ic_other)
//
//        // Nhấn vào item -> gọi callback (Fragment sẽ hiển thị bottomsheet)
//        holder.itemView.setOnClickListener {
//            onEdit(income) // hoặc onDelete đều được, vì Fragment xử lý hiện menu chung
//        }
//
//        holder.itemView.setOnLongClickListener {
//            onEdit(income)
//            true
//        }
//    }
//
//    override fun getItemCount(): Int = incomes.size
//
//    fun updateIncomes(newIncomes: List<Income>) {
//        incomes.clear()
//        incomes.addAll(newIncomes)
//        notifyDataSetChanged()
//    }
//}
package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale
import android.util.Log

data class Income(
    val id: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val category: String = "",  // Đây là category từ database (có thể là tiếng Việt)
    val date: String = "",
    val monthYear: String = "",
    val timestamp: Long = 0
)

class IncomeAdapter(
    private var incomes: MutableList<Income>,
    private val onEdit: (Income) -> Unit,
    private val onDelete: (Income) -> Unit
) : RecyclerView.Adapter<IncomeAdapter.IncomeViewHolder>() {

    class IncomeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
    }
    private val vndFormatter = java.text.DecimalFormat("#,###").apply {
        decimalFormatSymbols = java.text.DecimalFormatSymbols(Locale("vi", "VN")).apply {
            groupingSeparator = '.'
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return IncomeViewHolder(view)
    }

    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
        val income = incomes[position]
        val ctx = holder.itemView.context

        // Debug log để kiểm tra
        Log.d("IncomeAdapter", "Category from DB: '${income.category}'")
        Log.d("IncomeAdapter", "Current language: ${ctx.resources.configuration.locales[0]}")

        holder.tvDescription.text = income.description.ifEmpty {
            ctx.getString(R.string.no_description)
        }

        holder.tvCategory.text = getCategoryDisplayName(income.category, ctx)

        // SỬA PHẦN NÀY - dùng vndFormatter thay vì format()
        val amountStr = try {
            vndFormatter.format(income.amount.toLong())
        } catch (e: Exception) {
            Log.e("IncomeAdapter", "Error formatting: ${income.amount}", e)
            "0"
        }

        holder.tvAmount.text = ctx.getString(
            R.string.amount_with_unit,
            amountStr,
            ctx.getString(R.string.currency_vnd_short)
        )

        holder.tvAmount.setTextColor(
            ContextCompat.getColor(ctx, R.color.green_positive)
        )
        holder.tvDate.text = income.date

        holder.ivIcon.setImageResource(getCategoryIcon(income.category, ctx))

        holder.itemView.setOnClickListener { onEdit(income) }
        holder.itemView.setOnLongClickListener { onEdit(income); true }
    }

    override fun getItemCount(): Int = incomes.size

    fun updateIncomes(newIncomes: List<Income>) {
        incomes.clear()
        incomes.addAll(newIncomes)
        notifyDataSetChanged()
    }

    private fun getCategoryIcon(category: String, ctx: android.content.Context): Int {
        val c = category.lowercase(Locale.getDefault())

        // Lấy string resources cho từng danh mục
        val salary = ctx.getString(R.string.cat_salary).lowercase(Locale.getDefault())
        val bonus = ctx.getString(R.string.cat_bonus).lowercase(Locale.getDefault())
        val investment = ctx.getString(R.string.cat_investment).lowercase(Locale.getDefault())
        val business = ctx.getString(R.string.cat_business).lowercase(Locale.getDefault())
        val freelance = ctx.getString(R.string.cat_freelance).lowercase(Locale.getDefault())
        val otherIncome = ctx.getString(R.string.cat_other_income).lowercase(Locale.getDefault())

        Log.d("CategoryIcon", "Input category: '$c'")
        Log.d("CategoryIcon", "Translated salary: '$salary'")

        return when {
            c.contains("lương") || c.contains("salary") || c == salary -> {
                Log.d("CategoryIcon", "Matched: Salary")
                R.drawable.ic_salary
            }
            c.contains("thưởng") || c.contains("bonus") || c == bonus -> {
                Log.d("CategoryIcon", "Matched: Bonus")
                R.drawable.ic_bonus
            }
            c.contains("đầu tư") || c.contains("investment") || c == investment -> {
                Log.d("CategoryIcon", "Matched: Investment")
                R.drawable.ic_investment
            }
            c.contains("kinh doanh") || c.contains("business") || c == business -> {
                Log.d("CategoryIcon", "Matched: Business")
                R.drawable.ic_business
            }
            c.contains("freelance") || c == freelance -> {
                Log.d("CategoryIcon", "Matched: Freelance")
                R.drawable.freelancer
            }
            c.contains("thu nhập khác") || c.contains("other income") || c == otherIncome -> {
                Log.d("CategoryIcon", "Matched: Other Income")
                R.drawable.ic_other
            }
            else -> {
                Log.d("CategoryIcon", "Matched: Default")
                R.drawable.ic_other
            }
        }
    }

    // Helper function để lấy category name từ resource - CẢI THIỆN LOGIC
    fun getCategoryDisplayName(category: String, ctx: android.content.Context): String {
        if (category.isEmpty()) {
            return ctx.getString(R.string.unknown_category)
        }

        val c = category.lowercase(Locale.getDefault())

        // Debug
        Log.d("CategoryDisplay", "Original category: '$category'")
        Log.d("CategoryDisplay", "Lowercase category: '$c'")

        // So sánh với cả tên tiếng Việt và tiếng Anh
        return when {
            c.contains("lương") || c.contains("salary") -> {
                Log.d("CategoryDisplay", "Translated to: Salary")
                ctx.getString(R.string.cat_salary)
            }
            c.contains("thưởng") || c.contains("bonus") -> {
                Log.d("CategoryDisplay", "Translated to: Bonus")
                ctx.getString(R.string.cat_bonus)
            }
            c.contains("đầu tư") || c.contains("investment") -> {
                Log.d("CategoryDisplay", "Translated to: Investment")
                ctx.getString(R.string.cat_investment)
            }
            c.contains("kinh doanh") || c.contains("business") -> {
                Log.d("CategoryDisplay", "Translated to: Business")
                ctx.getString(R.string.cat_business)
            }
            c.contains("freelance") -> {
                Log.d("CategoryDisplay", "Translated to: Freelance")
                ctx.getString(R.string.cat_freelance)
            }
            c.contains("thu nhập khác") || c.contains("other income") -> {
                Log.d("CategoryDisplay", "Translated to: Other Income")
                ctx.getString(R.string.cat_other_income)
            }
            else -> {
                Log.d("CategoryDisplay", "No translation found, using original: '$category'")
                category // Trả về nguyên bản nếu không tìm thấy
            }
        }
    }
}

