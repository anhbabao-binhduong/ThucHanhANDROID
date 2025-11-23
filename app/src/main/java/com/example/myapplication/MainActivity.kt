package com.example.myapplication

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import kotlin.math.abs
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.text.SimpleDateFormat
import java.util.*
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.cardview.widget.CardView
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import com.example.myapplication.util.BudgetWarning

class MainActivity : BaseActivity() {

    private val vndFormatter = DecimalFormat("#,###").apply {
        decimalFormatSymbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
            groupingSeparator = '.'
        }
    }

    // Form UI elements
    private lateinit var formCard: CardView
    private lateinit var formLayout: View
    private lateinit var dimOverlay: View
    private lateinit var rgTransactionType: RadioGroup
    private lateinit var rbExpense: RadioButton
    private lateinit var rbIncome: RadioButton
    private lateinit var etAmount: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnDate: Button
    private lateinit var btnCancel: Button
    private lateinit var btnSave: Button
    private lateinit var btnCloseForm: ImageView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var bannerViewPager: ViewPager2
    private lateinit var bannerIndicator: LinearLayout
    private lateinit var bannerAdapter: BannerAdapter
    private val bannerHandler = Handler(Looper.getMainLooper())
    private var currentBannerPosition = 0
    // Đánh dấu dữ liệu tháng hiện tại đã load xong chưa
    private var expenseLoadedForCurrentMonth = false
    private var incomeLoadedForCurrentMonth = false
    // Header UI elements
    private lateinit var tvCurrentBalance: TextView
    private lateinit var tvTotalExpense: TextView
    private lateinit var tvTotalIncome: TextView

    // Navigation UI elements
    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var tvSeeAll: TextView
    private lateinit var tvCurrentMonth: TextView
    private lateinit var tvCurrentYear: TextView
    private lateinit var btnPrevMonth: ImageView
    private lateinit var btnNextMonth: ImageView
    private lateinit var monthSelectorLayout: LinearLayout

    private val db = FirebaseFirestore.getInstance()
    private val expensesCollection = db.collection("expenses")
    private val incomesCollection = db.collection("incomes")

    // Auth
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val currentUser get() = auth.currentUser
    private val userId get() = currentUser?.uid
    private val userEmail get() = currentUser?.email ?: "unknown"

    // Categories - sẽ khởi tạo sau
    private lateinit var expenseCategories: List<CategoryItem>
    private lateinit var incomeCategories: List<CategoryItem>

    // Data
    private val expenses = mutableListOf<Expense>()
    private val incomes = mutableListOf<Income>()
    private var totalExpense = 0.0
    private var totalIncome = 0.0

    // ViewPager adapter
    private lateinit var pagerAdapter: ViewPagerAdapter

    // Realtime listeners
    private var expenseListener: ListenerRegistration? = null
    private var incomeListener: ListenerRegistration? = null

    // Current viewing month
    private val currentViewingCalendar = Calendar.getInstance()
    private var currentViewingMonthYear: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize categories after setContentView
        initializeCategories()

        initializeViews()
        attachThousandSeparator(etAmount)
        setupViewPager()
        setupCategorySpinner()
        setupDatePicker()
        setupFabButton()
        setupButtons()
        setupSeeAll()
        setupMonthNavigation()
        setupFormCloseHandlers()
        setupBanner()

        // Initialize current month
        updateCurrentMonthYear()
        btnDate.text = getString(R.string.pick_date_placeholder)

        // Attach realtime listeners
        attachRealtime()
        setupBottomNavigation()
    }
    private fun formatAmountShort(amount: Double): String {
        val absValue = abs(amount)

        val (value, unit) = when {
            absValue >= 1_000_000_000 -> absValue / 1_000_000_000 to "B"  // Tỷ
            absValue >= 1_000_000     -> absValue / 1_000_000     to "M"  // Triệu
            absValue >= 1_000         -> absValue / 1_000         to "K"  // Nghìn
            else                      -> absValue                 to ""   // Dưới 1K
        }

        val formattedValue = if (value % 1 == 0.0) {
            DecimalFormat("#,##0").format(value)
        } else {
            DecimalFormat("#,##0.0").format(value)
        }.replace(",", ".") // dùng . cho đẹp

        // Giữ dấu âm nếu số < 0
        val sign = if (amount < 0) "-" else ""

        return if (unit.isNotEmpty()) {
            "$sign$formattedValue $unit"
        } else {
            "$sign$formattedValue"
        }
    }
    private fun initializeCategories() {
        // ID phải trùng với logic hiển thị trong ExpenseAdapter
        expenseCategories = listOf(
            CategoryItem("rent",      getString(R.string.cat_rent),      R.drawable.ic__home),
            CategoryItem("electric",  getString(R.string.cat_electric),  R.drawable.ic__electric),
            CategoryItem("water",     getString(R.string.cat_water),     R.drawable.ic_water),
            CategoryItem("internet",  getString(R.string.cat_internet),  R.drawable.ic__wifi),
            CategoryItem("food",      getString(R.string.cat_food),      R.drawable.ic__food),
            CategoryItem("shopping",  getString(R.string.cat_shopping),  R.drawable.ic__shopping),
            CategoryItem("transport", getString(R.string.cat_transport), R.drawable.ic__transport),
            CategoryItem("entertain", getString(R.string.cat_entertain), R.drawable.ic__entertain),
            CategoryItem("health",    getString(R.string.cat_health),    R.drawable.ic__health),
            CategoryItem("education", getString(R.string.cat_education), R.drawable.ic__education),
            CategoryItem("other",     getString(R.string.cat_other_expense), R.drawable.ic__other)
        )

        incomeCategories = listOf(
            CategoryItem("salary",       getString(R.string.cat_salary),       R.drawable.ic_salary),
            CategoryItem("bonus",        getString(R.string.cat_bonus),        R.drawable.ic_bonus),
            CategoryItem("investment",   getString(R.string.cat_investment),   R.drawable.ic_investment),
            CategoryItem("business",     getString(R.string.cat_business),     R.drawable.ic_business),
            CategoryItem("other_income", getString(R.string.cat_other_income), R.drawable.ic_other)
        )
    }



    override fun onResume() {
        super.onResume()
        hideForm()
        // Reattach if needed
        if (expenseListener == null || incomeListener == null) attachRealtime()
    }

    override fun onStop() {
        super.onStop()
        detachRealtime()
    }

    private fun initializeViews() {
        // Form elements
        formCard = findViewById(R.id.formCard)
        formLayout = findViewById(R.id.formLayout)
        dimOverlay = findViewById(R.id.dimOverlay)
        rgTransactionType = findViewById(R.id.rgTransactionType)
        rbExpense = findViewById(R.id.rbExpense)
        rbIncome = findViewById(R.id.rbIncome)
        etAmount = findViewById(R.id.etAmount)
        etDescription = findViewById(R.id.etDescription)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnDate = findViewById(R.id.btnDate)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
        btnCloseForm = findViewById(R.id.btnCloseForm)
        fabAdd = findViewById(R.id.fabAdd)

        // Header elements
        tvCurrentBalance = findViewById(R.id.tvCurrentBalance)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)
        tvTotalIncome = findViewById(R.id.tvTotalIncome)

        // Navigation elements
        tabLayout = findViewById(R.id.tabLayout)
        viewPager = findViewById(R.id.viewPager)
        tvSeeAll = findViewById(R.id.tvSeeAll)
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth)
        tvCurrentYear = findViewById(R.id.tvCurrentYear)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        monthSelectorLayout = findViewById(R.id.monthSelectorLayout)
    }

    private fun setupBanner() {
        bannerViewPager = findViewById(R.id.bannerViewPager)
        bannerIndicator = findViewById(R.id.bannerIndicator)

        // Create banner list with string resources
        val bannerList = listOf(
            BannerItem(
                R.drawable.banner_1,
                getString(R.string.banner1_title),
                getString(R.string.banner1_subtitle)
            ),
            BannerItem(
                R.drawable.banner_2,
                getString(R.string.banner2_title),
                getString(R.string.banner2_subtitle)
            ),
            BannerItem(
                R.drawable.banner_3,
                getString(R.string.banner3_title),
                getString(R.string.banner3_subtitle)
            )
        )

        // Setup adapter
        bannerAdapter = BannerAdapter(bannerList)
        bannerViewPager.adapter = bannerAdapter

        // Setup indicator dots
        setupBannerIndicators(bannerList.size)
        setCurrentBannerIndicator(0)

        // Auto scroll banner
        bannerViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentBannerPosition = position
                setCurrentBannerIndicator(position)
            }
        })

        // Auto scroll every 3 seconds
        startBannerAutoScroll()
    }

    private fun setupBannerIndicators(count: Int) {
        bannerIndicator.removeAllViews()
        val indicators = arrayOfNulls<ImageView>(count)

        val layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(8, 0, 8, 0)

        for (i in indicators.indices) {
            indicators[i] = ImageView(this)
            indicators[i]?.setImageDrawable(
                ContextCompat.getDrawable(this, R.drawable.indicator_inactive)
            )
            indicators[i]?.layoutParams = layoutParams
            bannerIndicator.addView(indicators[i])
        }
    }

    private fun setCurrentBannerIndicator(position: Int) {
        val childCount = bannerIndicator.childCount
        for (i in 0 until childCount) {
            val imageView = bannerIndicator.getChildAt(i) as ImageView
            if (i == position) {
                imageView.setImageDrawable(
                    ContextCompat.getDrawable(this, R.drawable.indicator_active)
                )
            } else {
                imageView.setImageDrawable(
                    ContextCompat.getDrawable(this, R.drawable.indicator_inactive)
                )
            }
        }
    }

    private fun startBannerAutoScroll() {
        val runnable = object : Runnable {
            override fun run() {
                if (currentBannerPosition == bannerAdapter.itemCount - 1) {
                    currentBannerPosition = 0
                } else {
                    currentBannerPosition++
                }
                bannerViewPager.setCurrentItem(currentBannerPosition, true)
                bannerHandler.postDelayed(this, 3000)
            }
        }
        bannerHandler.postDelayed(runnable, 3000)
    }

    override fun onDestroy() {
        super.onDestroy()
        bannerHandler.removeCallbacksAndMessages(null)
    }

    // Banner inner classes
    data class BannerItem(
        val imageResId: Int,
        val title: String = "",
        val description: String = ""
    )

    inner class BannerAdapter(private val bannerList: List<BannerItem>) :
        RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

        inner class BannerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val ivBanner: ImageView = itemView.findViewById(R.id.ivBanner)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_banner, parent, false)
            return BannerViewHolder(view)
        }

        override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
            val banner = bannerList[position]

            try {
                holder.ivBanner.setImageDrawable(null)
                val bitmap = decodeSampledBitmapFromResource(
                    resources,
                    banner.imageResId,
                    holder.ivBanner.width.takeIf { it > 0 } ?: 1080,
                    160.dpToPx()
                )
                holder.ivBanner.setImageBitmap(bitmap)
            } catch (e: Exception) {
                Log.e("BannerAdapter", "Error loading banner image: ${e.message}")
                holder.ivBanner.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.primary))
            }
        }

        private fun decodeSampledBitmapFromResource(
            res: android.content.res.Resources,
            resId: Int,
            reqWidth: Int,
            reqHeight: Int
        ): android.graphics.Bitmap {
            val options = android.graphics.BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            android.graphics.BitmapFactory.decodeResource(res, resId, options)

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
            options.inJustDecodeBounds = false
            return android.graphics.BitmapFactory.decodeResource(res, resId, options)
        }

        private fun calculateInSampleSize(
            options: android.graphics.BitmapFactory.Options,
            reqWidth: Int,
            reqHeight: Int
        ): Int {
            val height = options.outHeight
            val width = options.outWidth
            var inSampleSize = 1

            if (height > reqHeight || width > reqWidth) {
                val halfHeight = height / 2
                val halfWidth = width / 2

                while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            return inSampleSize
        }

        private fun Int.dpToPx(): Int {
            return (this * resources.displayMetrics.density).toInt()
        }

        override fun getItemCount(): Int = bannerList.size
    }

    private fun setupFormCloseHandlers() {
        btnCloseForm.setOnClickListener {
            hideForm()
            clearForm()
        }

        dimOverlay.setOnClickListener {
            hideForm()
            clearForm()
        }
    }

    private fun setupMonthNavigation() {
        btnPrevMonth.setOnClickListener {
            currentViewingCalendar.add(Calendar.MONTH, -1)
            updateCurrentMonthYear()
            attachRealtime()
        }

        btnNextMonth.setOnClickListener {
            currentViewingCalendar.add(Calendar.MONTH, 1)
            updateCurrentMonthYear()
            attachRealtime()
        }

        monthSelectorLayout.setOnClickListener {
            showCustomMonthYearPicker()
        }
    }

    private fun updateCurrentMonthYear() {
        val m = currentViewingCalendar.get(Calendar.MONTH)
        val y = currentViewingCalendar.get(Calendar.YEAR)

        val monthNames = resources.getStringArray(R.array.month_names)
        tvCurrentMonth.text = monthNames[m]
        tvCurrentYear.text = y.toString()

        currentViewingMonthYear = SimpleDateFormat("MM/yyyy", Locale.getDefault())
            .format(currentViewingCalendar.time)
    }

    private fun showCustomMonthYearPicker() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_month_year, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val tvSelectedYear = dialogView.findViewById<TextView>(R.id.tvSelectedYear)
        val btnPrevYear = dialogView.findViewById<ImageView>(R.id.btnPrevYear)
        val btnNextYear = dialogView.findViewById<ImageView>(R.id.btnNextYear)
        val rvMonths = dialogView.findViewById<RecyclerView>(R.id.rvMonths)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirm)

        // Set button texts from string resources
        btnCancel.text = getString(R.string.dialog_cancel)
        btnConfirm.text = getString(R.string.dialog_confirm)

        var selectedYear = currentViewingCalendar.get(Calendar.YEAR)
        var selectedMonth = currentViewingCalendar.get(Calendar.MONTH)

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
        rvMonths.setHasFixedSize(true)
        rvMonths.isNestedScrollingEnabled = false

        rvMonths.adapter = MonthAdapter(monthNames, selectedMonth) { m ->
            selectedMonth = m
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            currentViewingCalendar.set(Calendar.YEAR, selectedYear)
            currentViewingCalendar.set(Calendar.MONTH, selectedMonth)
            updateCurrentMonthYear()
            attachRealtime()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun setupViewPager() {
        pagerAdapter = ViewPagerAdapter(this)
        viewPager.adapter = pagerAdapter
        viewPager.offscreenPageLimit = 2

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = if (position == 0)
                getString(R.string.tab_expense)
            else
                getString(R.string.tab_income)
        }.attach()
    }

    private fun setupCategorySpinner() {
        val adapter = CategoryAdapter(this, expenseCategories)
        spinnerCategory.adapter = adapter
        rgTransactionType.setOnCheckedChangeListener { _, checkedId ->
            val categories = if (checkedId == R.id.rbExpense) expenseCategories else incomeCategories
            spinnerCategory.adapter = CategoryAdapter(this, categories)
            spinnerCategory.setSelection(0)
        }
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        btnDate.setOnClickListener {
            val dialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    btnDate.text = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dialog.show()
        }
    }

    private fun requireLoginThen(action: () -> Unit) {
        if (currentUser == null) {
            Toast.makeText(this, getString(R.string.need_login), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
        } else action()
    }

    private fun setupFabButton() {
        fabAdd.setOnClickListener {
            requireLoginThen {
                if (isFormVisible()) {
                    hideForm()
                } else {
                    showForm()
                }
            }
        }
    }

    private fun isFormVisible(): Boolean = formCard.visibility == View.VISIBLE

    private fun setupButtons() {
        btnCancel.setOnClickListener { hideForm(); clearForm() }
        btnSave.setOnClickListener { requireLoginThen { saveTransaction() } }
    }

    private fun setupSeeAll() {
        tvSeeAll.setOnClickListener {
            requireLoginThen { startActivity(Intent(this, StatisticActivity::class.java)) }
        }
    }

    private fun showForm() {
        formCard.visibility = View.VISIBLE
        dimOverlay.visibility = View.VISIBLE
        fabAdd.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_close))

        formCard.alpha = 0f
        formCard.scaleX = 0.7f
        formCard.scaleY = 0.7f
        formCard.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(300)
            .start()
    }

    private fun hideForm() {
        formCard.visibility = View.GONE
        dimOverlay.visibility = View.GONE
        fabAdd.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_add))
    }

    private fun clearForm() {
        etAmount.text?.clear()
        etDescription.text?.clear()
        spinnerCategory.setSelection(0)
        btnDate.text = getString(R.string.pick_date_placeholder)
        rbExpense.isChecked = true
    }

    private fun safeParseDateOrNull(dateStr: String): Date? {
        val patterns = listOf("dd/MM/yyyy", "d/M/yyyy", "dd-M-yyyy", "yyyy-MM-dd")
        for (p in patterns) {
            try {
                val fmt = SimpleDateFormat(p, Locale.getDefault()).apply { isLenient = false }
                return fmt.parse(dateStr)
            } catch (_: Exception) { }
        }
        Log.w("TransactionDate", "Cannot parse date: $dateStr")
        return null
    }

    private fun monthYearFrom(date: Date): String =
        SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(date)

    private fun saveTransaction() {
        // 1. Lấy dữ liệu từ giao diện
        val amountText = etAmount.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val selectedCategory = spinnerCategory.selectedItem as CategoryItem
        val categoryId = selectedCategory.id
        val dateText = btnDate.text.toString().trim()
        val isIncome = rbIncome.isChecked
        val type = if (isIncome) "income" else "expense"

        // 2. Kiểm tra hợp lệ
        if (amountText.isEmpty()) {
            etAmount.error = getString(R.string.err_amount_invalid)
            etAmount.requestFocus()
            return
        }

        val amount = try {
            amountText.replace(".", "").toDouble()
        } catch (_: NumberFormatException) {
            etAmount.error = getString(R.string.err_amount_invalid)
            etAmount.requestFocus()
            return
        }

        if (amount <= 0) {
            etAmount.error = getString(R.string.err_amount_invalid)
            etAmount.requestFocus()
            return
        }
        if (amount > 1_000_000_000_000_000.0) {
            etAmount.error = getString(R.string.err_amount_too_large)
            etAmount.requestFocus()
            return
        }

        if (dateText.isEmpty() || dateText == getString(R.string.pick_date_placeholder)) {
            Toast.makeText(this, getString(R.string.err_date_required), Toast.LENGTH_SHORT).show()
            return
        }

        val uid = userId ?: run {
            Toast.makeText(this, getString(R.string.need_login), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            return
        }

        val pickedDate = safeParseDateOrNull(dateText) ?: Date()
        val monthYear = monthYearFrom(pickedDate)
        val pickedTime = pickedDate.time
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(pickedDate)

        val doc = hashMapOf(
            "userId" to uid,
            "userEmail" to userEmail,
            "amount" to amount,
            "description" to description,
            "category" to categoryId,   // <--- LƯU ID Ở ĐÂY
            "type" to type,
            "date" to dateStr,
            "monthYear" to monthYear,
            "timestamp" to pickedTime,
            "createdAt" to Timestamp.now()
        )

        // Show loading
        btnSave.isEnabled = false
        btnSave.text = getString(R.string.saving)

        val targetCol = if (isIncome) incomesCollection else expensesCollection
        targetCol.add(doc)
            .addOnSuccessListener {
                hideForm()
                clearForm()

                btnSave.isEnabled = true
                btnSave.text = getString(R.string.save)

                val formattedAmount = formatCurrency(amount)
                val typeText = if (isIncome)
                    getString(R.string.type_income)
                else
                    getString(R.string.type_expense)

                Toast.makeText(
                    this,
                    getString(
                        R.string.saved_type_amount,
                        typeText,
                        formattedAmount,
                        getString(R.string.currency_vnd_short)
                    ),
                    Toast.LENGTH_SHORT
                ).show()

                if (monthYear != currentViewingMonthYear) {
                    currentViewingCalendar.time = pickedDate
                    updateCurrentMonthYear()
                    attachRealtime()
                }
            }
            .addOnFailureListener { e ->
                btnSave.isEnabled = true
                btnSave.text = getString(R.string.save)
                Toast.makeText(this, getString(R.string.err_generic, e.message ?: ""), Toast.LENGTH_LONG).show()
            }
    }

    private fun attachRealtime() {
        val uid = userId ?: run {
            clearUiData()
            return
        }

        // Remove old listeners
        detachRealtime()

        //  Reset trạng thái cho tháng mới
        expenseLoadedForCurrentMonth = false
        incomeLoadedForCurrentMonth = false

        expenses.clear()
        incomes.clear()
        totalExpense = 0.0
        totalIncome = 0.0
        pushUi()

        // Only get data for current viewing month
        val expQuery = expensesCollection
            .whereEqualTo("userId", uid)
            .whereEqualTo("monthYear", currentViewingMonthYear)

        val incQuery = incomesCollection
            .whereEqualTo("userId", uid)
            .whereEqualTo("monthYear", currentViewingMonthYear)

        expenseListener = expQuery.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("Realtime", "Expense listen failed: ${e.message}", e)
                return@addSnapshotListener
            }
            val tmp = mutableListOf<Expense>()
            var sum = 0.0
            snapshot?.forEach { doc ->
                val d = doc.data
                val item = Expense(
                    id = doc.id,
                    amount = (d["amount"] as? Number)?.toDouble() ?: 0.0,
                    description = d["description"] as? String ?: "",
                    category = d["category"] as? String ?: "",
                    date = d["date"] as? String ?: "",
                    monthYear = d["monthYear"] as? String ?: "",
                    timestamp = (d["timestamp"] as? Number)?.toLong() ?: 0L
                )
                tmp.add(item)
                sum += item.amount
            }
            tmp.sortByDescending { it.timestamp }
            expenses.clear(); expenses.addAll(tmp)
            totalExpense = sum
            expenseLoadedForCurrentMonth = true
            pushUi()
        }

        incomeListener = incQuery.addSnapshotListener { snapshot, e ->
            if (e != null) {
                Log.e("Realtime", "Income listen failed: ${e.message}", e)
                return@addSnapshotListener
            }
            val tmp = mutableListOf<Income>()
            var sum = 0.0
            snapshot?.forEach { doc ->
                val d = doc.data
                val item = Income(
                    id = doc.id,
                    amount = (d["amount"] as? Number)?.toDouble() ?: 0.0,
                    description = d["description"] as? String ?: "",
                    category = d["category"] as? String ?: "",
                    date = d["date"] as? String ?: "",
                    monthYear = d["monthYear"] as? String ?: "",
                    timestamp = (d["timestamp"] as? Number)?.toLong() ?: 0L
                )
                tmp.add(item)
                sum += item.amount
            }
            tmp.sortByDescending { it.timestamp }
            incomes.clear(); incomes.addAll(tmp)
            totalIncome = sum
            incomeLoadedForCurrentMonth = true
            pushUi()
        }
    }

    private fun detachRealtime() {
        expenseListener?.remove(); expenseListener = null
        incomeListener?.remove(); incomeListener = null
    }

    private fun clearUiData() {
        expenses.clear(); incomes.clear()
        totalExpense = 0.0; totalIncome = 0.0
        pushUi()
    }

    private fun pushUi() {
        // Update fragments
        if (::pagerAdapter.isInitialized) {
            pagerAdapter.expenseFragment.updateExpenses(expenses)
            pagerAdapter.incomeFragment.updateIncomes(incomes)
        }

        // Calculate current balance
        val currentBalance = totalIncome - totalExpense

        // Update UI with formatting
        // Update UI với format K/M, không VNĐ
        tvCurrentBalance.text = formatAmountShort(currentBalance)
        tvTotalExpense.text   = formatAmountShort(totalExpense)
        tvTotalIncome.text    = formatAmountShort(totalIncome)


        val monthDisplay = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(currentViewingCalendar.time)
        Log.d("PushUI", "Month $monthDisplay - Balance: $currentBalance, Expense: ${expenses.size} = $totalExpense, Income: ${incomes.size} = $totalIncome")

        val anchor = findViewById<View>(android.R.id.content)
        BudgetWarning.maybeWarn(
            context = this,
            totalIncome = totalIncome.toLong(),
            totalExpense = totalExpense.toLong(),
            monthLabel = monthDisplay,             // <-- TRUYỀN THÁNG VÀO ĐÂY
            anchorView = anchor
        ) {
            startActivity(Intent(this, StatisticActivity::class.java))
        }
    }

    private fun formatCurrency(amount: Double): String {
        return try {
            vndFormatter.format(amount.toLong())
        } catch (e: Exception) {
            Log.e("FormatCurrency", "Error formatting: $amount", e)
            "0"
        }
    }

    private fun setupBottomNavigation() {
        val bottomNavigation = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { hideForm(); true }
                R.id.nav_statistics -> {
                    requireLoginThen { startActivity(Intent(this, StatisticActivity::class.java)) }
                    true
                }
                R.id.nav_tips -> {
                    startActivity(Intent(this, TipsActivity::class.java))
                    true
                }
                R.id.nav_account -> {
                    startActivity(Intent(this, ProfileActivity::class.java)); true
                }
                else -> false
            }
        }
    }

    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() {
        if (isFormVisible()) {
            hideForm()
            clearForm()
        } else {
            super.onBackPressed()
        }
    }

    // ViewPager adapter
    private inner class ViewPagerAdapter(fa: FragmentActivity) : FragmentStateAdapter(fa) {
        val expenseFragment: ExpenseFragment = ExpenseFragment()
        val incomeFragment: IncomeFragment = IncomeFragment()
        override fun getItemCount(): Int = 2
        override fun createFragment(position: Int): Fragment =
            if (position == 0) expenseFragment else incomeFragment
    }

    private fun attachThousandSeparator(editText: EditText) {
        var isFormatting = false

        editText.addTextChangedListener(object : TextWatcher {
            private var previousText = ""
            private var cursorPosition = 0

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                if (!isFormatting) {
                    previousText = s?.toString() ?: ""
                    cursorPosition = editText.selectionStart
                }
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return

                val input = s?.toString() ?: ""
                val digitsOnly = input.filter { it.isDigit() }

                if (digitsOnly.isEmpty() || digitsOnly.toLongOrNull() == 0L) {
                    isFormatting = true
                    editText.setText("")
                    editText.setSelection(0)
                    isFormatting = false
                    return
                }

                val limitedDigits = if (digitsOnly.length > 15) {
                    digitsOnly.substring(0, 15)
                } else {
                    digitsOnly
                }

                try {
                    val number = limitedDigits.toLong()
                    val formatted = vndFormatter.format(number)

                    if (formatted == input) return

                    val newCursorPosition = calculateCursorPosition(
                        previousText,
                        formatted,
                        cursorPosition
                    )

                    isFormatting = true
                    editText.setText(formatted)
                    editText.setSelection(newCursorPosition.coerceIn(0, formatted.length))
                    isFormatting = false

                } catch (e: NumberFormatException) {
                    Log.e("VNDFormatter", "Number too large: $limitedDigits")
                }
            }
        })
    }

    private fun calculateCursorPosition(
        previousText: String,
        newText: String,
        oldCursorPos: Int
    ): Int {
        val digitsRightOfCursor = previousText
            .substring(oldCursorPos.coerceIn(0, previousText.length))
            .count { it.isDigit() }

        if (digitsRightOfCursor == 0) {
            return newText.length
        }

        var count = 0
        for (i in newText.length - 1 downTo 0) {
            if (newText[i].isDigit()) {
                count++
                if (count == digitsRightOfCursor) {
                    return (i + 1).coerceAtMost(newText.length)
                }
            }
        }

        return 0
    }
}