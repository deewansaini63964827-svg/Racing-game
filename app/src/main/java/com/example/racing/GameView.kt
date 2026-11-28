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
    @Volatile private var running = false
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
            val w = canvas.width.toFloat()
            val h = canvas.height.toFloat()

            canvas.drawColor(Color.rgb(135, 206, 235))

            paint.color = Color.rgb(90, 90, 90)
            canvas.drawRect(0f, h * 0.5f, w, h, paint)

            paint.color = Color.rgb(30, 30, 30)
            canvas.drawRect(0f, h * 0.75f, w, h, paint)

            paint.color = Color.DKGRAY
            val cx = w / 2f
            canvas.drawRect(cx - 80f, h * 0.82f, cx + 80f, h * 0.92f, paint)

            paint.color = Color.WHITE
            paint.textSize = 48f
            canvas.drawText("Speed: ${car.speed.toInt()}", 40f, h * 0.7f, paint)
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

        if (event.actionMasked != MotionEvent.ACTION_UP) {
            for (i in 0 until event.pointerCount) {
                val x = event.getX(i)
                val y = event.getY(i)
                if (y < h * 0.5f) {
                    car.accelerating = true
                } else if (y > h * 0.7f) {
                    if (x < w / 2f) car.steerLeft = true else car.steerRight = true
                }
            }
        }
        return true
    }
}
