package com.example.myapplication

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.TextView

object AnimationHelper {

    /**
     * Animate số từ 0 đến giá trị target với hiệu ứng đếm
     */
    fun animateNumber(textView: TextView, targetValue: Double, suffix: String = " ₫", duration: Long = 1000) {
        val animator = ValueAnimator.ofFloat(0f, targetValue.toFloat())
        animator.duration = duration
        animator.interpolator = AccelerateDecelerateInterpolator()

        animator.addUpdateListener { animation ->
            val animatedValue = animation.animatedValue as Float
            textView.text = formatCurrencyForAnimation(animatedValue.toDouble()) + suffix
        }

        animator.start()
    }

    /**
     * Fade in animation cho View
     */
    fun fadeIn(view: View, duration: Long = 500) {
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    /**
     * Slide up animation cho View
     */
    fun slideUp(view: View, duration: Long = 300) {
        view.translationY = view.height.toFloat()
        view.visibility = View.VISIBLE
        view.animate()
            .translationY(0f)
            .setDuration(duration)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    /**
     * Scale animation cho View
     */
    fun scaleIn(view: View, duration: Long = 200) {
        view.scaleX = 0.8f
        view.scaleY = 0.8f
        view.alpha = 0f
        view.visibility = View.VISIBLE
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    /**
     * Pulse animation cho button
     */
    fun pulseButton(view: View) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    private fun formatCurrencyForAnimation(amount: Double): String {
        return java.text.DecimalFormat("#,###").format(amount).replace(",", ".")
    }
}