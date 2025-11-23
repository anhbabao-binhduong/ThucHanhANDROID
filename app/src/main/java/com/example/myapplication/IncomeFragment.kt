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

class IncomeFragment : Fragment(R.layout.fragment_income) {

    private var recyclerView: RecyclerView? = null
    private var adapter: IncomeAdapter? = null
    private var pendingIncomes: List<Income>? = null

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val incomesCol by lazy { db.collection("incomes") }

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MM/yyyy", Locale.getDefault())
    private val currencyFormat = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView(view)
        pendingIncomes?.let { adapter?.updateIncomes(it); pendingIncomes = null }
    }

    private fun setupRecyclerView(view: View) {
        recyclerView = view.findViewById(R.id.rvIncomes)
        recyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = IncomeAdapter(
                mutableListOf(),
                onEdit   = { item -> showOptionsMenu(item) },
                onDelete = { item -> showOptionsMenu(item) }
            ).also { this@IncomeFragment.adapter = it }

            val divider = DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
            ContextCompat.getDrawable(requireContext(), android.R.drawable.divider_horizontal_bright)?.let {
                divider.setDrawable(it)
            }
            addItemDecoration(divider)
            setHasFixedSize(true)
        }
    }

    fun updateIncomes(incomes: List<Income>) {
        if (adapter == null) pendingIncomes = incomes.toList()
        else adapter?.updateIncomes(incomes)
    }

    /** Bottom sheet xem nhanh + hành động */
    private fun showOptionsMenu(item: Income) {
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

        tvDescription.text = if (item.description.isNotBlank())
            item.description else getString(R.string.no_description)

        tvAmount.text = getString(
            R.string.amount_with_unit,
            formatVnd(item.amount),
            getString(R.string.currency_vnd_short)
        )

        // item.category là ID -> hiển thị label theo ngôn ngữ
        tvCategory.text = getLocalizedIncomeCategory(ctx, item.category)
        tvDate.text = item.date

        btnEdit.setOnClickListener { dialog.dismiss(); showEditBottomSheet(item) }
        btnDelete.setOnClickListener { dialog.dismiss(); confirmDelete(item) }
        btnCancel.setText(R.string.dialog_cancel)
        btnCancel.setOnClickListener { dialog.dismiss() }

        dialog.show()
    }

    private fun confirmDelete(item: Income) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.confirm_delete_title)
            .setMessage(
                getString(
                    R.string.confirm_delete_message,
                    if (item.description.isBlank())
                        getLocalizedIncomeCategory(requireContext(), item.category)
                    else
                        item.description,
                    getString(
                        R.string.amount_with_unit,
                        formatVnd(item.amount),
                        getString(R.string.currency_vnd_short)
                    )
                )
            )
            .setPositiveButton(R.string.action_delete) { _, _ -> deleteIncome(item) }
            .setNegativeButton(R.string.dialog_cancel, null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun deleteIncome(item: Income) {
        incomesCol.document(item.id).delete()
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

    private fun showEditBottomSheet(item: Income) {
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

        tvTitle.setText(R.string.edit_income_title)
        btnCancel.setText(R.string.dialog_cancel)
        btnSave.setText(R.string.dialog_save)

        // Danh mục thu nhập – DÙNG ID + name + icon
        val incomeCategories = listOf(
            CategoryItem("salary",       getString(R.string.cat_salary),       R.drawable.ic_salary),
            CategoryItem("bonus",        getString(R.string.cat_bonus),        R.drawable.ic_bonus),
            CategoryItem("investment",   getString(R.string.cat_investment),   R.drawable.ic_investment),
            CategoryItem("business",     getString(R.string.cat_business),     R.drawable.ic_business),
            CategoryItem("freelance",    getString(R.string.cat_freelance),    R.drawable.freelancer),
            CategoryItem("other_income", getString(R.string.cat_other_income), R.drawable.more)
        )

        val spinnerAdapter = CategoryAdapter(ctx, incomeCategories)
        spCategory.adapter = spinnerAdapter

        prefillData(item, edtAmount, edtNote, edtDate, spCategory, incomeCategories)
        setupDatePicker(edtDate, item.date)

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            saveIncome(item, dialog, tilAmount, tilDate, edtAmount, edtNote, edtDate, spCategory)
        }

        dialog.show()
    }

    private fun prefillData(
        item: Income,
        edtAmount: TextInputEditText,
        edtNote: TextInputEditText,
        edtDate: TextInputEditText,
        spCategory: Spinner,
        categories: List<CategoryItem>
    ) {
        edtAmount.setText(if (item.amount == 0.0) "" else item.amount.toLong().toString())
        edtNote.setText(item.description)
        edtDate.setText(item.date)

        // item.category là ID -> so với id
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
                { _, year, month, day ->
                    cal.set(year, month, day)
                    edtDate.setText(dateFormat.format(cal.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun saveIncome(
        item: Income,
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

        var ok = true
        if (amountStr.toDoubleOrNull() == null || amountStr.toDouble() <= 0) {
            tilAmount.error = getString(R.string.err_amount_invalid); ok = false
        }
        if (dateStr.isBlank()) {
            tilDate.error = getString(R.string.err_date_required); ok = false
        }
        if (!ok) return

        val amount = amountStr.toDouble()
        val pickedDate = parseDate(dateStr) ?: Date()

        // Lưu ID category, không lưu label
        val categoryId = selectedCategory?.id ?: item.category

        val updates = mapOf(
            "amount"    to amount,
            "description" to note,
            "category"  to categoryId,
            "date"      to dateStr,
            "timestamp" to pickedDate.time,
            "monthYear" to monthYearFormat.format(pickedDate)
        )

        incomesCol.document(item.id).update(updates)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), getString(R.string.toast_updated_ok), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    requireContext(),
                    getString(R.string.err_generic, e.message ?: ""),
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun parseDate(s: String): Date? =
        try { dateFormat.parse(s) } catch (_: Exception) { null }

    private fun formatVnd(v: Double): String =
        currencyFormat.format(v).replace(",", ".")

    // Map ID thu nhập -> text theo ngôn ngữ
    private fun getLocalizedIncomeCategory(ctx: android.content.Context, key: String): String =
        when (key) {
            "salary"       -> ctx.getString(R.string.cat_salary)
            "bonus"        -> ctx.getString(R.string.cat_bonus)
            "investment"   -> ctx.getString(R.string.cat_investment)
            "business"     -> ctx.getString(R.string.cat_business)
            "freelance"    -> ctx.getString(R.string.cat_freelance)
            "other_income" -> ctx.getString(R.string.cat_other_income)
            else           -> ctx.getString(R.string.cat_other_income)
        }

    override fun onDestroyView() {
        recyclerView?.adapter = null
        adapter = null
        recyclerView = null
        super.onDestroyView()
    }
}
