package com.noor.wallelock

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.view.animation.LinearInterpolator

/**
 * The HUSH mark: a dove whose body flows into the H-U-S-H wordmark.
 *
 * It behaves like the old Wall-E eyes: it IS the fingerprint scanner.
 * Tapping the eye (or anywhere on the mark) shows the fingerprint prompt.
 *
 *  - IDLE : soft gold, gentle breathing glow across the whole mark
 *  - SCAN : a gold arc sweeps around the mark
 *  - OK   : turns green and pulses once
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
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val head = Path()
    private val wing = Path()
    private val wordmark = Path()
    private val tail = Path()

    // Eye position in the 100x100 design space (used for the tap target).
    private var eyeX = 0f
    private var eyeY = 0f
    private var eyeR = 0f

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
            ObjectAnimator.ofFloat(this, "translationX", 0f, -18f, 18f, -12f, 12f, 0f)
                .setDuration(420).start()
        }
        if (s == State.OK) {
            ObjectAnimator.ofFloat(this, "scaleX", 1f, 1.1f, 1f).setDuration(360).start()
            ObjectAnimator.ofFloat(this, "scaleY", 1f, 1.1f, 1f).setDuration(360).start()
        }
        invalidate()
    }

    private fun startBreathing() {
        breather = ValueAnimator.ofFloat(0.4f, 1f).apply {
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

    /** Build the paths in the 100x100 design space, then transform to the view. */
    private fun buildPaths(w: Float, h: Float) {
        val s = minOf(w, h) / 100f
        val ox = (w - 100f * s) / 2f
        val oy = (h - 100f * s) / 2f

        // --- Head: rounded bird head on the left, beak pointing left ---
        head.reset()
        head.moveTo(ox + 34f * s, oy + 40f * s)          // under the beak
        head.cubicTo(ox + 26f * s, oy + 38f * s, ox + 24f * s, oy + 30f * s, ox + 31f * s, oy + 27f * s)
        head.cubicTo(ox + 36f * s, oy + 25f * s, ox + 41f * s, oy + 27f * s, ox + 43f * s, oy + 31f * s)
        head.lineTo(ox + 52f * s, oy + 29f * s)          // beak tip
        head.lineTo(ox + 45f * s, oy + 35f * s)
        head.cubicTo(ox + 47f * s, oy + 39f * s, ox + 44f * s, oy + 43f * s, ox + 39f * s, oy + 44f * s)
        head.close()

        // --- Wing: a soft arc above the body ---
        wing.reset()
        wing.moveTo(ox + 40f * s, oy + 44f * s)
        wing.cubicTo(ox + 48f * s, oy + 40f * s, ox + 58f * s, oy + 40f * s, ox + 64f * s, oy + 45f * s)
        wing.cubicTo(ox + 58f * s, oy + 44f * s, ox + 50f * s, oy + 45f * s, ox + 44f * s, oy + 48f * s)
        wing.close()

        // --- Wordmark: body flows into H U S H ---
        // H (left, short)
        wordmark.reset()
        wordmark.moveTo(ox + 39f * s, oy + 44f * s)
        wordmark.cubicTo(ox + 46f * s, oy + 50f * s, ox + 55f * s, oy + 52f * s, ox + 62f * s, oy + 51f * s)
        wordmark.lineTo(ox + 62f * s, oy + 45f * s)
        wordmark.lineTo(ox + 66f * s, oy + 45f * s)
        wordmark.lineTo(ox + 66f * s, oy + 52f * s)
        // U
        wordmark.lineTo(ox + 70f * s, oy + 52f * s)
        wordmark.lineTo(ox + 70f * s, oy + 44f * s)
        wordmark.lineTo(ox + 74f * s, oy + 44f * s)
        wordmark.lineTo(ox + 74f * s, oy + 53f * s)
        // S (a small step)
        wordmark.lineTo(ox + 78f * s, oy + 53f * s)
        wordmark.lineTo(ox + 78f * s, oy + 47f * s)
        wordmark.lineTo(ox + 82f * s, oy + 47f * s)
        wordmark.lineTo(ox + 82f * s, oy + 53f * s)
        // H (right, tall)
        wordmark.lineTo(ox + 86f * s, oy + 53f * s)
        wordmark.lineTo(ox + 86f * s, oy + 43f * s)
        wordmark.lineTo(ox + 90f * s, oy + 43f * s)
        wordmark.lineTo(ox + 90f * s, oy + 54f * s)
        // bottom curve back to the bird body
        wordmark.cubicTo(ox + 82f * s, oy + 60f * s, ox + 64f * s, oy + 61f * s, ox + 50f * s, oy + 56f * s)
        wordmark.close()

        // --- Tail: a small feather flick on the right ---
        tail.reset()
        tail.moveTo(ox + 90f * s, oy + 54f * s)
        tail.lineTo(ox + 98f * s, oy + 50f * s)
        tail.lineTo(ox + 95f * s, oy + 56f * s)
        tail.lineTo(ox + 100f * s, oy + 55f * s)
        tail.lineTo(ox + 95f * s, oy + 60f * s)
        tail.lineTo(ox + 90f * s, oy + 58f * s)
        tail.close()

        // Eye position (design space) for the tap target.
        eyeX = ox + 34f * s
        eyeY = oy + 32f * s
        eyeR = 3.4f * s
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        buildPaths(w, h)

        val s = minOf(w, h) / 100f
        val accent = when (state) {
            State.OK -> WColors.EVE
            State.FAIL -> WColors.DANGER
            else -> WColors.GOLD
        }

        // Outer scanning ring around the whole mark.
        ring.color = if (state == State.SCAN) WColors.GOLD else WColors.DARK_RUST
        ring.strokeWidth = 3.5f * s
        ring.alpha = if (state == State.IDLE) (70 + (glow * 120).toInt()).coerceAtMost(190) else 255
        val r = minOf(w, h) * 0.46f
        c.drawCircle(w / 2f, h / 2f, r, ring)

        if (state == State.SCAN) {
            ring.color = accent
            ring.strokeWidth = 5f * s
            ring.alpha = 255
            val a = r
            c.drawArc(w / 2f - a, h / 2f - a, w / 2f + a, h / 2f + a, sweep, 110f, false, ring)
        }

        // The mark itself.
        body.color = accent
        body.alpha = if (state == State.IDLE) (140 + (glow * 115).toInt()).coerceAtMost(255) else 255
        c.drawPath(head, body)
        c.drawPath(wing, body)
        c.drawPath(wordmark, body)
        c.drawPath(tail, body)

        // The eye: a hole punched in the head, exactly like the reference.
        eyePaint.color = WColors.SPACE
        c.drawCircle(eyeX, eyeY, eyeR, eyePaint)
    }

    /** True if the given touch point lands on the bird's eye. */
    fun hitEye(x: Float, y: Float): Boolean {
        val dx = x - eyeX
        val dy = y - eyeY
        // A generous radius so the eye is easy to tap.
        val tap = maxOf(eyeR * 3.2f, minOf(width, height) * 0.12f)
        return dx * dx + dy * dy <= tap * tap
    }
}
