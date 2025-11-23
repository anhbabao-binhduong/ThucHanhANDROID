package com.example.myapplication

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class PieChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class PieSlice(
        val category: String,
        val amount: Double,
        val color: Int,
        val icon: String
    )

    private val slices = mutableListOf<PieSlice>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var animationProgress = 0f
    private var centerX = 0f
    private var centerY = 0f
    private var radius = 0f

    // Dùng string trong resources (tự đổi theo ngôn ngữ hệ thống)
    private var centerTitle: String = context.getString(R.string.center_total)
    private var centerSubtitle: String = ""

    // Bảng màu
    private val colors = listOf(
        Color.parseColor("#FF6B6B"),
        Color.parseColor("#4ECDC4"),
        Color.parseColor("#FFE66D"),
        Color.parseColor("#95E1D3"),
        Color.parseColor("#F38181"),
        Color.parseColor("#AA96DA"),
        Color.parseColor("#FCBAD3"),
        Color.parseColor("#A8D8EA"),
        Color.parseColor("#FFAAA5"),
        Color.parseColor("#A8E6CF")
    )

    init {
        textPaint.textSize = 36f
        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.DEFAULT_BOLD

        iconPaint.textSize = 48f
        iconPaint.textAlign = Paint.Align.CENTER
    }

    /** Tuỳ biến text trung tâm (title/subtitle) */
    fun setCenterText(title: String, subtitle: String) {
        centerTitle = title
        centerSubtitle = subtitle
        invalidate()
    }

    /** Nạp dữ liệu: map<category, Pair<amount, emojiIcon>> */
    fun setData(categoryData: Map<String, Pair<Double, String>>) {
        slices.clear()

        if (categoryData.isEmpty()) {
            invalidate()
            return
        }

        categoryData.entries.forEachIndexed { index, (category, data) ->
            val (amount, icon) = data
            slices.add(
                PieSlice(
                    category = category,
                    amount = amount,
                    color = colors[index % colors.size],
                    icon = icon
                )
            )
        }

        // Animation
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animationProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    /** Trả về map <category, color> khớp đúng màu đang vẽ */
    fun getColorMap(): Map<String, Int> = slices.associate { it.category to it.color }

    /** (Tuỳ chọn) lấy các lát hiện tại */
    fun getSlices(): List<PieSlice> = slices.toList()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        centerX = w / 2f
        centerY = h / 2f
        radius = min(w, h) / 2.0f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (slices.isEmpty()) {
            // Vẽ placeholder khi không có dữ liệu
            paint.color = Color.parseColor("#E2E8F0")
            paint.style = Paint.Style.FILL
            canvas.drawCircle(centerX, centerY, radius, paint)

            textPaint.textSize = 40f
            textPaint.color = Color.parseColor("#94A3B8")
            canvas.drawText(
                context.getString(R.string.empty_chart),
                centerX, centerY, textPaint
            )
            return
        }

        val total = slices.sumOf { it.amount }
        var startAngle = -90f

        val rectF = RectF(
            centerX - radius, centerY - radius,
            centerX + radius, centerY + radius
        )

        slices.forEach { slice ->
            val sweepAngle = (slice.amount / total * 360f * animationProgress).toFloat()

            // Vẽ slice
            paint.color = slice.color
            paint.style = Paint.Style.FILL
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)

            // Viền trắng giữa các lát
            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)

            // Icon trên lát (đủ lớn)
            if (sweepAngle > 20) {
                val angle = Math.toRadians((startAngle + sweepAngle / 2).toDouble())
                val iconRadius = radius * 0.65f
                val iconX = centerX + (iconRadius * cos(angle)).toFloat()
                val iconY = centerY + (iconRadius * sin(angle)).toFloat() + 15f
                canvas.drawText(slice.icon, iconX, iconY, iconPaint)
            }

            startAngle += sweepAngle
        }

        // Donut hole
        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawCircle(centerX, centerY, radius * 0.4f, paint)

        // Text trung tâm
        textPaint.textSize = 32f
        textPaint.color = Color.parseColor("#1E293B")
        canvas.drawText(centerTitle, centerX, centerY - 10f, textPaint)

        textPaint.textSize = 24f
        textPaint.color = Color.parseColor("#64748B")
        canvas.drawText(centerSubtitle, centerX, centerY + 25f, textPaint)
    }
}
