package com.example.safestride_ai.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class LoginCanvasView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val circles = mutableListOf<Circle>()

    private val colors = listOf(
        Color.argb(100, 173, 216, 230), // Light Blue
        Color.argb(100, 144, 238, 144), // Light Green
        Color.argb(100, 255, 255, 224), // Light Yellow
        Color.argb(100, 255, 182, 193)  // Light Pink
    )

    init {
        for (i in 0..20) {
            circles.add(createCircle())
        }
    }

    private fun createCircle(): Circle {
        return Circle(
            x = Random.nextFloat() * 2000,
            y = Random.nextFloat() * 2000,
            radius = Random.nextFloat() * 100 + 50,
            color = colors.random(),
            dx = Random.nextFloat() * 2 - 1,
            dy = Random.nextFloat() * 2 - 1
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Removed hardcoded WHITE background to let the gradient shine through
        circles.forEach { circle ->
            paint.color = circle.color
            canvas.drawCircle(circle.x, circle.y, circle.radius, paint)
            circle.update()
        }
        invalidate()
    }

    private data class Circle(
        var x: Float,
        var y: Float,
        val radius: Float,
        val color: Int,
        var dx: Float,
        var dy: Float
    ) {
        fun update() {
            x += dx
            y += dy

            if (x < 0 || x > 2000) dx = -dx
            if (y < 0 || y > 2000) dy = -dy
        }
    }
}

