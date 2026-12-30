package com.rotex.carromaim

import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

class AimOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var aimView: AimView? = null
    private var angle = -35f
    private var lineLength = 150f
    private var params: WindowManager.LayoutParams? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
    }

    private fun showOverlay() {
        if (panel != null) return

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            background = GradientDrawable().apply {
                setColor(Color.argb(220, 25, 30, 42))
                cornerRadius = 18f
                setStroke(2, Color.CYAN)
            }
        }
        val header = TextView(this).apply {
            text = "AIM GUIDE  •  drag panel to move"
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 8)
        }
        val guide = AimView()
        aimView = guide

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        fun control(label: String, action: () -> Unit) {
            controls.addView(Button(this).apply {
                text = label
                textSize = 11f
                setPadding(2, 0, 2, 0)
                setOnClickListener { action(); guide.invalidate() }
            }, LinearLayout.LayoutParams(0, 42, 1f))
        }
        control("↶") { angle -= 5f }
        control("↷") { angle += 5f }
        control("−") { lineLength = (lineLength - 15f).coerceAtLeast(40f) }
        control("+") { lineLength = (lineLength + 15f).coerceAtMost(260f) }
        control("×") { stopSelf() }

        root.addView(header)
        root.addView(guide, LinearLayout.LayoutParams(250, 190))
        root.addView(controls)

        val overlayType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 180
        }
        params = layoutParams
        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = layoutParams.x
                        startY = layoutParams.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        layoutParams.x = startX + (event.rawX - touchX).toInt()
                        layoutParams.y = startY + (event.rawY - touchY).toInt()
                        windowManager.updateViewLayout(root, layoutParams)
                        return true
                    }
                }
                return true
            }
        })
        panel = root
        windowManager.addView(root, layoutParams)
    }

    private inner class AimView : View(this@AimOverlayService) {
        private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.CYAN
            strokeWidth = 5f
            style = Paint.Style.STROKE
        }
        private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radians = Math.toRadians(angle.toDouble())
            val ex = cx + cos(radians).toFloat() * lineLength
            val ey = cy + sin(radians).toFloat() * lineLength
            canvas.drawLine(cx, cy, ex, ey, linePaint)
            canvas.drawCircle(cx, cy, 7f, dotPaint)
            canvas.drawCircle(ex, ey, 6f, linePaint)
        }
    }

    override fun onDestroy() {
        panel?.let {
            try { windowManager.removeView(it) } catch (_: Exception) { }
        }
        panel = null
        aimView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
