package ru.strebkov.fincalc.ui.loan

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.google.android.material.color.MaterialColors
import kotlin.math.max

/**
 * График остатка долга по месяцам: базовый график (пунктир) и график с досрочным
 * погашением (сплошная линия с заливкой). Линии «прорисовываются» анимацией
 * через PathMeasure.getSegment; пути пересчитываются только при смене данных/размера.
 */
class BalanceChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val primary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorPrimary)
    private val muted = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutline)

    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 2f * density; color = muted
        pathEffect = DashPathEffect(floatArrayOf(6f * density, 4f * density), 0f)
    }
    private val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f * density; color = primary
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = primary; alpha = 28
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 1f * density; color = muted; alpha = 90
    }

    private var base: List<Float> = emptyList()
    private var main: List<Float> = emptyList()

    private val basePath = Path()
    private val mainPath = Path()
    private val fillPath = Path()
    private val baseSegment = Path()
    private val mainSegment = Path()
    private val baseMeasure = PathMeasure()
    private val mainMeasure = PathMeasure()

    private var progress = 1f
    private var animator: ValueAnimator? = null

    /** Остатки долга на конец каждого месяца; [early] пуст, если досрочки нет. */
    fun setData(baseBalances: List<Float>, early: List<Float>, animate: Boolean) {
        base = baseBalances
        main = early.ifEmpty { baseBalances }
        rebuildPaths()
        contentDescription = "Остаток долга: ${base.size} мес. по графику" +
            if (early.isNotEmpty()) ", ${early.size} мес. с досрочным погашением" else ""
        animator?.cancel()
        if (!animate) { progress = 1f; invalidate(); return }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1100
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener { progress = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = rebuildPaths()

    private fun rebuildPaths() {
        if (width == 0 || base.isEmpty()) return
        val left = paddingLeft.toFloat()
        val top = paddingTop + 4f * density
        val chartW = width - paddingLeft - paddingRight.toFloat()
        val chartH = height - paddingBottom - top
        val months = max(base.size, main.size)
        val maxY = max(base.first(), main.first()).coerceAtLeast(1f)

        fun build(path: Path, values: List<Float>) {
            path.reset()
            // Точка 0 — исходная сумма, далее остатки по месяцам.
            path.moveTo(left, top)
            values.forEachIndexed { i, v ->
                path.lineTo(left + chartW * (i + 1) / months, top + chartH * (1f - v / maxY))
            }
        }
        build(basePath, base)
        build(mainPath, main)
        fillPath.set(mainPath)
        fillPath.lineTo(left + chartW * main.size / months, top + chartH)
        fillPath.lineTo(left, top + chartH)
        fillPath.close()
        baseMeasure.setPath(basePath, false)
        mainMeasure.setPath(mainPath, false)
    }

    override fun onDraw(canvas: Canvas) {
        if (base.isEmpty()) return
        val bottom = height - paddingBottom.toFloat()
        canvas.drawLine(paddingLeft.toFloat(), bottom, width - paddingRight.toFloat(), bottom, axisPaint)

        if (progress >= 1f) canvas.drawPath(fillPath, fillPaint)

        baseSegment.reset()
        baseMeasure.getSegment(0f, baseMeasure.length * progress, baseSegment, true)
        if (main !== base) canvas.drawPath(baseSegment, basePaint)

        mainSegment.reset()
        mainMeasure.getSegment(0f, mainMeasure.length * progress, mainSegment, true)
        canvas.drawPath(mainSegment, mainPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
