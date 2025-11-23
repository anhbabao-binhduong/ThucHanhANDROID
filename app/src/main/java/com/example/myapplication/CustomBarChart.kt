//package com.example.myapplication
//
//import android.content.Context
//import android.graphics.*
//import android.util.AttributeSet
//import android.view.View
//import kotlin.math.max
//
//class CustomBarChart @JvmOverloads constructor(
//    context: Context,
//    attrs: AttributeSet? = null,
//    defStyleAttr: Int = 0
//) : View(context, attrs, defStyleAttr) {
//
//    private var incomeAmount = 0.0
//    private var expenseAmount = 0.0
//
//    private val incomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#4CAF50") // Màu xanh lá cho thu nhập
//        style = Paint.Style.FILL
//    }
//
//    private val expensePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#FF5722") // Màu đỏ cho chi tiêu
//        style = Paint.Style.FILL
//    }
//
//    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#333333")
//        textAlign = Paint.Align.CENTER
//        textSize = 32f
//        typeface = Typeface.DEFAULT_BOLD
//    }
//
//    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#666666")
//        textAlign = Paint.Align.CENTER
//        textSize = 36f
//    }
//
//    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#E0E0E0")
//        strokeWidth = 2f
//        style = Paint.Style.STROKE
//    }
//
//    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
//        color = Color.parseColor("#F8F9FA")
//        style = Paint.Style.FILL
//    }
//
//    fun setData(income: Double, expense: Double) {
//        incomeAmount = income
//        expenseAmount = expense
//        invalidate() // Vẽ lại view
//    }
//
//    override fun onDraw(canvas: Canvas) {
//        super.onDraw(canvas)
//
//        // Vẽ background
//        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
//
//        val padding = 60f
//        val chartWidth = width - 2 * padding
//        val chartHeight = height - 120f // Để chỗ cho label
//        val chartTop = 80f
//        val chartBottom = chartTop + chartHeight
//
//        // Tìm giá trị max để scale
//        val maxAmount = max(incomeAmount, expenseAmount)
//        if (maxAmount == 0.0) {
//            // Vẽ thông báo không có dữ liệu
//            canvas.drawText(
//                "Chưa có dữ liệu",
//                width / 2f,
//                height / 2f,
//                labelPaint
//            )
//            return
//        }
//
//        // Vẽ lưới ngang
//        val gridLines = 5
//        for (i in 0..gridLines) {
//            val y = chartTop + (chartHeight * i) / gridLines
//            canvas.drawLine(padding, y, width - padding, y, gridPaint)
//
//            // Vẽ nhãn giá trị
//            val value = maxAmount * (gridLines - i) / gridLines
//            canvas.drawText(
//                formatCurrency(value),
//                padding - 10f,
//                y + 8f,
//                Paint(textPaint).apply {
//                    textAlign = Paint.Align.RIGHT
//                    textSize = 24f
//                }
//            )
//        }
//
//        // Tính toán kích thước cột
//        val barWidth = chartWidth / 6 // Chia 6 để có khoảng cách giữa các cột
//        val barSpacing = barWidth / 2
//
//        // Vẽ cột thu nhập
//        val incomeHeight = if (maxAmount > 0) (incomeAmount / maxAmount * chartHeight).toFloat() else 0f
//        val incomeLeft = padding + barSpacing
//        val incomeRight = incomeLeft + barWidth
//        val incomeTop = chartBottom - incomeHeight
//
//        // Vẽ shadow cho cột thu nhập
//        val shadowPaint = Paint(incomePaint).apply {
//            color = Color.parseColor("#80000000")
//        }
//        canvas.drawRoundRect(
//            incomeLeft + 4f, incomeTop + 4f, incomeRight + 4f, chartBottom + 4f,
//            16f, 16f, shadowPaint
//        )
//
//        // Vẽ cột thu nhập với gradient
//        val incomeGradient = LinearGradient(
//            0f, incomeTop, 0f, chartBottom,
//            Color.parseColor("#66BB6A"), Color.parseColor("#4CAF50"),
//            Shader.TileMode.CLAMP
//        )
//        incomePaint.shader = incomeGradient
//        canvas.drawRoundRect(
//            incomeLeft, incomeTop, incomeRight, chartBottom,
//            16f, 16f, incomePaint
//        )
//
//        // Vẽ cột chi tiêu
//        val expenseHeight = if (maxAmount > 0) (expenseAmount / maxAmount * chartHeight).toFloat() else 0f
//        val expenseLeft = width - padding - barSpacing - barWidth
//        val expenseRight = expenseLeft + barWidth
//        val expenseTop = chartBottom - expenseHeight
//
//        // Vẽ shadow cho cột chi tiêu
//        canvas.drawRoundRect(
//            expenseLeft + 4f, expenseTop + 4f, expenseRight + 4f, chartBottom + 4f,
//            16f, 16f, shadowPaint
//        )
//
//        // Vẽ cột chi tiêu với gradient
//        val expenseGradient = LinearGradient(
//            0f, expenseTop, 0f, chartBottom,
//            Color.parseColor("#FF7043"), Color.parseColor("#FF5722"),
//            Shader.TileMode.CLAMP
//        )
//        expensePaint.shader = expenseGradient
//        canvas.drawRoundRect(
//            expenseLeft, expenseTop, expenseRight, chartBottom,
//            16f, 16f, expensePaint
//        )
//
//        // Vẽ giá trị trên đầu cột
//        if (incomeHeight > 40f) {
//            canvas.drawText(
//                formatCurrency(incomeAmount),
//                (incomeLeft + incomeRight) / 2,
//                incomeTop - 10f,
//                textPaint
//            )
//        }
//
//        if (expenseHeight > 40f) {
//            canvas.drawText(
//                formatCurrency(expenseAmount),
//                (expenseLeft + expenseRight) / 2,
//                expenseTop - 10f,
//                textPaint
//            )
//        }
//
//        // Vẽ nhãn dưới cột
//        canvas.drawText(
//            "Thu nhập",
//            (incomeLeft + incomeRight) / 2,
//            chartBottom + 40f,
//            labelPaint
//        )
//
//        canvas.drawText(
//            "Chi tiêu",
//            (expenseLeft + expenseRight) / 2,
//            chartBottom + 40f,
//            labelPaint
//        )
//
//        // Reset shader
//        incomePaint.shader = null
//        expensePaint.shader = null
//    }
//
//    private fun formatCurrency(amount: Double): String {
//        return when {
//            amount >= 1_000_000 -> "${(amount / 1_000_000).toInt()}M"
//            amount >= 1_000 -> "${(amount / 1_000).toInt()}K"
//            else -> amount.toInt().toString()
//        }
//    }
//}
package com.example.myapplication

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class CustomBarChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var incomeAmount = 0.0
    private var expenseAmount = 0.0

    private val incomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4CAF50")
        style = Paint.Style.FILL
    }
    private val expensePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF5722")
        style = Paint.Style.FILL
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#333333")
        textAlign = Paint.Align.CENTER
        textSize = 32f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#666666")
        textAlign = Paint.Align.CENTER
        textSize = 36f
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0")
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F8F9FA")
        style = Paint.Style.FILL
    }

    fun setData(income: Double, expense: Double) {
        incomeAmount = income
        expenseAmount = expense
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Nền
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        val padding = 60f
        val chartWidth = width - 2 * padding
        val chartHeight = height - 120f
        val chartTop = 80f
        val chartBottom = chartTop + chartHeight

        val maxAmount = max(incomeAmount, expenseAmount)
        if (maxAmount == 0.0) {
            // Không có dữ liệu (lấy từ strings.xml theo ngôn ngữ hệ thống/app)
            labelPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(
                context.getString(R.string.no_data),
                width / 2f,
                height / 2f,
                labelPaint
            )
            return
        }

        // Lưới ngang + nhãn
        val gridLines = 5
        for (i in 0..gridLines) {
            val y = chartTop + (chartHeight * i) / gridLines
            canvas.drawLine(padding, y, width - padding, y, gridPaint)

            val value = maxAmount * (gridLines - i) / gridLines
            val tickPaint = Paint(valuePaint).apply {
                textAlign = Paint.Align.RIGHT
                textSize = 24f
                typeface = Typeface.DEFAULT
            }
            canvas.drawText(
                formatShort(value),
                padding - 10f,
                y + 8f,
                tickPaint
            )
        }

        // Kích thước cột
        val barWidth = chartWidth / 6
        val barSpacing = barWidth / 2

        // Cột Thu nhập
        val incomeHeight = (incomeAmount / maxAmount * chartHeight).toFloat()
        val incomeLeft = padding + barSpacing
        val incomeRight = incomeLeft + barWidth
        val incomeTop = chartBottom - incomeHeight

        val shadowPaint = Paint(incomePaint).apply { color = Color.parseColor("#80000000") }
        canvas.drawRoundRect(
            incomeLeft + 4f, incomeTop + 4f, incomeRight + 4f, chartBottom + 4f,
            16f, 16f, shadowPaint
        )
        incomePaint.shader = LinearGradient(
            0f, incomeTop, 0f, chartBottom,
            Color.parseColor("#66BB6A"), Color.parseColor("#4CAF50"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(
            incomeLeft, incomeTop, incomeRight, chartBottom,
            16f, 16f, incomePaint
        )

        // Cột Chi tiêu
        val expenseHeight = (expenseAmount / maxAmount * chartHeight).toFloat()
        val expenseLeft = width - padding - barSpacing - barWidth
        val expenseRight = expenseLeft + barWidth
        val expenseTop = chartBottom - expenseHeight

        canvas.drawRoundRect(
            expenseLeft + 4f, expenseTop + 4f, expenseRight + 4f, chartBottom + 4f,
            16f, 16f, shadowPaint
        )
        expensePaint.shader = LinearGradient(
            0f, expenseTop, 0f, chartBottom,
            Color.parseColor("#FF7043"), Color.parseColor("#FF5722"),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(
            expenseLeft, expenseTop, expenseRight, chartBottom,
            16f, 16f, expensePaint
        )

        // Giá trị trên đầu cột
        if (incomeHeight > 40f) {
            canvas.drawText(
                formatShort(incomeAmount),
                (incomeLeft + incomeRight) / 2,
                incomeTop - 10f,
                valuePaint
            )
        }
        if (expenseHeight > 40f) {
            canvas.drawText(
                formatShort(expenseAmount),
                (expenseLeft + expenseRight) / 2,
                expenseTop - 10f,
                valuePaint
            )
        }

        // Nhãn dưới cột (lấy từ strings.xml)
        canvas.drawText(
            context.getString(R.string.pie_income),   // ví dụ "Thu nhập" / "Income"
            (incomeLeft + incomeRight) / 2,
            chartBottom + 40f,
            labelPaint
        )
        canvas.drawText(
            context.getString(R.string.pie_expense),  // ví dụ "Chi tiêu" / "Expense"
            (expenseLeft + expenseRight) / 2,
            chartBottom + 40f,
            labelPaint
        )

        incomePaint.shader = null
        expensePaint.shader = null
    }

    /** Rút gọn số đẹp: 1.2K, 3.4M */
    private fun formatShort(amount: Double): String = when {
        amount >= 1_000_000 -> String.format("%.1fM", amount / 1_000_000).trimEnd('0').trimEnd('.')
        amount >= 1_000     -> String.format("%.1fK", amount / 1_000).trimEnd('0').trimEnd('.')
        else -> amount.toInt().toString()
    }
}
