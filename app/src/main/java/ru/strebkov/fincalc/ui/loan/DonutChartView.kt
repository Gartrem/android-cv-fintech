package ru.strebkov.fincalc.ui.loan

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import androidx.core.content.ContextCompat
import ru.strebkov.fincalc.R
import android.graphics.Paint
import android.graphics.RectF
import android.os.Parcelable
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.os.bundleOf
import kotlin.math.min

/**
 * Кастомная кольцевая диаграмма «тело долга / проценты» с анимацией.
 * Считает размеры в onMeasure/onSizeChanged, не аллоцирует объекты в onDraw,
 * сохраняет долю при повороте экрана.
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val stroke = 22f * density

    private val principalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = stroke; color = ContextCompat.getColor(context, R.color.brand)
    }
    private val interestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = stroke; color = ContextCompat.getColor(context, R.color.accent)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER; textSize = 22f * density; color = ContextCompat.getColor(context, R.color.text_primary)
        isFakeBoldText = true
    }
    private val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER; textSize = 12f * density; color = ContextCompat.getColor(context, R.color.text_secondary)
    }
    private val arc = RectF()

    /** Целевая доля процентов в общей сумме выплат, 0..1. */
    private var interestShare = 0f
    /** Текущий прогресс анимации, 0..1. */
    private var progress = 0f
    private var animator: ValueAnimator? = null

    fun setData(principal: Double, interest: Double, animate: Boolean = true) {
        val total = principal + interest
        interestShare = if (total > 0) (interest / total).toFloat() else 0f
        contentDescription = "Переплата ${(interestShare * 100).toInt()}% от общей суммы выплат"
        animator?.cancel()
        if (!animate) {
            progress = 1f; invalidate(); return
        }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900
            interpolator = DecelerateInterpolator()
            addUpdateListener { progress = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desired = (200 * density).toInt()
        val w = resolveSize(desired, widthMeasureSpec)
        val h = resolveSize(desired, heightMeasureSpec)
        val side = min(w, h)
        setMeasuredDimension(side, side)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val half = stroke / 2
        arc.set(paddingLeft + half, paddingTop + half, w - paddingRight - half, h - paddingBottom - half)
    }

    override fun onDraw(canvas: Canvas) {
        val sweepTotal = 360f * progress
        val interestSweep = sweepTotal * interestShare
        canvas.drawArc(arc, -90f, sweepTotal - interestSweep, false, principalPaint)
        canvas.drawArc(arc, -90f + sweepTotal - interestSweep, interestSweep, false, interestPaint)

        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText("${(interestShare * 100 * progress).toInt()}%", cx, cy, labelPaint)
        canvas.drawText("переплата", cx, cy + captionPaint.textSize * 1.4f, captionPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onSaveInstanceState(): Parcelable =
        bundleOf(KEY_SUPER to super.onSaveInstanceState(), KEY_SHARE to interestShare)

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is android.os.Bundle) {
            interestShare = state.getFloat(KEY_SHARE)
            progress = 1f
            @Suppress("DEPRECATION")
            super.onRestoreInstanceState(state.getParcelable(KEY_SUPER))
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    private companion object {
        const val KEY_SUPER = "super"
        const val KEY_SHARE = "share"
    }
}
