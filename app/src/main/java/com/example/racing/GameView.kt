package com.example.racing

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private val car = Car()
    private val paint = Paint()
    private var thread: Thread? = null
    private var running = false
    private var lastTime = 0L

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        resume()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pause()
    }

    fun resume() {
        if (running) return
        running = true
        lastTime = System.nanoTime()
        thread = Thread(this).also { it.start() }
    }

    fun pause() {
        running = false
        thread?.join()
        thread = null
    }

    override fun run() {
        while (running) {
            val now = System.nanoTime()
            val dt = (now - lastTime) / 1_000_000_000f
            lastTime = now

            car.update(dt)
            draw()
        }
    }

    private fun draw() {
        val canvas: Canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawColor(Color.rgb(135, 206, 235))

            // सड़क (ज़मीन और डामर)
            paint.color = Color.rgb(90, 90, 90)
            canvas.drawRect(0f, canvas.height * 0.5f, canvas.width.toFloat(), canvas.height.toFloat(), paint)

            // डैशबोर्ड
            paint.color = Color.rgb(30, 30, 30)
            canvas.drawRect(0f, canvas.height * 0.75f, canvas.width.toFloat(), canvas.height.toFloat(), paint)

            // स्टीयरिंग का सादा आयत
            paint.color = Color.DKGRAY
            val cx = canvas.width / 2f
            canvas.drawRect(cx - 80f, canvas.height * 0.82f, cx + 80f, canvas.height * 0.92f, paint)

            // स्पीड दिखाने के लिए सादा टेक्स्ट
            paint.color = Color.WHITE
            paint.textSize = 48f
            canvas.drawText("Speed: ${car.speed.toInt()}", 40f, canvas.height * 0.7f, paint)
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val w = width.toFloat()
        val h = height.toFloat()
        car.accelerating = false
        car.braking = false
        car.steerLeft = false
        car.steerRight = false

        for (i in 0 until event.pointerCount) {
            val x = event.getX(i)
            val y = event.getY(i)
            if (event.actionMasked == MotionEvent.ACTION_UP) continue

            if (y < h * 0.5f) {
                // ऊपरी आधा: एक्सेलरेशन (बाएँ/दाएँ से फ़र्क नहीं)
                car.accelerating = true
            } else if (y > h * 0.7f) {
                // निचला हिस्सा: बाएँ आधे पर स्टीयरिंग बाएँ, दाएँ आधे पर दाएँ
                if (x < w / 2f) car.steerLeft = true else car.steerRight = true
            }
        }
        return true
    }
}
