package com.example.myapplication

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class ExpenseFragment : Fragment(R.layout.fragment_expense) {

    private var recyclerView: RecyclerView? = null
    private var adapter: ExpenseAdapter? = null
    private var pendingExpenses: List<Expense>? = null

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val expensesCol by lazy { db.collection("expenses") }

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MM/yyyy", Locale.getDefault())
    private val currencyFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView(view)
        pendingExpenses?.let { adapter?.updateExpenses(it); pendingExpenses = null }
    }

    private fun setupRecyclerView(view: View) {
        recyclerView = view.findViewById(R.id.rvExpenses)
        recyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ExpenseAdapter(
                mutableListOf(),
                onEdit   = { item -> showOptionsMenu(item) },
                onDelete = { item -> showOptionsMenu(item) } // nếu sau tách riêng thì đổi sau
            ).also { this@ExpenseFragment.adapter = it }

            val divider = DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
            ContextCompat.getDrawable(requireContext(), android.R.drawable.divider_horizontal_bright)?.let {
                divider.setDrawable(it)
            }
            addItemDecoration(divider)
            setHasFixedSize(true)
        }
    }

    fun updateExpenses(expenses: List<Expense>) {
        if (adapter == null) pendingExpenses = expenses.toList()
        else adapter?.updateExpenses(expenses)
    }

    /** Bottom sheet xem nhanh + hành động */
    private fun showOptionsMenu(item: Expense) {
        val ctx = requireContext()
        val dialog = BottomSheetDialog(ctx)
        val view = layoutInflater.inflate(R.layout.bottomsheet_options_menu, null)
        dialog.setContentView(view)

        val tvDescription = view.findViewById<TextView>(R.id.tvTransactionDescription)
        val tvAmount      = view.findViewById<TextView>(R.id.tvTransactionAmount)
        val tvCategory    = view.findViewById<TextView>(R.id.tvTransactionCategory)
        val tvDate        = view.findViewById<TextView>(R.id.tvTransactionDate)
        val btnEdit       = view.findViewById<LinearLayout>(R.id.btnEdit)
        val btnDelete     = view.findViewById<LinearLayout>(R.id.btnDelete)
        val btnCancel     = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)

        tvDescription.text = if (item.description.isNotBlank()) item.description
        else getString(R.string.no_description)

        tvAmount.text = getString(
            R.string.amount_with_unit,
            formatVnd(item.amount),
            getString(R.string.currency_vnd_short)
        )

        // Hiển thị label danh mục từ ID (item.category là id: "rent", "food"...)
        tvCategory.text = getLocalizedCategory(ctx, item.category)

        tvDate.text = item.date

        btnEdit.setOnClickListener { dialog.dismiss(); showEditBottomSheet(item) }
        btnDelete.setOnClickListener { dialog.dismiss(); confirmDelete(item) }
        btnCancel.setText(R.string.dialog_cancel)
        btnCancel.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun confirmDelete(item: Expense) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.confirm_delete_title)
            .setMessage(
                getString(
                    R.string.confirm_delete_message,
                    if (item.description.isBlank())
                        getLocalizedCategory(requireContext(), item.category)
                    else
                        item.description,
                    getString(
                        R.string.amount_with_unit,
                        formatVnd(item.amount),
                        getString(R.string.currency_vnd_short)
                    )
                )
            )
            .setPositiveButton(R.string.action_delete) { _, _ -> deleteExpense(item) }
            .setNegativeButton(R.string.dialog_cancel, null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun deleteExpense(item: Expense) {
        expensesCol.document(item.id).delete()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), getString(R.string.toast_deleted_ok), Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    getString(R.string.toast_deleted_fail, e.message ?: ""),
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun showEditBottomSheet(item: Expense) {
        val ctx = requireContext()
        val dialog = BottomSheetDialog(ctx)
        val view = layoutInflater.inflate(R.layout.bottomsheet_edit_transaction, null)
        dialog.setContentView(view)

        val tvTitle   = view.findViewById<TextView>(R.id.tvTitle)
        val tilAmount = view.findViewById<TextInputLayout>(R.id.tilAmount)
        val tilDate   = view.findViewById<TextInputLayout>(R.id.tilDate)
        val tilNote   = view.findViewById<TextInputLayout>(R.id.tilNote)
        val edtAmount = view.findViewById<TextInputEditText>(R.id.edtAmount)
        val edtNote   = view.findViewById<TextInputEditText>(R.id.edtNote)
        val edtDate   = view.findViewById<TextInputEditText>(R.id.edtDate)
        val spCategory= view.findViewById<Spinner>(R.id.spCategory)
        val btnCancel = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
        val btnSave   = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)

        tvTitle.setText(R.string.edit_expense_title)
        btnCancel.setText(R.string.dialog_cancel)
        btnSave.setText(R.string.dialog_save)

        // DANH MỤC CHO POPUP EDIT — dùng ID giống MainActivity & ExpenseAdapter
        val expenseCategories = listOf(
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

        val spinnerAdapter = CategoryAdapter(ctx, expenseCategories)
        spCategory.adapter = spinnerAdapter

        prefillData(item, edtAmount, edtNote, edtDate, spCategory, expenseCategories)
        setupDatePicker(edtDate, item.date)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            saveExpense(item, dialog, tilAmount, tilDate, edtAmount, edtNote, edtDate, spCategory)
        }

        dialog.show()
    }

    private fun prefillData(
        item: Expense,
        edtAmount: TextInputEditText,
        edtNote: TextInputEditText,
        edtDate: TextInputEditText,
        spCategory: Spinner,
        categories: List<CategoryItem>
    ) {
        edtAmount.setText(if (item.amount == 0.0) "" else item.amount.toLong().toString())
        edtNote.setText(item.description)
        edtDate.setText(item.date)

        // item.category bây giờ là ID -> so với id
        val idx = categories.indexOfFirst { it.id == item.category }
        spCategory.setSelection(if (idx >= 0) idx else 0)
    }

    private fun setupDatePicker(edtDate: TextInputEditText, currentDate: String) {
        val cal = Calendar.getInstance()
        edtDate.setOnClickListener {
            val date = parseDate(edtDate.text?.toString() ?: currentDate) ?: Date()
            cal.time = date
            DatePickerDialog(
                requireContext(),
                { _, y, m, d -> cal.set(y, m, d); edtDate.setText(dateFormat.format(cal.time)) },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveExpense(
        item: Expense,
        dialog: BottomSheetDialog,
        tilAmount: TextInputLayout,
        tilDate: TextInputLayout,
        edtAmount: TextInputEditText,
        edtNote: TextInputEditText,
        edtDate: TextInputEditText,
        spCategory: Spinner
    ) {
        tilAmount.error = null
        tilDate.error   = null

        val amountStr = edtAmount.text.toString().trim()
        val note = edtNote.text.toString().trim()
        val dateStr = edtDate.text.toString().trim()
        val selectedCategory = spCategory.selectedItem as? CategoryItem

        if (!validateInput(amountStr, dateStr, tilAmount, tilDate)) return

        val amount = amountStr.toDouble()
        val pickedDate = parseDate(dateStr) ?: Date()

        // Lưu ID category, không lưu name
        val categoryId = selectedCategory?.id ?: item.category

        val updates = mapOf(
            "amount"    to amount,
            "description" to note,
            "category"  to categoryId,
            "date"      to dateStr,
            "timestamp" to pickedDate.time,
            "monthYear" to monthYearFormat.format(pickedDate)
        )

        expensesCol.document(item.id).update(updates)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), getString(R.string.toast_updated_ok), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), getString(R.string.err_generic, e.message ?: ""), Toast.LENGTH_LONG).show()
            }
    }

    private fun validateInput(
        amount: String,
        date: String,
        tilAmount: TextInputLayout,
        tilDate: TextInputLayout
    ): Boolean {
        var ok = true
        if (amount.toDoubleOrNull() == null || amount.toDouble() <= 0) {
            tilAmount.error = getString(R.string.err_amount_invalid); ok = false
        }
        if (date.isBlank()) {
            tilDate.error = getString(R.string.err_date_required); ok = false
        }
        return ok
    }

    private fun parseDate(s: String): Date? = try { dateFormat.parse(s) } catch (_: Exception) { null }

    private fun formatVnd(v: Double): String = currencyFormat.format(v).replace(",", ".")

    // Dùng chung với ExpenseAdapter: hiển thị label từ id
    private fun getLocalizedCategory(ctx: android.content.Context, key: String): String =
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

    override fun onDestroyView() {
        recyclerView?.adapter = null
        adapter = null
        recyclerView = null
        super.onDestroyView()
    }
}
