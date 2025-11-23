package com.example.myapplication.util

import android.app.Activity
import android.content.Context
import android.view.View
import android.widget.TextView
import com.example.myapplication.ProfileActivity
import com.example.myapplication.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object BudgetWarning {

    private fun prefs(context: Context) =
        context.getSharedPreferences(ProfileActivity.PREFS_NAME, Context.MODE_PRIVATE)

    private fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(ProfileActivity.KEY_NOTIFICATIONS, true)

    /**
     * totalIncome / totalExpense: TRUYỀN VÀO SỬ DỤNG THEO THÁNG ĐANG CHỌN.
     */
    fun maybeWarn(
        context: Context,
        totalIncome: Long,
        totalExpense: Long,
        monthLabel: String? = null,     // "11/2025" hoặc "Tháng 11/2025"
        anchorView: View? = null,
        onViewDetails: (() -> Unit)? = null
    ) {
        if (!isEnabled(context)) return

        // Không có thu nhập => khỏi cảnh báo
        if (totalIncome <= 0L) return

        // Chỉ cảnh báo khi CHI > THU của CHÍNH THÁNG ĐÓ
        if (totalExpense <= totalIncome) return

        val activity = context as? Activity ?: return

        showOverspendDialog(
            activity = activity,
            totalIncome = totalIncome.toDouble(),
            totalExpense = totalExpense.toDouble(),
            monthLabel = monthLabel,
            onViewDetails = onViewDetails
        )
    }

    private fun showOverspendDialog(
        activity: Activity,
        totalIncome: Double,
        totalExpense: Double,
        monthLabel: String? = null,
        onViewDetails: (() -> Unit)?
    ) {
        val dialog = BottomSheetDialog(activity)
        val view = activity.layoutInflater.inflate(R.layout.dialog_budget_exceeded, null)
        dialog.setContentView(view)

        val tvTitle     = view.findViewById<TextView>(R.id.tvTitle)
        val tvMessage   = view.findViewById<TextView>(R.id.tvMessage)
        val tvPercent   = view.findViewById<TextView>(R.id.tvPercent)
        val progressBar = view.findViewById<LinearProgressIndicator>(R.id.progressBudget)
        val btnViewStats = view.findViewById<MaterialButton>(R.id.btnViewStats)
        val btnClose     = view.findViewById<MaterialButton>(R.id.btnClose)

        fun formatMoney(value: Double): String {
            val symbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
                groupingSeparator = '.'
            }
            val df = DecimalFormat("#,###", symbols)
            return df.format(value) + " đ"
        }

        val percent = if (totalIncome > 0) {
            (totalExpense / totalIncome * 100).toInt()
        } else 100

        val clamped = percent.coerceIn(0, 200)

        progressBar?.max = 200
        progressBar?.setProgressCompat(clamped, true)

        // Tiêu đề có kèm tháng nếu truyền vào
        tvTitle?.text = if (!monthLabel.isNullOrBlank()) {
            // thêm trong strings.xml:
            // <string name="overspend_title_with_month">Chi tiêu %1$s vượt thu nhập</string>
            activity.getString(R.string.overspend_title_with_month, monthLabel)
        } else {
            activity.getString(R.string.overspend_title)
        }

        tvMessage?.text = activity.getString(
            R.string.overspend_message_detail,
            formatMoney(totalExpense),
            formatMoney(totalIncome)
        )

        tvPercent?.text = activity.getString(
            R.string.overspend_percent_label,
            percent
        )

        btnViewStats?.setOnClickListener {
            dialog.dismiss()
            onViewDetails?.invoke()
        }

        btnClose?.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
