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
//class ExpenseAdapter(private var expenses: List<Expense>) :
//    RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {
//
//    private val expenseCategories = listOf(
//        CategoryItem("Thuê nhà", R.drawable.ic__home),
//        CategoryItem("Hóa đơn điện", R.drawable.ic__electric),
//        CategoryItem("Hóa đơn nước", R.drawable.ic_water),
//        CategoryItem("Hóa đơn internet", R.drawable.ic__wifi),
//        CategoryItem("Ăn uống", R.drawable.ic__food),
//        CategoryItem("Mua sắm", R.drawable.ic__shopping),
//        CategoryItem("Di chuyển", R.drawable.ic__transport),
//        CategoryItem("Giải trí", R.drawable.ic__entertain),
//        CategoryItem("Y tế", R.drawable.ic__health),
//        CategoryItem("Giáo dục", R.drawable.ic__education),
//        CategoryItem("Khác", R.drawable.ic__other)
//    )
//
//    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
//        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
//        val tvAmount: TextView = itemView.findViewById(R.id.tvAmount)
//        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
//        val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_expense, parent, false)
//        return ExpenseViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
//        val expense = expenses[position]
//        holder.tvDescription.text = expense.description
//        holder.tvCategory.text = expense.category
//        holder.tvAmount.text = "%,.0f".format(expense.amount).replace(",", ".")
//        holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.red_negative))
//        holder.tvDate.text = expense.date
//
//        // Tìm icon tương ứng
//        val categoryItem = expenseCategories.find { it.name == expense.category }
//        holder.ivIcon.setImageResource(categoryItem?.icon ?: R.drawable.ic_other)
//    }
//
//    override fun getItemCount(): Int = expenses.size
//
//    fun updateExpenses(newExpenses: List<Expense>) {
//        expenses = newExpenses
//        notifyDataSetChanged()
//    }
//}package com.example.myapplication
//
//import android.content.Context
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.ImageView
//import android.widget.TextView
//import androidx.core.content.ContextCompat
//import androidx.recyclerview.widget.RecyclerView
//import java.util.Locale
//
//class ExpenseAdapter(
//    private var expenses: MutableList<Expense>,
//    private val onEdit: (Expense) -> Unit,
//    private val onDelete: (Expense) -> Unit
//) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {
//
//    // ID chuẩn -> icon
//    private val categoryMap = mapOf(
//        "rent"      to R.drawable.ic__home,
//        "electric"  to R.drawable.ic__electric,
//        "water"     to R.drawable.ic_water,
//        "internet"  to R.drawable.ic__wifi,
//        "food"      to R.drawable.ic__food,
//        "shopping"  to R.drawable.ic__shopping,
//        "transport" to R.drawable.ic__transport,
//        "entertain" to R.drawable.ic__entertain,
//        "health"    to R.drawable.ic__health,
//        "education" to R.drawable.ic__education,
//        "other"     to R.drawable.ic__other
//    )
//
//    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
//        val tvCategory: TextView   = itemView.findViewById(R.id.tvCategory)
//        val tvAmount: TextView     = itemView.findViewById(R.id.tvAmount)
//        val tvDate: TextView       = itemView.findViewById(R.id.tvDate)
//        val ivIcon: ImageView      = itemView.findViewById(R.id.ivIcon)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_expense, parent, false)
//        return ExpenseViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
//        val ctx = holder.itemView.context
//        val expense = expenses[position]
//
//        holder.tvDescription.text = expense.description
//
//        // Chuẩn hóa category (VN hoặc id) -> key chuẩn
//        val catKey = normalizeCategoryKey(expense.category)
//
//        // Text danh mục theo ngôn ngữ
//        holder.tvCategory.text = getLocalizedCategory(ctx, catKey)
//
//        // Format số + đơn vị
//        val amountStr = "%,.0f".format(expense.amount).replace(",", ".")
//        holder.tvAmount.text = ctx.getString(
//            R.string.amount_with_unit,
//            amountStr,
//            ctx.getString(R.string.currency_vnd_short)
//        )
//        holder.tvAmount.setTextColor(ContextCompat.getColor(ctx, R.color.red_negative))
//
//        holder.tvDate.text = expense.date
//
//        // Icon theo key
//        val iconRes = categoryMap[catKey] ?: R.drawable.ic__other
//        holder.ivIcon.setImageResource(iconRes)
//
//        holder.itemView.setOnClickListener { onEdit(expense) }
//        holder.itemView.setOnLongClickListener { onEdit(expense); true }
//    }
//
//    override fun getItemCount(): Int = expenses.size
//
//    fun updateExpenses(newExpenses: List<Expense>) {
//        expenses.clear()
//        expenses.addAll(newExpenses)
//        notifyDataSetChanged()
//    }
//
//    // --- Chuẩn hóa category string thành key thống nhất ---
//    private fun normalizeCategoryKey(raw: String): String {
//        val s = raw.trim().lowercase(Locale.getDefault())
//        return when (s) {
//            // tiếng Việt -> key
//            "thuê nhà", "thue nha"                  -> "rent"
//            "hóa đơn điện", "hoa don dien", "điện" -> "electric"
//            "hóa đơn nước", "hoa don nuoc", "nước" -> "water"
//            "hóa đơn internet", "hoa don internet",
//            "tiền mạng", "tien mang", "tiền mạng internet",
//            "tien mang internet"                   -> "internet"
//            "ăn uống", "an uong"                   -> "food"
//            "mua sắm", "mua sam"                   -> "shopping"
//            "di chuyển", "di chuyen", "xăng xe",
//            "xang xe", "giao thông", "giao thong"  -> "transport"
//            "giải trí", "giai tri"                 -> "entertain"
//            "y tế", "y te", "sức khỏe", "suc khoe" -> "health"
//            "giáo dục", "giao duc", "học tập",
//            "hoc tap"                              -> "education"
//            "khác", "khac"                         -> "other"
//
//            // nếu đã là id chuẩn thì giữ nguyên
//            "rent", "electric", "water", "internet",
//            "food", "shopping", "transport",
//            "entertain", "health", "education",
//            "other"                                -> s
//
//            else                                   -> "other"
//        }
//    }
//
//    // Text hiển thị theo key
//    private fun getLocalizedCategory(ctx: Context, key: String): String =
//        when (key) {
//            "rent"      -> ctx.getString(R.string.cat_rent)
//            "electric"  -> ctx.getString(R.string.cat_electric)
//            "water"     -> ctx.getString(R.string.cat_water)
//            "internet"  -> ctx.getString(R.string.cat_internet)
//            "food"      -> ctx.getString(R.string.cat_food)
//            "shopping"  -> ctx.getString(R.string.cat_shopping)
//            "transport" -> ctx.getString(R.string.cat_transport)
//            "entertain" -> ctx.getString(R.string.cat_entertain)
//            "health"    -> ctx.getString(R.string.cat_health)
//            "education" -> ctx.getString(R.string.cat_education)
//            else        -> ctx.getString(R.string.cat_other)
//        }
//}


