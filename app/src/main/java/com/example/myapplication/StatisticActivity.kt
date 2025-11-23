package com.example.myapplication

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

class StatisticActivity : AppCompatActivity() {

    // Views
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView
    private lateinit var tvBalance: TextView
    private lateinit var tvCategoryDetails: TextView
    private lateinit var btnSelectMonth: Button
    private lateinit var customBarChart: CustomBarChart
    private lateinit var pieChartView: PieChartView
    private lateinit var categoryDetailsContainer: LinearLayout
    private var toggleType: MaterialButtonToggleGroup? = null

    // Firebase
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val currentUser get() = auth.currentUser
    private val userId get() = currentUser?.uid

    // Listeners
    private var expenseListener: ListenerRegistration? = null
    private var incomeListener: ListenerRegistration? = null

    // Data
    private val expenses = mutableListOf<Expense>()
    private val incomes = mutableListOf<Income>()
    private var totalExpense = 0.0
    private var totalIncome = 0.0

    // State
    private var selectedMonthYear: String = getCurrentMonthYear()
    private enum class PieMode { EXPENSE, INCOME }
    private var currentPieMode: PieMode = PieMode.EXPENSE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistic)

        initViews()
        setupEventListeners()
        setupToggleIfAny()
        setupBottomNavigation()
        attachRealtime()
    }

    override fun onResume() {
        super.onResume()
        if (expenseListener == null || incomeListener == null) {
            attachRealtime()
        }
    }

    override fun onStop() {
        super.onStop()
        detachRealtime()
    }

    private fun initViews() {
        tvTotalIncome = findViewById(R.id.tvTotalIncome)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)
        tvBalance = findViewById(R.id.tvBalance)
        tvCategoryDetails = findViewById(R.id.tvCategoryDetails)
        btnSelectMonth = findViewById(R.id.btnSelectMonth)
        customBarChart = findViewById(R.id.customBarChart)
        pieChartView = findViewById(R.id.pieChartView)
        categoryDetailsContainer = findViewById(R.id.categoryDetailsContainer)
        toggleType = findViewById(R.id.toggleType)

        btnSelectMonth.text = getString(R.string.month_prefix, selectedMonthYear)
    }

    private fun setupEventListeners() {
        btnSelectMonth.setOnClickListener {
            AnimationHelper.pulseButton(it)
            showMonthYearDialog()
        }
    }

    private fun setupToggleIfAny() {
        toggleType?.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            currentPieMode = when (checkedId) {
                R.id.btnIncome -> PieMode.INCOME
                else -> PieMode.EXPENSE
            }
            updatePie()
        }
    }

    private fun showMonthYearDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvSelectedYear = dialogView.findViewById<TextView>(R.id.tvSelectedYear)
        val btnPrevYear = dialogView.findViewById<ImageView>(R.id.btnPrevYear)
        val btnNextYear = dialogView.findViewById<ImageView>(R.id.btnNextYear)
        val rvMonths = dialogView.findViewById<RecyclerView>(R.id.rvMonths)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirm)

        btnCancel.text = getString(R.string.dialog_cancel)
        btnConfirm.text = getString(R.string.dialog_confirm)

        var selectedYear = selectedMonthYear.substring(3).toIntOrNull()
            ?: Calendar.getInstance().get(Calendar.YEAR)
        var selectedMonth = selectedMonthYear.substring(0, 2).toIntOrNull()?.minus(1) ?: 0

        tvSelectedYear.text = selectedYear.toString()

        btnPrevYear.setOnClickListener {
            selectedYear--
            tvSelectedYear.text = selectedYear.toString()
        }
        btnNextYear.setOnClickListener {
            selectedYear++
            tvSelectedYear.text = selectedYear.toString()
        }

        val monthNames = resources.getStringArray(R.array.month_names).toList()
        rvMonths.layoutManager = GridLayoutManager(this, 3)
        rvMonths.adapter = MonthAdapter(monthNames, selectedMonth) { m -> selectedMonth = m }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            selectedMonthYear = String.format(Locale.getDefault(), "%02d/%d", selectedMonth + 1, selectedYear)
            btnSelectMonth.text = getString(R.string.month_prefix, selectedMonthYear)
            detachRealtime()
            attachRealtime()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun attachRealtime() {
        val uid = userId ?: run {
            showErrorMessage(getString(R.string.error_not_logged_in))
            return
        }

        detachRealtime()

        // Expense listener
        expenseListener = db.collection("expenses")
            .whereEqualTo("userId", uid)
            .whereEqualTo("monthYear", selectedMonthYear)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("StatisticRealtime", "Expense listen failed", e)
                    return@addSnapshotListener
                }

                val tmp = mutableListOf<Expense>()
                var sum = 0.0

                snapshot?.documents?.forEach { doc ->
                    try {
                        val expense = Expense(
                            id = doc.id,
                            amount = doc.getDouble("amount") ?: 0.0,
                            description = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: getString(R.string.cat_other_expense),
                            date = doc.getString("date") ?: "",
                            monthYear = doc.getString("monthYear") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                        tmp.add(expense)
                        sum += expense.amount
                    } catch (ex: Exception) {
                        Log.e("StatisticRealtime", "Error parsing expense", ex)
                    }
                }

                expenses.clear()
                expenses.addAll(tmp)
                totalExpense = sum
                updateUI()
            }

        // Income listener
        incomeListener = db.collection("incomes")
            .whereEqualTo("userId", uid)
            .whereEqualTo("monthYear", selectedMonthYear)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("StatisticRealtime", "Income listen failed", e)
                    return@addSnapshotListener
                }

                val tmp = mutableListOf<Income>()
                var sum = 0.0

                snapshot?.documents?.forEach { doc ->
                    try {
                        val income = Income(
                            id = doc.id,
                            amount = doc.getDouble("amount") ?: 0.0,
                            description = doc.getString("description") ?: "",
                            category = doc.getString("category") ?: getString(R.string.cat_other_income),
                            date = doc.getString("date") ?: "",
                            monthYear = doc.getString("monthYear") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                        tmp.add(income)
                        sum += income.amount
                    } catch (ex: Exception) {
                        Log.e("StatisticRealtime", "Error parsing income", ex)
                    }
                }

                incomes.clear()
                incomes.addAll(tmp)
                totalIncome = sum
                updateUI()
            }
    }

    private fun detachRealtime() {
        expenseListener?.remove()
        expenseListener = null
        incomeListener?.remove()
        incomeListener = null
    }

    private fun updateUI() {
        val balance = totalIncome - totalExpense

        tvTotalIncome.text = formatCurrencyWithUnits(totalIncome)
        tvTotalExpense.text = formatCurrencyWithUnits(totalExpense)
        tvBalance.text = formatCurrencyWithUnits(balance)

        tvBalance.setTextColor(
            if (balance >= 0) getColor(R.color.income_color)
            else getColor(R.color.expense_color)
        )

        customBarChart.setData(totalIncome, totalExpense)
        AnimationHelper.fadeIn(customBarChart, 800)

        updatePie()
    }

    private fun updatePie() {
        val (dataMap, total, emptyMessage, pieTitle) =
            if (currentPieMode == PieMode.EXPENSE) {
                val map = expenses.groupBy { normalizeCategoryKey(it.category) }
                    .mapValues { (_, list) -> list.sumOf { it.amount } }
                Quadruple(map, totalExpense, getString(R.string.empty_expense), getString(R.string.pie_expense))
            } else {
                val map = incomes.groupBy { normalizeCategoryKey(it.category) }
                    .mapValues { (_, list) -> list.sumOf { it.amount } }
                Quadruple(map, totalIncome, getString(R.string.empty_income), getString(R.string.pie_income))
            }

        if (dataMap.isNotEmpty()) {
            val pieData = dataMap.mapValues { (category, amount) ->
                amount to getCategoryEmoji(category)
            }
            pieChartView.setData(pieData)
            val colorMap = pieChartView.getColorMap()
            renderModernCategoryDetails(dataMap, total, colorMap)
            pieChartView.setCenterText(pieTitle, formatCurrencyWithUnits(total))
            tvCategoryDetails.visibility = View.GONE
        } else {
            pieChartView.setData(emptyMap())
            categoryDetailsContainer.removeAllViews()
            tvCategoryDetails.text = emptyMessage
            tvCategoryDetails.visibility = View.VISIBLE
        }

        AnimationHelper.slideUp(categoryDetailsContainer, 600)
    }

    private fun renderModernCategoryDetails(
        dataMap: Map<String, Double>,
        total: Double,
        colorMap: Map<String, Int>
    ) {
        categoryDetailsContainer.removeAllViews()

        val sorted = dataMap.toList().sortedByDescending { it.second }

        sorted.forEachIndexed { index, (key, amount) ->
            val pct = if (total > 0) (amount / total * 100.0) else 0.0
            val isLastItem = index == sorted.size - 1

            val row = buildModernCategoryRow(
                color = colorMap[key] ?: getDefaultColor(index),
                icon = getCategoryEmoji(key),
                title = CategoryUtils.getDisplayName(this, key),
                amount = amount,
                percentage = pct,
                position = index + 1,
                isLast = isLastItem,
                categoryKey = key
            )

            categoryDetailsContainer.addView(row)

            if (!isLastItem) {
                categoryDetailsContainer.addView(createDivider())
            }
        }
    }

    private fun createDivider(): View =
        View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply {
                setMargins(dp(16), dp(4), dp(16), dp(4))
            }
            setBackgroundColor(Color.parseColor("#F1F5F9"))
        }

    private fun buildModernCategoryRow(
        color: Int,
        icon: String,
        title: String,
        amount: Double,
        percentage: Double,
        position: Int,
        isLast: Boolean,
        categoryKey: String
    ): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            background = createRoundedBackground()

            setOnClickListener { view ->
                view.animate().scaleX(0.95f).scaleY(0.95f)
                    .setDuration(100)
                    .withEndAction {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                    }
                    .start()

                showTransactionsForCategory(categoryKey, title)
            }
        }

        row.addView(createPositionBadge(position))
        row.addView(createIconContainer(color, icon))
        row.addView(createTextColumn(title, amount))
        row.addView(createProgressColumn(percentage, color))

        return row
    }

    private fun createPositionBadge(position: Int): TextView =
        TextView(this).apply {
            text = position.toString()
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(4), dp(8), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                rightMargin = dp(12)
            }
            background = createPositionBadgeBackground(position)
        }

    private fun createIconContainer(color: Int, icon: String): FrameLayout =
        FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                rightMargin = dp(12)
            }
            background = createIconBackground(color)

            addView(TextView(this@StatisticActivity).apply {
                text = icon
                textSize = 20f
                gravity = android.view.Gravity.CENTER
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            })
        }

    private fun createTextColumn(title: String, amount: Double): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                weight = 1f
            }

            addView(TextView(this@StatisticActivity).apply {
                text = title
                setTextColor(Color.parseColor("#1E293B"))
                textSize = 16f
                typeface = Typeface.SANS_SERIF
            })

            addView(TextView(this@StatisticActivity).apply {
                text = formatCurrencyWithUnits(amount)
                setTextColor(Color.parseColor("#64748B"))
                textSize = 14f
            })
        }

    private fun createProgressColumn(percentage: Double, color: Int): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                dp(80),
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = dp(8)
            }
            gravity = android.view.Gravity.END

            val progressContainer = FrameLayout(this@StatisticActivity).apply {
                addView(View(this@StatisticActivity).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        dp(6)
                    )
                    background = createProgressBackground()
                })

                addView(View(this@StatisticActivity).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        dp((percentage * 0.8).coerceAtLeast(10.0).toInt()),
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    background = createProgressFillBackground(color)
                })
            }

            addView(progressContainer)

            addView(TextView(this@StatisticActivity).apply {
                text = "${DecimalFormat("#.#").format(percentage)}%"
                setTextColor(Color.parseColor("#475569"))
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gravity = android.view.Gravity.CENTER
            })
        }

    private fun showTransactionsForCategory(categoryKey: String, title: String) {
        val normalized = normalizeCategoryKey(categoryKey)

        val filtered = if (currentPieMode == PieMode.EXPENSE) {
            expenses.filter { normalizeCategoryKey(it.category) == normalized }
                .map { it.toTransaction("expense") }
        } else {
            incomes.filter { normalizeCategoryKey(it.category) == normalized }
                .map { it.toTransaction("income") }
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_transactions_by_category, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val rv = dialogView.findViewById<RecyclerView>(R.id.rvTransactionsByCategory)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val emptyState = dialogView.findViewById<LinearLayout>(R.id.emptyState)
        val tvTransactionCount = dialogView.findViewById<TextView>(R.id.tvTransactionCount)
        val tvTotalAmount = dialogView.findViewById<TextView>(R.id.tvTotalAmount)
        val btnClose =
            dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnClose)

        tvTitle.text = title
        tvTransactionCount.text = filtered.size.toString()

        val totalAmount = filtered.sumOf { it.amount }
        tvTotalAmount.text = formatCurrencyWithUnits(totalAmount)
        tvTotalAmount.setTextColor(
            if (currentPieMode == PieMode.EXPENSE) Color.parseColor("#EF4444")
            else Color.parseColor("#10B981")
        )

        if (filtered.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rv.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rv.visibility = View.VISIBLE
            rv.layoutManager = LinearLayoutManager(this)
            // dùng adapter dialog (item_transaction_dialog)
            rv.adapter = TransactionDialogAdapter(filtered)
        }

        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    // --- Category helpers (dùng CategoryUtils để thống nhất ngôn ngữ) ---

    private fun normalizeCategoryKey(raw: String): String =
        CategoryUtils.getDisplayName(this, raw).trim()

    private fun getCategoryEmoji(category: String): String {
        // dùng display name (VN/EN) nhưng chỉ để chọn emoji, icon không bị lệch
        val name = CategoryUtils.getDisplayName(this, category).lowercase(Locale.getDefault())
        return when {
            name.contains(getString(R.string.cat_rent).lowercase(Locale.getDefault())) -> "🏠"
            name.contains(getString(R.string.cat_electricity).lowercase(Locale.getDefault())) -> "⚡"
            name.contains(getString(R.string.cat_water).lowercase(Locale.getDefault())) -> "💧"
            name.contains(getString(R.string.cat_internet).lowercase(Locale.getDefault())) -> "📱"
            name.contains(getString(R.string.cat_food).lowercase(Locale.getDefault())) -> "🍽️"
            name.contains(getString(R.string.cat_shopping).lowercase(Locale.getDefault())) -> "🛒"
            name.contains(getString(R.string.cat_transport).lowercase(Locale.getDefault())) -> "🚗"
            name.contains(getString(R.string.cat_entertainment).lowercase(Locale.getDefault())) -> "🎬"
            name.contains(getString(R.string.cat_health).lowercase(Locale.getDefault())) -> "🏥"
            name.contains(getString(R.string.cat_education).lowercase(Locale.getDefault())) -> "📚"
            name.contains(getString(R.string.cat_salary).lowercase(Locale.getDefault())) -> "💼"
            name.contains(getString(R.string.cat_bonus).lowercase(Locale.getDefault())) -> "🎉"
            name.contains(getString(R.string.cat_investment).lowercase(Locale.getDefault())) -> "📈"
            name.contains(getString(R.string.cat_business).lowercase(Locale.getDefault())) -> "💼"
            else -> "💸"
        }
    }

    // --- Background creators ---

    private fun createRoundedBackground(): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(16).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(1), Color.parseColor("#F1F5F9"))
        }

    private fun createPositionBadgeBackground(position: Int): GradientDrawable {
        val color = when (position) {
            1 -> Color.parseColor("#F59E0B")
            2 -> Color.parseColor("#6B7280")
            3 -> Color.parseColor("#92400E")
            else -> Color.parseColor("#9CA3AF")
        }

        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(color)
        }
    }

    private fun createIconBackground(color: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(20, Color.red(color), Color.green(color), Color.blue(color)))
            setStroke(dp(1), Color.argb(100, Color.red(color), Color.green(color), Color.blue(color)))
        }

    private fun createProgressBackground(): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(3).toFloat()
            setColor(Color.parseColor("#E2E8F0"))
        }

    private fun createProgressFillBackground(color: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(3).toFloat()
            setColor(color)
        }

    // --- Utils ---

    private fun getDefaultColor(index: Int): Int {
        val colors = listOf(
            Color.parseColor("#EF4444"),
            Color.parseColor("#3B82F6"),
            Color.parseColor("#10B981"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#8B5CF6"),
            Color.parseColor("#06B6D4"),
            Color.parseColor("#F97316"),
            Color.parseColor("#EC4899")
        )
        return colors[index % colors.size]
    }

    private fun formatCurrencyWithUnits(amount: Double): String {
        val (value, unit) = when {
            amount >= 1_000_000_000 -> amount / 1_000_000_000 to "B"
            amount >= 1_000_000     -> amount / 1_000_000     to "M"
            amount >= 1_000         -> amount / 1_000         to "K"
            else                    -> amount                  to ""
        }

        val formattedValue = if (value % 1 == 0.0) {
            DecimalFormat("#,##0").format(value)
        } else {
            DecimalFormat("#,##0.0").format(value)
        }.replace(",", ".")

        return if (unit.isNotEmpty()) "$formattedValue$unit" else formattedValue
    }

    private fun getCurrentMonthYear(): String =
        SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().time)

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun showErrorMessage(message: String) {
        tvTotalIncome.text = "0"
        tvTotalExpense.text = "0"
        tvBalance.text = "0"
        tvCategoryDetails.text = message
        tvCategoryDetails.visibility = View.VISIBLE
        categoryDetailsContainer.removeAllViews()
        customBarChart.setData(0.0, 0.0)
        pieChartView.setData(emptyMap())
    }

    private fun setupBottomNavigation() {
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_statistics
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    )
                    true
                }
                R.id.nav_tips -> {
                    startActivity(Intent(this, TipsActivity::class.java))
                    true
                }
                R.id.nav_statistics -> true
                R.id.nav_account -> {
                    val intent = if (currentUser == null) {
                        Intent(this, LoginActivity::class.java)
                    } else {
                        Intent(this, ProfileActivity::class.java)
                    }
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    // Extension functions
    private fun Expense.toTransaction(type: String) = Transaction(
        id = id,
        amount = amount,
        description = description,
        category = category,
        date = date,
        type = type,
        monthYear = monthYear,
        timestamp = timestamp
    )

    private fun Income.toTransaction(type: String) = Transaction(
        id = id,
        amount = amount,
        description = description,
        category = category,
        date = date,
        type = type,
        monthYear = monthYear,
        timestamp = timestamp
    )

    // Data class for quadruple
    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}
