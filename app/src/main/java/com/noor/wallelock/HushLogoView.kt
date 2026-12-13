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
 * The HUSH mark, traced from the hand-drawn logo:
 * a bird whose head/neck flows into the letters "HUSH".
 *
 * It behaves exactly like the old Wall-E eyes: it is the fingerprint scanner.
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

    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val bird = Path()
    private val beak = Path()
    private val hBar = Path()
    private val uPath = Path()
    private val sPath = Path()
    private val hPath = Path()
    private val hStem = Path()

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
        // The design is authored on a 108x108 grid.
        val s = minOf(w, h) / 108f
        val ox = (w - 108f * s) / 2f
        val oy = (h - 108f * s) / 2f
        fun X(x: Float) = ox + x * s
        fun Y(y: Float) = oy + y * s

        bird.reset()
        bird.moveTo(X(30f), Y(42f))
        bird.cubicTo(X(24f), Y(40f), X(22f), Y(34f), X(26f), Y(29f))
        bird.cubicTo(X(30f), Y(24f), X(38f), Y(23f), X(43f), Y(27f))
        bird.cubicTo(X(47f), Y(30f), X(48f), Y(35f), X(46f), Y(39f))
        bird.cubicTo(X(45f), Y(42f), X(47f), Y(46f), X(51f), Y(49f))

        beak.reset()
        beak.moveTo(X(30f), Y(42f))
        beak.lineTo(X(20f), Y(38f))
        beak.lineTo(X(30f), Y(45f))

        hBar.reset()
        hBar.moveTo(X(40f), Y(38f))
        hBar.lineTo(X(52f), Y(44f))

        uPath.reset()
        uPath.moveTo(X(51f), Y(49f))
        uPath.cubicTo(X(54f), Y(54f), X(56f), Y(58f), X(56f), Y(62f))
        uPath.cubicTo(X(56f), Y(66f), X(52f), Y(68f), X(49f), Y(65f))
        uPath.cubicTo(X(46f), Y(62f), X(47f), Y(56f), X(50f), Y(52f))

        sPath.reset()
        sPath.moveTo(X(60f), Y(52f))
        sPath.cubicTo(X(64f), Y(50f), X(68f), Y(52f), X(67f), Y(56f))
        sPath.cubicTo(X(66f), Y(60f), X(62f), Y(62f), X(61f), Y(65f))
        sPath.cubicTo(X(60f), Y(68f), X(64f), Y(70f), X(68f), Y(68f))

        hPath.reset()
        hPath.moveTo(X(78f), Y(56f))
        hPath.cubicTo(X(80f), Y(52f), X(84f), Y(52f), X(85f), Y(56f))
        hPath.cubicTo(X(86f), Y(60f), X(86f), Y(64f), X(86f), Y(68f))

        hStem.reset()
        hStem.moveTo(X(78f), Y(44f))
        hStem.lineTo(X(78f), Y(68f))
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
        ring.strokeWidth = 3.5f * s
        ring.alpha = if (state == State.IDLE) (80 + (glow * 120).toInt()).coerceAtMost(200) else 255
        val r = minOf(w, h) * 0.44f
        c.drawCircle(w / 2f, h / 2f, r, ring)

        if (state == State.SCAN) {
            ring.color = accentColor
            ring.strokeWidth = 5f * s
            ring.alpha = 255
            val a = r
            c.drawArc(w / 2f - a, h / 2f - a, w / 2f + a, h / 2f + a, sweep, 110f, false, ring)
        }

        // The mark itself.
        stroke.color = accentColor
        stroke.alpha = if (state == State.IDLE) (150 + (glow * 105).toInt()).coerceAtMost(255) else 255
        stroke.strokeWidth = 4.5f * s
        c.drawPath(bird, stroke)
        c.drawPath(beak, stroke)
        c.drawPath(uPath, stroke)
        c.drawPath(sPath, stroke)
        c.drawPath(hPath, stroke)
        c.drawPath(hStem, stroke)

        stroke.strokeWidth = 3.6f * s
        c.drawPath(hBar, stroke)

        // Eye dot.
        dot.color = accentColor
        dot.alpha = stroke.alpha
        val ox = (w - 108f * s) / 2f
        val oy = (h - 108f * s) / 2f
        c.drawCircle(ox + 34f * s, oy + 32f * s, 2.2f * s, dot)
    }
}
