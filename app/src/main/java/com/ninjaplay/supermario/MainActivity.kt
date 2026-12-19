package com.ninjaplay.supermario

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        setContentView(CoinRushView(this) { askToExit() })
    }
    private fun askToExit() {
        AlertDialog.Builder(this).setTitle("خروج از بازی")
            .setMessage("مطمئنی می‌خواهی از بازی خارج شوی؟")
            .setNegativeButton("ادامه بازی", null)
            .setPositiveButton("خروج") { _, _ -> finish() }.show()
    }
    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() { askToExit() }
}

private data class Coin(var x: Float, var y: Float, val radius: Float, val drift: Float)

private class CoinRushView(context: Context, private val exitAction: () -> Unit) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val coins = mutableListOf<Coin>()
    private var playerX = 0f
    private var targetX = 0f
    private var score = 0
    private var level = 1
    private var frame = 0
    private var playerY = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        playerX = w / 2f
        targetX = playerX
        playerY = h * .81f
    }
    private fun fill(c: Int) { p.color = c; p.style = Paint.Style.FILL; p.shader = null }
    private fun label(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int, align: Paint.Align = Paint.Align.LEFT) {
        p.color = col; p.textSize = size; p.textAlign = align
        p.typeface = Typeface.create("sans-serif", Typeface.BOLD); c.drawText(s, x, y, p)
    }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        drawBackground(c, w, h)
        update(w, h)
        coins.forEach { coin ->
            fill(Color.rgb(160, 95, 10)); c.drawCircle(coin.x, coin.y, coin.radius + 3, p)
            fill(Color.rgb(255, 202, 34)); c.drawCircle(coin.x, coin.y, coin.radius, p)
            fill(Color.rgb(255, 240, 145)); c.drawOval(coin.x-coin.radius*.5f, coin.y-coin.radius*.6f, coin.x-coin.radius*.12f, coin.y+coin.radius*.45f, p)
        }
        drawMario(c)
        drawHud(c, w, h)
        postInvalidateDelayed(16)
    }
    private fun drawBackground(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, Color.rgb(32,145,232), Color.rgb(177,231,255), Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,w,h,p); p.shader = null
        fill(Color.rgb(255,229,119)); c.drawCircle(w*.82f,h*.17f,37f,p)
        for (i in 0..2) {
            val x=w*(.12f+i*.38f); val y=h*(.27f+(i%2)*.07f)
            fill(Color.WHITE); c.drawCircle(x,y,21f,p); c.drawCircle(x+24,y-8,27f,p); c.drawCircle(x+49,y,20f,p)
            c.drawRoundRect(x-4,y,x+53,y+17,10f,10f,p)
        }
        fill(Color.rgb(58,184,111)); c.drawOval(-w*.2f,h*.59f,w*.56f,h*.93f,p)
        fill(Color.rgb(36,155,94)); c.drawOval(w*.38f,h*.58f,w*1.16f,h*.94f,p)
        for (i in 0..5) {
            val x=i*w/5.5f; val y=h*(.43f+(i%2)*.04f)
            fill(Color.rgb(193,124,65)); c.drawRoundRect(x,y,x+34,y+34,5f,5f,p)
            fill(Color.rgb(245,190,108)); c.drawRect(x+4,y+4,x+30,y+9,p)
        }
        fill(Color.rgb(55,184,76)); c.drawRect(0f,h*.90f,w,h*.925f,p)
        fill(Color.rgb(125,77,43)); c.drawRect(0f,h*.925f,w,h,p)
        for (i in 0..(w/42).toInt()) { fill(Color.rgb(158,101,57)); c.drawRect(i*42f,h*.95f,i*42f+2,h,p) }
    }
    private fun update(w: Float, h: Float) {
        frame++; playerX += (targetX-playerX)*.30f
        if (frame % maxOf(18,54-level*2)==0) {
            val r=Random.nextInt(13,19).toFloat()
            coins.add(Coin(Random.nextFloat()*(w-2*r)+r,-r,r,Random.nextFloat()*1.2f-.6f))
        }
        val it=coins.iterator()
        while(it.hasNext()) {
            val coin=it.next(); coin.y += 3.2f+level*.72f; coin.x += coin.drift
            if(abs(coin.x-playerX)<38f && abs(coin.y-playerY)<48f) { score++; it.remove() }
            else if(coin.y>h+30) it.remove()
        }
        level=score/10+1
    }
    private fun drawMario(c: Canvas) {
        val x=playerX; val y=playerY
        fill(0x55000000); c.drawOval(x-28,y+28,x+28,y+39,p)
        fill(Color.rgb(91,48,28)); c.drawRoundRect(x-28,y+18,x-3,y+34,6f,6f,p); c.drawRoundRect(x+4,y+18,x+29,y+34,6f,6f,p)
        fill(Color.rgb(30,86,213)); c.drawRoundRect(x-24,y-14,x+24,y+25,9f,9f,p)
        fill(Color.rgb(255,211,65)); c.drawCircle(x-13,y-7,3f,p); c.drawCircle(x+13,y-7,3f,p)
        fill(Color.rgb(255,190,133)); c.drawRoundRect(x-21,y-48,x+21,y-8,12f,12f,p)
        fill(Color.rgb(94,48,25)); c.drawRoundRect(x-20,y-51,x+20,y-39,7f,7f,p); c.drawRoundRect(x-17,y-20,x+17,y-12,5f,5f,p)
        fill(Color.rgb(211,35,43)); c.drawRoundRect(x-25,y-61,x+25,y-43,8f,8f,p); c.drawRoundRect(x-29,y-48,x+29,y-42,4f,4f,p)
        fill(Color.WHITE); c.drawCircle(x,y-52,7f,p); label(c,"M",x,y-49,8f,Color.RED,Paint.Align.CENTER)
        fill(Color.BLACK); c.drawCircle(x-8,y-29,2.5f,p); c.drawCircle(x+8,y-29,2.5f,p)
    }
    private fun drawHud(c: Canvas, w: Float, h: Float) {
        fill(0xCC102B52.toInt()); c.drawRoundRect(14f,14f,w-14f,82f,20f,20f,p)
        label(c,"COINS  $score",30f,43f,20f,Color.WHITE)
        label(c,"LEVEL  $level",30f,68f,15f,Color.rgb(255,216,75))
        fill(Color.rgb(220,49,56)); c.drawRoundRect(w-105,23f,w-27,65f,14f,14f,p)
        label(c,"خروج",w-66,51f,17f,Color.WHITE,Paint.Align.CENTER)
        label(c,"برای حرکت، سمت چپ یا راست صفحه را لمس کن",w/2,h*.88f,13f,Color.WHITE,Paint.Align.CENTER)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if(e.action==MotionEvent.ACTION_DOWN || e.action==MotionEvent.ACTION_MOVE) {
            if(e.action==MotionEvent.ACTION_DOWN && e.y<90f && e.x>width-125f) { exitAction(); return true }
            targetX=e.x.coerceIn(34f,width-34f); return true
        }
        return true
    }
}
