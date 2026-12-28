package com.example.apexaimlab

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

class PoolTableView(context: Context) : View(context) {
    // Aim Guide is intentionally simulated as OFF; these independent overlay toggles stay enabled.
    var showCueLine = true
    var showObjectLine = true

    private val rail = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(92, 49, 28) }
    private val felt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(20, 105, 70) }
    private val pocket = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(5, 9, 10) }
    private val whiteLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; strokeWidth = 4f; style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(13f, 8f), 0f)
    }
    private val orangeLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 166, 45); strokeWidth = 4.5f; style = Paint.Style.STROKE
    }
    private val cuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 190, 45) }
    private val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK; textSize = 18f; textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val cue = PointF(.25f, .55f)
    private val target = PointF(.66f, .42f)
    private val aim = PointF(.95f, .40f)
    private var drag = 0
    private var l = 0f; private var t = 0f; private var r = 0f; private var b = 0f
    private var ballRadius = 18f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val pad = min(w, h) * .09f
        l = pad; t = pad * .62f; r = w - pad; b = h - pad * .62f
        ballRadius = min(w, h) * .027f

        canvas.drawRoundRect(l - 17, t - 17, r + 17, b + 17, 25f, 25f, rail)
        canvas.drawRoundRect(l, t, r, b, 18f, 18f, felt)

        val pocketRadius = ballRadius * 1.45f
        listOf(PointF(l,t), PointF((l+r)/2,t), PointF(r,t),
               PointF(l,b), PointF((l+r)/2,b), PointF(r,b)).forEach {
            canvas.drawCircle(it.x, it.y, pocketRadius, pocket)
        }

        val cx = l + cue.x * (r-l); val cy = t + cue.y * (b-t)
        val tx = l + target.x * (r-l); val ty = t + target.y * (b-t)
        val dx = aim.x - cue.x; val dy = aim.y - cue.y
        val mag = hypot(dx, dy).coerceAtLeast(.0001f)
        val ux = dx / mag; val uy = dy / mag

        // Project target centre onto cue direction; collision occurs within two ball radii.
        val px = tx - cx; val py = ty - cy
        val along = px * ux + py * uy
        val perpendicular = abs(px * uy - py * ux)
        val collision = along > 0f && perpendicular < ballRadius * 2.0f
        val hitX = cx + ux * along
        val hitY = cy + uy * along
        val rayLength = min(w, h) * .42f

        if (showCueLine) {
            if (collision) {
                canvas.drawLine(cx, cy, hitX, hitY, whiteLine)
                // Approximate cue-ball post-impact tangent component.
                val nx = (tx - hitX); val ny = (ty - hitY)
                val nl = hypot(nx, ny).coerceAtLeast(1f)
                val dot = ux * (nx/nl) + uy * (ny/nl)
                val rx = ux - dot * (nx/nl)
                val ry = uy - dot * (ny/nl)
                val rl = hypot(rx, ry)
                if (rl > .04f) canvas.drawLine(hitX, hitY, hitX + rx/rl*rayLength*.65f,
                    hitY + ry/rl*rayLength*.65f, whiteLine)
            } else {
                canvas.drawLine(cx, cy, cx + ux*rayLength, cy + uy*rayLength, whiteLine)
            }
        }

        if (showObjectLine && collision) {
            val nx = tx - hitX; val ny = ty - hitY
            val nl = hypot(nx, ny).coerceAtLeast(1f)
            canvas.drawLine(tx, ty, tx + nx/nl*rayLength, ty + ny/nl*rayLength, orangeLine)
        }

        // Aim direction handle.
        val ax = l + aim.x*(r-l); val ay = t + aim.y*(b-t)
        val handle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(255, 120, 65); style = Paint.Style.STROKE; strokeWidth = 3f
        }
        canvas.drawCircle(ax, ay, ballRadius*.65f, handle)
        canvas.drawLine(ax-ballRadius*.45f, ay, ax+ballRadius*.45f, ay, handle)
        canvas.drawLine(ax, ay-ballRadius*.45f, ax, ay+ballRadius*.45f, handle)

        canvas.drawCircle(cx, cy, ballRadius, cuePaint)
        canvas.drawCircle(tx, ty, ballRadius, targetPaint)
        canvas.drawCircle(tx, ty, ballRadius*.42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawText("1", tx, ty + numberPaint.textSize*.34f, numberPaint)

        val info = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 13f }
        canvas.drawText("AIM GUIDE: OFF  •  DEMO OVERLAY: ON", l+8, t+24, info)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x; val y = event.y
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val cx = l + cue.x*(r-l); val cy = t + cue.y*(b-t)
                val tx = l + target.x*(r-l); val ty = t + target.y*(b-t)
                val ax = l + aim.x*(r-l); val ay = t + aim.y*(b-t)
                drag = when {
                    hypot(x-cx, y-cy) < ballRadius*2.5f -> 1
                    hypot(x-tx, y-ty) < ballRadius*2.5f -> 2
                    hypot(x-ax, y-ay) < ballRadius*2.5f -> 3
                    else -> 3
                }
                updatePoint(x, y)
                return true
            }
            MotionEvent.ACTION_MOVE -> { updatePoint(x, y); return true }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { drag = 0; return true }
        }
        return true
    }

    private fun updatePoint(x: Float, y: Float) {
        if (r <= l || b <= t) return
        val nx = ((x-l)/(r-l)).coerceIn(.04f, .96f)
        val ny = ((y-t)/(b-t)).coerceIn(.06f, .94f)
        when (drag) {
            1 -> { cue.x=nx; cue.y=ny }
            2 -> { target.x=nx; target.y=ny }
            else -> { aim.x=nx; aim.y=ny }
        }
        invalidate()
    }
}
