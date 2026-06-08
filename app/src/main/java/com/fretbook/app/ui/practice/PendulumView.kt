package com.fretbook.app.ui.practice

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin

/**
 * Нативная View: рисует маятник метронома на Canvas.
 * Угол качания анимируется ValueAnimator'ом, период зависит от BPM.
 * Встраивается в Compose через AndroidView (критерий XML + Compose).
 */
class PendulumView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private val rodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6750A4")
        strokeWidth = 12f
        strokeCap = Paint.Cap.ROUND
    }
    private val bobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6750A4")
    }
    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CAC4D0")
    }

    private var angle = 0f                 // текущий угол (радианы)
    private val maxAngle = Math.toRadians(28.0).toFloat()
    private var animator: ValueAnimator? = null
    private var bpm = 120
    private var running = false

    fun setBpm(value: Int) {
        bpm = value.coerceIn(40, 300)
        if (running) startSwing()          // перезапуск с новым периодом
    }

    fun setRunning(value: Boolean) {
        running = value
        if (value) startSwing() else stopSwing()
    }

    private fun startSwing() {
        animator?.cancel()
        // полупериод = время одного удара; полный мах туда-обратно = 2 удара
        val beatMs = (60_000L / bpm)
        animator = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
            duration = beatMs * 2
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val phase = it.animatedValue as Float
                angle = maxAngle * sin(phase)   // плавное качание
                invalidate()                    // перерисовать кадр
            }
            start()
        }
    }

    private fun stopSwing() {
        animator?.cancel()
        animator = null
        angle = 0f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pivotX = width / 2f
        val pivotY = height * 0.9f          // точка опоры внизу
        val rodLength = height * 0.7f

        // конец стержня с учётом угла
        val endX = pivotX + rodLength * sin(angle)
        val endY = pivotY - rodLength * cos(angle)

        // основание
        canvas.drawCircle(pivotX, pivotY, 18f, basePaint)
        // стержень
        canvas.drawLine(pivotX, pivotY, endX, endY, rodPaint)
        // груз на конце
        canvas.drawCircle(endX, endY, 26f, bobPaint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animator?.cancel()
    }
}