package com.example.myapplication

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ExpenseAdapter(
    private var expenses: MutableList<Expense>,
    private val onEdit: (Expense) -> Unit,
    private val onDelete: (Expense) -> Unit
) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    // ID chuẩn -> icon
    private val categoryMap = mapOf(
        "rent"      to R.drawable.ic__home,
        "electric"  to R.drawable.ic__electric,
        "water"     to R.drawable.ic_water,
        "internet"  to R.drawable.ic__wifi,
        "food"      to R.drawable.ic__food,
        "shopping"  to R.drawable.ic__shopping,
        "transport" to R.drawable.ic__transport,
        "entertain" to R.drawable.ic__entertain,
        "health"    to R.drawable.ic__health,
        "education" to R.drawable.ic__education,
        "other"     to R.drawable.ic__other
    )

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCategory: TextView   = itemView.findViewById(R.id.tvCategory)
        val tvAmount: TextView     = itemView.findViewById(R.id.tvAmount)
        val tvDate: TextView       = itemView.findViewById(R.id.tvDate)
        val ivIcon: ImageView      = itemView.findViewById(R.id.ivIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val ctx = holder.itemView.context
        val expense = expenses[position]

        holder.tvDescription.text = expense.description

        // Chuẩn hóa category (VN hoặc id) -> key chuẩn
        val catKey = normalizeCategoryKey(expense.category)

        // Text danh mục theo ngôn ngữ
        holder.tvCategory.text = getLocalizedCategory(ctx, catKey)

        // Format số + đơn vị
        val amountStr = String.format(Locale.US, "%,.0f", expense.amount)
            .replace(",", ".")  // đổi dấu phẩy thành dấu chấm

        holder.tvAmount.text = amountStr + " " + ctx.getString(R.string.currency_vnd_short_with_space)

        holder.tvAmount.setTextColor(ContextCompat.getColor(ctx, R.color.red_negative))

        holder.tvDate.text = expense.date

        // Icon theo key
        val iconRes = categoryMap[catKey] ?: R.drawable.ic__other
        holder.ivIcon.setImageResource(iconRes)

        holder.itemView.setOnClickListener { onEdit(expense) }
        holder.itemView.setOnLongClickListener { onEdit(expense); true }
    }

    override fun getItemCount(): Int = expenses.size

    fun updateExpenses(newExpenses: List<Expense>) {
        expenses.clear()
        expenses.addAll(newExpenses)
        notifyDataSetChanged()
    }

    // --- Chuẩn hóa category string thành key thống nhất ---
    private fun normalizeCategoryKey(raw: String): String {
        val s = raw.trim().lowercase(Locale.getDefault())
        return when (s) {
            // tiếng Việt -> key
            "thuê nhà", "thue nha"                  -> "rent"
            "hóa đơn điện", "hoa don dien", "điện" -> "electric"
            "hóa đơn nước", "hoa don nuoc", "nước" -> "water"
            "hóa đơn internet", "hoa don internet",
            "tiền mạng", "tien mang", "tiền mạng internet",
            "tien mang internet"                   -> "internet"
            "ăn uống", "an uong"                   -> "food"
            "mua sắm", "mua sam"                   -> "shopping"
            "di chuyển", "di chuyen", "xăng xe",
            "xang xe", "giao thông", "giao thong"  -> "transport"
            "giải trí", "giai tri"                 -> "entertain"
            "y tế", "y te", "sức khỏe", "suc khoe" -> "health"
            "giáo dục", "giao duc", "học tập",
            "hoc tap"                              -> "education"
            "khác", "khac"                         -> "other"

            // nếu đã là id chuẩn thì giữ nguyên
            "rent", "electric", "water", "internet",
            "food", "shopping", "transport",
            "entertain", "health", "education",
            "other"                                -> s

            else                                   -> "other"
        }
    }

    // Text hiển thị theo key
    private fun getLocalizedCategory(ctx: Context, key: String): String =
        when (key) {
            "rent"      -> ctx.getString(R.string.cat_rent)
            "electric"  -> ctx.getString(R.string.cat_electric)
            "water"     -> ctx.getString(R.string.cat_water)
            "internet"  -> ctx.getString(R.string.cat_internet)
            "food"      -> ctx.getString(R.string.cat_food)
            "shopping"  -> ctx.getString(R.string.cat_shopping)
            "transport" -> ctx.getString(R.string.cat_transport)
            "entertain" -> ctx.getString(R.string.cat_entertain)
            "health"    -> ctx.getString(R.string.cat_health)
            "education" -> ctx.getString(R.string.cat_education)
            else        -> ctx.getString(R.string.cat_other)
        }
}
