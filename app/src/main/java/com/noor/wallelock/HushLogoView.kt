package com.noor.wallelock

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.view.animation.LinearInterpolator

/**
 * The HUSH logo: a dove whose body flows into the H-U-S-H wordmark.
 * It behaves like the old Wall-E eyes: it is the fingerprint "scanner".
 *  - IDLE : soft gold, gentle breathing glow
 *  - SCAN : a gold arc sweeps around the mark
 *  - OK   : turns green, pulses once
 *  - FAIL : turns red and shakes
 */
class HushLogoView(context: Context) : View(context) {

    enum class State { IDLE, SCAN, OK, FAIL }

    private var state = State.IDLE
    private var sweep = 0f
    private var glow = 0f
    private var spinner: ValueAnimator? = null
    private var breather: ValueAnimator? = null

    private val body = Paint(Paint.ANTI_ALIAS_FLAG)
    private val accent = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val eye = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = WColors.SPACE }

    private val head = Path()
    private val wordmark = Path()
    private val tail = Path()

    init {
        startBreathing()
    }

    fun setState(s: State) {
        state = s
        spinner?.cancel()
        spinner = null
        if (s == State.SCAN) {
            spinner = ValueAnimator.ofFloat(0f, 360f).apply {
                duration = 1100
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    sweep = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }
        if (s == State.FAIL) {
            ObjectAnimator.ofFloat(this, "translationX", 0f, -20f, 20f, -14f, 14f, 0f)
                .setDuration(420).start()
        }
        if (s == State.OK) {
            ObjectAnimator.ofFloat(this, "scaleX", 1f, 1.12f, 1f).setDuration(360).start()
            ObjectAnimator.ofFloat(this, "scaleY", 1f, 1.12f, 1f).setDuration(360).start()
        }
        invalidate()
    }

    private fun startBreathing() {
        breather = ValueAnimator.ofFloat(0.35f, 0.85f).apply {
            duration = 2200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener {
                glow = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        spinner?.cancel()
        breather?.cancel()
        super.onDetachedFromWindow()
    }

    private fun buildPaths(w: Float, h: Float) {
        // Scale the 108x108 design into the view.
        val s = minOf(w, h) / 108f
        val ox = (w - 108f * s) / 2f
        val oy = (h - 108f * s) / 2f
        fun X(x: Float) = ox + x * s
        fun Y(y: Float) = oy + y * s

        head.reset()
        head.moveTo(X(30f), Y(44f))
        head.cubicTo(X(26f), Y(38f), X(30f), Y(31f), X(37f), Y(31f))
        head.cubicTo(X(40f), Y(31f), X(42f), Y(33f), X(43f), Y(35f))
        head.lineTo(X(50f), Y(33f))
        head.lineTo(X(44f), Y(39f))
        head.cubicTo(X(46f), Y(42f), X(45f), Y(46f), X(41f), Y(48f))
        head.close()

        wordmark.reset()
        wordmark.moveTo(X(41f), Y(48f))
        wordmark.cubicTo(X(48f), Y(52f), X(56f), Y(54f), X(64f), Y(53f))
        wordmark.lineTo(X(64f), Y(47f))
        wordmark.lineTo(X(68f), Y(47f))
        wordmark.lineTo(X(68f), Y(54f))
        wordmark.lineTo(X(72f), Y(54f))
        wordmark.lineTo(X(72f), Y(46f))
        wordmark.lineTo(X(76f), Y(46f))
        wordmark.lineTo(X(76f), Y(55f))
        wordmark.lineTo(X(80f), Y(55f))
        wordmark.lineTo(X(80f), Y(45f))
        wordmark.lineTo(X(84f), Y(45f))
        wordmark.lineTo(X(84f), Y(56f))
        wordmark.cubicTo(X(76f), Y(62f), X(60f), Y(63f), X(48f), Y(58f))
        wordmark.close()

        tail.reset()
        tail.moveTo(X(84f), Y(56f))
        tail.lineTo(X(92f), Y(52f))
        tail.lineTo(X(90f), Y(58f))
        tail.lineTo(X(96f), Y(57f))
        tail.lineTo(X(90f), Y(62f))
        tail.lineTo(X(84f), Y(60f))
        tail.close()
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        buildPaths(w, h)

        val s = minOf(w, h) / 108f
        val accentColor = when (state) {
            State.OK -> WColors.EVE
            State.FAIL -> WColors.DANGER
            else -> WColors.GOLD
        }

        // Outer scanning ring (like the Wall-E eye ring).
        ring.color = if (state == State.SCAN) WColors.GOLD else WColors.DARK_RUST
        ring.strokeWidth = 4f * s
        ring.alpha = if (state == State.IDLE) (90 + (glow * 120).toInt()).coerceAtMost(210) else 255
        val r = minOf(w, h) * 0.42f
        c.drawCircle(w / 2f, h / 2f, r, ring)

        if (state == State.SCAN) {
            ring.color = accentColor
            ring.strokeWidth = 6f * s
            ring.alpha = 255
            val a = r
            c.drawArc(w / 2f - a, h / 2f - a, w / 2f + a, h / 2f + a, sweep, 110f, false, ring)
        }

        // Logo body.
        body.color = accentColor
        body.alpha = if (state == State.IDLE) (150 + (glow * 105).toInt()).coerceAtMost(255) else 255
        c.drawPath(head, body)
        c.drawPath(wordmark, body)
        c.drawPath(tail, body)

        // Eye dot.
        eye.color = WColors.SPACE
        val s2 = minOf(w, h) / 108f
        val ox = (w - 108f * s2) / 2f
        val oy = (h - 108f * s2) / 2f
        c.drawCircle(ox + 38f * s2, oy + 35f * s2, 2f * s2, eye)
    }
}
