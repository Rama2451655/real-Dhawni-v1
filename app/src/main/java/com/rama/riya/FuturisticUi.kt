package com.rama.riya

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.PI

/** One selectable colour theme. All colours are plain RGB triples so the drawable can build its shaders from them. */
class AppTheme(
    val id: String, val label: String,
    val base: IntArray,            // 3 background gradient colours (top, middle, bottom) packed as Color ints
    val glow: Array<IntArray>,     // 4 drifting atmospheric/light colours r,g,b
    val wave: Array<IntArray>,     // 3 wave colours r,g,b
    val particle: IntArray,        // r,g,b
    val edge: IntArray,            // glass border r,g,b
    val accent: IntArray,          // 3 button gradient colours (Color ints)
    val swatch: IntArray           // 3 preview colours (Color ints)
) {
    val tint: Int get() = when (id) {
        "twilight" -> Color.rgb(56, 130, 224)
        "ocean" -> Color.rgb(37, 99, 235)
        "violet" -> Color.rgb(124, 92, 219)
        "sunset" -> Color.rgb(217, 119, 6)
        "forest" -> Color.rgb(22, 163, 74)
        "amoled" -> Color.rgb(148, 163, 184)
        else -> Color.rgb(56, 130, 224)
    }
    val hi: Int get() = when (id) {
        "twilight" -> Color.rgb(217, 138, 108)
        "ocean" -> Color.rgb(56, 189, 248)
        "violet" -> Color.rgb(192, 132, 252)
        "sunset" -> Color.rgb(244, 114, 94)
        "forest" -> Color.rgb(74, 222, 128)
        "amoled" -> Color.rgb(203, 213, 225)
        else -> Color.rgb(217, 138, 108)
    }
}

object Motion {
    fun apply(ctx: android.content.Context) {
        val p = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE)
        val saver = try { ctx.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode ?: false } catch (e: Exception) { false }
        var low = false
        if (p.getBoolean("low_batt_still", true)) {
            try {
                val i = ctx.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
                if (i != null) {
                    val lv = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                    val sc = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                    val st = i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                    val charging = st == android.os.BatteryManager.BATTERY_STATUS_CHARGING || st == android.os.BatteryManager.BATTERY_STATUS_FULL
                    low = lv >= 0 && sc > 0 && lv * 100 / sc <= 15 && !charging
                }
            } catch (e: Exception) { }
        }
        AuroraDrawable.animate = p.getBoolean("bg_anim", true) && !saver && !low
    }
}

/** Realistic atmospheric & twilight themes (Twilight Sky is default). */
object Themes {
    val all = listOf(
        AppTheme("twilight", "Twilight Sky",
            intArrayOf(Color.rgb(18, 36, 68), Color.rgb(42, 58, 104), Color.rgb(98, 72, 92)),
            arrayOf(intArrayOf(72, 128, 214), intArrayOf(218, 146, 114), intArrayOf(96, 84, 152), intArrayOf(252, 211, 138)),
            arrayOf(intArrayOf(68, 124, 206), intArrayOf(126, 106, 178), intArrayOf(212, 138, 110)),
            intArrayOf(255, 244, 214), intArrayOf(226, 232, 240),
            intArrayOf(Color.rgb(59, 130, 246), Color.rgb(37, 99, 235), Color.rgb(79, 70, 229)),
            intArrayOf(Color.rgb(24, 48, 88), Color.rgb(98, 72, 92), Color.rgb(224, 152, 118))),
        AppTheme("ocean", "Nordic Fjord",
            intArrayOf(Color.rgb(14, 33, 54), Color.rgb(24, 58, 86), Color.rgb(38, 82, 108)),
            arrayOf(intArrayOf(56, 150, 205), intArrayOf(110, 195, 190), intArrayOf(45, 105, 165), intArrayOf(225, 242, 254)),
            arrayOf(intArrayOf(56, 155, 205), intArrayOf(95, 185, 180), intArrayOf(45, 110, 165)),
            intArrayOf(224, 242, 254), intArrayOf(186, 230, 253),
            intArrayOf(Color.rgb(37, 99, 235), Color.rgb(29, 78, 216), Color.rgb(14, 116, 144)),
            intArrayOf(Color.rgb(14, 33, 54), Color.rgb(38, 82, 108), Color.rgb(125, 211, 252))),
        AppTheme("violet", "Evening Lavender",
            intArrayOf(Color.rgb(22, 16, 44), Color.rgb(45, 32, 78), Color.rgb(86, 54, 96)),
            arrayOf(intArrayOf(148, 110, 224), intArrayOf(216, 128, 164), intArrayOf(88, 76, 168), intArrayOf(245, 222, 179)),
            arrayOf(intArrayOf(142, 108, 214), intArrayOf(196, 122, 158), intArrayOf(86, 74, 158)),
            intArrayOf(248, 236, 255), intArrayOf(221, 214, 254),
            intArrayOf(Color.rgb(124, 92, 219), Color.rgb(99, 102, 241), Color.rgb(190, 92, 152)),
            intArrayOf(Color.rgb(22, 16, 44), Color.rgb(86, 54, 96), Color.rgb(216, 128, 164))),
        AppTheme("sunset", "Golden Hour",
            intArrayOf(Color.rgb(36, 22, 28), Color.rgb(78, 42, 36), Color.rgb(138, 76, 46)),
            arrayOf(intArrayOf(234, 132, 68), intArrayOf(214, 92, 88), intArrayOf(245, 176, 86), intArrayOf(254, 243, 199)),
            arrayOf(intArrayOf(224, 124, 64), intArrayOf(198, 88, 82), intArrayOf(238, 168, 82)),
            intArrayOf(254, 243, 199), intArrayOf(253, 211, 153),
            intArrayOf(Color.rgb(217, 119, 6), Color.rgb(194, 65, 12), Color.rgb(180, 83, 9)),
            intArrayOf(Color.rgb(36, 22, 28), Color.rgb(138, 76, 46), Color.rgb(245, 176, 86))),
        AppTheme("forest", "Mist Pine",
            intArrayOf(Color.rgb(12, 28, 24), Color.rgb(22, 52, 44), Color.rgb(38, 76, 62)),
            arrayOf(intArrayOf(58, 158, 118), intArrayOf(134, 186, 112), intArrayOf(34, 118, 106), intArrayOf(236, 253, 245)),
            arrayOf(intArrayOf(58, 158, 118), intArrayOf(42, 126, 112), intArrayOf(128, 178, 108)),
            intArrayOf(220, 252, 231), intArrayOf(167, 243, 208),
            intArrayOf(Color.rgb(22, 163, 74), Color.rgb(15, 118, 110), Color.rgb(63, 134, 54)),
            intArrayOf(Color.rgb(12, 28, 24), Color.rgb(38, 76, 62), Color.rgb(134, 186, 112))),
        AppTheme("amoled", "Obsidian Slate",
            intArrayOf(Color.rgb(10, 12, 18), Color.rgb(18, 22, 32), Color.rgb(26, 30, 42)),
            arrayOf(intArrayOf(90, 110, 145), intArrayOf(70, 85, 115), intArrayOf(115, 130, 160), intArrayOf(203, 213, 225)),
            arrayOf(intArrayOf(80, 96, 128), intArrayOf(60, 72, 98), intArrayOf(105, 120, 148)),
            intArrayOf(226, 232, 240), intArrayOf(148, 163, 184),
            intArrayOf(Color.rgb(51, 65, 85), Color.rgb(71, 85, 105), Color.rgb(100, 116, 139)),
            intArrayOf(Color.rgb(10, 12, 18), Color.rgb(26, 30, 42), Color.rgb(148, 163, 184)))
    )

    @Volatile var index = 0
    fun glow(alpha: Int): Int = Color.argb(alpha, current.edge[0], current.edge[1], current.edge[2])
    val current: AppTheme get() = all[index.coerceIn(0, all.size - 1)]

    fun load(ctx: android.content.Context) {
        val sp = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE)
        if (!sp.contains("realistic_theme_v1")) {
            sp.edit().putString("theme", "twilight").putBoolean("realistic_theme_v1", true).apply()
        }
        val id = sp.getString("theme", "twilight")
        index = all.indexOfFirst { it.id == id }.let { if (it < 0) 0 else it }
    }

    fun save(ctx: android.content.Context, i: Int) {
        index = i
        ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE).edit().putString("theme", all[i].id).apply()
    }
}

/**
 * Realistic atmospheric & twilight sky background:
 * natural sky gradient, soft drifting cloud/horizon light, subtle distant stars,
 * gentle mist waves, and floating dust motes.
 */
class AuroraDrawable(private val density: Float) : Drawable() {
    private val th = Themes.current
    companion object { @Volatile var animate = true }

    private class Glow(val shader: RadialGradient, val fx: Float, val fy: Float, val r: Float,
                       val ax: Float, val ay: Float, val sp: Float, val ph: Float, val alpha: Int)

    private var w = 0f
    private var h = 0f
    private var t = 5f
    private var t0 = 0L
    private var lastInv = 0L
    private var anim: android.animation.ValueAnimator? = null
    private var baseShader: LinearGradient? = null
    private var horizonGlow: RadialGradient? = null
    private var vignette: RadialGradient? = null
    private val waveShader = arrayOfNulls<LinearGradient>(3)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val screen = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
    private val path = Path()

    private fun unit(r: Int, g: Int, b: Int) = RadialGradient(0f, 0f, 1f,
        intArrayOf(Color.argb(210, r, g, b), Color.argb(85, r, g, b), Color.argb(0, r, g, b)), floatArrayOf(0f, 0.48f, 1f), Shader.TileMode.CLAMP)

    private val glows = listOf(
        Glow(unit(th.glow[0][0], th.glow[0][1], th.glow[0][2]), 0.20f, 0.16f, 0.90f, 0.08f, 0.04f, 0.14f, 0.0f, 105),
        Glow(unit(th.glow[1][0], th.glow[1][1], th.glow[1][2]), 0.85f, 0.42f, 0.82f, 0.07f, 0.05f, 0.12f, 2.1f, 90),
        Glow(unit(th.glow[2][0], th.glow[2][1], th.glow[2][2]), 0.35f, 0.78f, 0.90f, 0.08f, 0.04f, 0.15f, 4.0f, 85),
        Glow(unit(th.glow[3][0], th.glow[3][1], th.glow[3][2]), 0.72f, 0.24f, 0.38f, 0.10f, 0.05f, 0.19f, 1.2f, 65)
    )

    // Subtle upper-sky stars (natural and restrained)
    private val starRnd = java.util.Random(24L)
    private val starN = 36
    private val sx = FloatArray(starN) { starRnd.nextFloat() }
    private val sy = FloatArray(starN) { starRnd.nextFloat() * 0.52f }
    private val sr = FloatArray(starN) { (0.6f + starRnd.nextFloat() * 1.15f) * density }
    private val sph = FloatArray(starN) { starRnd.nextFloat() * 6.28f }
    private val ssp = FloatArray(starN) { 1.1f + starRnd.nextFloat() * 1.8f }

    // Soft floating motes
    private val rnd = java.util.Random(5L)
    private val partN = 26
    private val px = FloatArray(partN) { rnd.nextFloat() }
    private val pph = FloatArray(partN) { rnd.nextFloat() }
    private val psp = FloatArray(partN) { 0.010f + rnd.nextFloat() * 0.022f }
    private val pr = FloatArray(partN) { 0.8f + rnd.nextFloat() * 1.7f }
    private val psw = FloatArray(partN) { 5f + rnd.nextFloat() * 11f }

    override fun onBoundsChange(b: Rect) {
        w = b.width().toFloat()
        h = b.height().toFloat()
        if (w <= 0f || h <= 0f) { baseShader = null; horizonGlow = null; vignette = null; return }
        baseShader = LinearGradient(0f, 0f, 0f, h,
            th.base, floatArrayOf(0f, 0.56f, 1f), Shader.TileMode.CLAMP)
        horizonGlow = RadialGradient(w * 0.55f, h * 0.88f, max(w, h) * 0.65f,
            intArrayOf(Color.argb(95, th.glow[1][0], th.glow[1][1], th.glow[1][2]), Color.argb(0, th.glow[1][0], th.glow[1][1], th.glow[1][2])),
            floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
        vignette = RadialGradient(w * 0.5f, h * 0.45f, hypot(w.toDouble(), h.toDouble()).toFloat() * 0.68f,
            intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(95, 8, 12, 22)), floatArrayOf(0f, 0.60f, 1f), Shader.TileMode.CLAMP)
        val top = h * 0.62f
        val cols = th.wave
        for (i in 0..2) {
            val c = cols[i]
            waveShader[i] = LinearGradient(0f, top, 0f, h,
                intArrayOf(Color.argb(72 - i * 14, c[0], c[1], c[2]), Color.argb(8, c[0], c[1], c[2])), null, Shader.TileMode.CLAMP)
        }
    }

    override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
        val changed = super.setVisible(visible, restart)
        if (visible) startAnim() else stopAnim()
        return changed
    }

    private fun startAnim() {
        if (!animate || anim != null) return
        val a = android.animation.ValueAnimator.ofFloat(0f, 1f)
        a.duration = 1000L
        a.repeatCount = android.animation.ValueAnimator.INFINITE
        a.interpolator = android.view.animation.LinearInterpolator()
        t0 = android.os.SystemClock.uptimeMillis() - (t * 1000f).toLong()
        a.addUpdateListener {
            if (!animate) { stopAnim(); invalidateSelf() }
            else {
                val now = android.os.SystemClock.uptimeMillis()
                if (now - lastInv >= 36L) { lastInv = now; t = (now - t0) / 1000f; invalidateSelf() }
            }
        }
        anim = a
        a.start()
    }

    private fun stopAnim() { anim?.cancel(); anim = null }

    override fun draw(canvas: Canvas) {
        if (w <= 0f || h <= 0f) return
        val tt = t
        // 1) Realistic sky gradient
        paint.xfermode = null
        paint.shader = baseShader
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)

        // 2) Subtle upper-sky stars
        starPaint.shader = null
        starPaint.color = Color.rgb(th.particle[0], th.particle[1], th.particle[2])
        for (i in 0 until starN) {
            val tw = 0.5f + 0.5f * sin((tt * ssp[i] + sph[i]).toDouble()).toFloat()
            val alpha = (35 + 115 * tw).toInt().coerceIn(0, 255)
            starPaint.alpha = alpha
            canvas.drawCircle(sx[i] * w, sy[i] * h, sr[i], starPaint)
        }

        // 3) Soft atmospheric cloud/horizon light
        paint.xfermode = screen
        val big = max(w, h)
        for (g in glows) {
            val cx = w * (g.fx + g.ax * sin((tt * g.sp + g.ph).toDouble()).toFloat())
            val cy = h * (g.fy + g.ay * cos((tt * g.sp * 0.9f + g.ph).toDouble()).toFloat())
            val r = g.r * big
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(r, r)
            paint.shader = g.shader
            paint.alpha = g.alpha
            canvas.drawCircle(0f, 0f, 1f, paint)
            canvas.restore()
        }
        if (horizonGlow != null) {
            paint.shader = horizonGlow
            paint.alpha = 180
            canvas.drawRect(0f, h * 0.45f, w, h, paint)
        }

        // 4) Gentle mist/wave layers
        for (i in 0..2) {
            val baseY = h * (0.74f + 0.06f * i)
            val amp = h * (0.018f + 0.006f * i)
            val k = (2.0 * PI / (w * (1.00f - 0.16f * i))).toFloat()
            val sp = 0.42f + 0.18f * i
            val ph = i * 1.7f
            path.reset()
            path.moveTo(0f, h)
            var x = 0f
            val step = max(10f, w / 32f)
            while (x <= w + step) {
                val y = baseY + amp * sin((k * x + tt * sp + ph).toDouble()).toFloat() +
                    amp * 0.45f * sin((k * 1.8f * x - tt * sp * 0.65f).toDouble()).toFloat()
                path.lineTo(x, y)
                x += step
            }
            path.lineTo(w + step, h)
            path.close()
            paint.shader = waveShader[i]
            paint.alpha = 255
            canvas.drawPath(path, paint)
        }

        // 5) Soft floating dust motes
        paint.shader = null
        for (i in 0 until partN) {
            val f = (tt * psp[i] + pph[i]) % 1f
            val y = h * (1.04f - 1.08f * f)
            val x = px[i] * w + sin((tt * 0.5f + pph[i] * 6.28f).toDouble()).toFloat() * psw[i] * density
            val fade = sin((f * PI)).toFloat()
            paint.color = Color.argb((115 * fade).toInt().coerceIn(0, 255), th.particle[0], th.particle[1], th.particle[2])
            canvas.drawCircle(x, y, pr[i] * density, paint)
        }

        // 6) Natural vignette
        paint.xfermode = null
        paint.shader = vignette
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}

/** Realistic frosted glass & polished button surfaces. */
object Fx {
    val cyan: Int get() = Color.rgb(125, 211, 252)

    fun glass(radius: Float, density: Float): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.argb(82, 255, 255, 255), Color.argb(34, 241, 245, 249))
        ).apply {
            cornerRadius = radius
            setStroke(maxOf(1, (density * 1.2f).toInt()), Color.argb(115, Themes.current.edge[0], Themes.current.edge[1], Themes.current.edge[2]))
        }

    fun inset(radius: Float): GradientDrawable = GradientDrawable().apply {
        setColor(Color.argb(58, 255, 255, 255))
        cornerRadius = radius
        setStroke(1, Color.argb(65, 255, 255, 255))
    }

    fun accent(radius: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            Themes.current.accent).apply {
            cornerRadius = radius
            setStroke(1, Color.argb(120, 255, 255, 255))
        }
}

object Boot { @Volatile var shown = false }

/**
 * Realistic metallic-blue acoustic orb button matching the crystal wave aesthetic.
 */
class NeonMicView(ctx: android.content.Context) : android.view.View(ctx) {
    @Volatile var mode = "stopped"
        set(v) { if (field != v) { field = v; if (v == "stopped") stopLoop() else startLoop(); invalidate() } }

    private val d = resources.displayMetrics.density
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.8f * d }
    private val disk = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val icon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f * d; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val wavePath = Path()
    private var diskGrad: RadialGradient? = null
    private var sweep: SweepGradient? = null
    private var haze: RadialGradient? = null
    private var angle = 0f
    private var pulseT = 0f
    private var last = 0L
    private var looping = false
    private val frame = object : Runnable {
        override fun run() {
            if (!looping) return
            val now = System.nanoTime()
            if (last != 0L) {
                val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                val spd = when (mode) { "listening" -> 125f; "thinking" -> 85f; "speaking" -> 70f; else -> 24f }
                angle = (angle + dt * spd) % 360f
                pulseT += dt * (if (mode == "listening") 3.8f else 1.8f)
            }
            last = now
            invalidate()
            postOnAnimation(this)
        }
    }

    private fun startLoop() { if (looping || windowVisibility != VISIBLE || !isAttachedToWindow) return; looping = true; last = 0L; postOnAnimation(frame) }
    private fun stopLoop() { looping = false; removeCallbacks(frame) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (mode != "stopped") startLoop() }
    override fun onDetachedFromWindow() { stopLoop(); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) { if (mode != "stopped") startLoop() } else stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val cx = w / 2f; val cy = h / 2f; val rad = minOf(w, h) / 2f
        val acc = Themes.current.accent
        sweep = SweepGradient(cx, cy, intArrayOf(acc[0], acc[1], Color.rgb(253, 230, 138), acc[2], acc[0]), null)
        haze = RadialGradient(cx, cy, rad,
            intArrayOf(Color.argb(120, 96, 165, 250), Color.argb(0, 96, 165, 250)), null, Shader.TileMode.CLAMP)
        diskGrad = RadialGradient(cx, cy - rad * 0.25f, rad * 0.95f,
            intArrayOf(Color.rgb(96, 165, 250), Color.rgb(37, 99, 235), Color.rgb(23, 37, 84)),
            floatArrayOf(0f, 0.62f, 1f), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val pulse = if (mode == "stopped") 0f else (sin(pulseT.toDouble()).toFloat() * 1.8f * d)
        val r = minOf(w, h) / 2f - 8f * d + pulse * 0.35f
        val on = mode != "stopped"
        if (on) { glow.shader = haze; canvas.drawCircle(cx, cy, minOf(w, h) / 2f, glow) }
        disk.shader = if (on) diskGrad else null
        if (!on) disk.color = Color.argb(180, 30, 41, 59)
        canvas.drawCircle(cx, cy, r, disk)

        if (on) {
            ring.shader = sweep
            canvas.save(); canvas.rotate(angle, cx, cy); canvas.drawCircle(cx, cy, r, ring); canvas.restore()
        } else {
            ring.shader = null; ring.color = Color.argb(120, 148, 163, 184)
            canvas.drawCircle(cx, cy, r, ring)
        }

        // Acoustic wave line inside button
        icon.color = if (on) Color.WHITE else Color.rgb(148, 163, 184)
        val u = r / 10f
        wavePath.reset()
        val amp = if (mode == "listening") (2.4f + 2.2f * sin(pulseT.toDouble()).toFloat()) * u else 2.2f * u
        wavePath.moveTo(cx - 5.2f * u, cy)
        wavePath.cubicTo(cx - 3.2f * u, cy - amp, cx - 1.5f * u, cy + amp, cx, cy)
        wavePath.cubicTo(cx + 1.5f * u, cy - amp, cx + 3.2f * u, cy + amp, cx + 5.2f * u, cy)
        canvas.drawPath(wavePath, icon)
    }
}


/**
 * Faceted crystal sphere with a golden-rimmed blue acoustic wave inside, matching the Twilight Sky hero design.
 */
class CrystalOrbView(ctx: android.content.Context) : android.view.View(ctx) {
    @Volatile var mode = "idle"
        set(v) { if (field != v) { field = v; invalidate() } }

    private val d = resources.displayMetrics.density
    private val spherePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.6f * d }
    private val facetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val goldWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 6.2f * d; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        color = Color.rgb(253, 230, 138)
    }
    private val blueWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3.6f * d; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val facetPath = Path()
    private val wavePath = Path()
    private var sphereGrad: RadialGradient? = null
    private var rimGrad: LinearGradient? = null
    private var waveGrad: LinearGradient? = null
    private var hazeGrad: RadialGradient? = null
    private var t = 0f
    private var lvl = 0f
    private var last = 0L
    private var running = false

    private val frame = object : Runnable {
        override fun run() {
            if (!running) return
            val now = System.nanoTime()
            val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
            last = now
            t += dt
            val raw = RiyaService.level
            lvl += (raw - lvl) * minOf(1f, dt * 15f)
            invalidate()
            postOnAnimation(this)
        }
    }

    private fun start() { if (running || windowVisibility != VISIBLE || !isAttachedToWindow) return; running = true; last = 0L; postOnAnimation(frame) }
    private fun stop() { running = false; removeCallbacks(frame) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); start() }
    override fun onDetachedFromWindow() { stop(); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) { super.onWindowVisibilityChanged(visibility); if (visibility == VISIBLE) start() else stop() }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val cx = w / 2f; val cy = h / 2f; val r = minOf(w, h) * 0.40f
        hazeGrad = RadialGradient(cx, cy, minOf(w, h) * 0.50f,
            intArrayOf(Color.argb(135, 224, 242, 254), Color.argb(55, 147, 197, 253), Color.argb(0, 147, 197, 253)),
            floatArrayOf(0.45f, 0.78f, 1f), Shader.TileMode.CLAMP)
        sphereGrad = RadialGradient(cx - r * 0.25f, cy - r * 0.28f, r * 1.25f,
            intArrayOf(Color.argb(245, 248, 250, 252), Color.argb(220, 203, 213, 225), Color.argb(195, 148, 163, 184), Color.argb(220, 71, 85, 105)),
            floatArrayOf(0f, 0.48f, 0.82f, 1f), Shader.TileMode.CLAMP)
        rimGrad = LinearGradient(cx - r, cy - r, cx + r, cy + r,
            intArrayOf(Color.WHITE, Color.argb(170, 186, 230, 253), Color.argb(120, 253, 230, 138)), null, Shader.TileMode.CLAMP)
        waveGrad = LinearGradient(cx - r, cy, cx + r, cy,
            intArrayOf(Color.rgb(56, 189, 248), Color.rgb(37, 99, 235), Color.rgb(99, 102, 241)), null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val cx = w / 2f; val cy = h / 2f
        val breath = sin((t * 1.8f).toDouble()).toFloat() * 1.6f * d
        val r = minOf(w, h) * 0.39f + breath

        // Soft outer atmospheric halo
        glowPaint.shader = hazeGrad
        canvas.drawCircle(cx, cy, minOf(w, h) * 0.50f, glowPaint)

        // Crystal sphere body
        spherePaint.shader = sphereGrad
        canvas.drawCircle(cx, cy, r, spherePaint)

        // Faceted crystal planes (clipped to sphere)
        canvas.save()
        facetPath.reset()
        facetPath.addCircle(cx, cy, r, Path.Direction.CW)
        canvas.clipPath(facetPath)

        facetPaint.color = Color.argb(68, 255, 255, 255)
        facetPath.reset()
        facetPath.moveTo(cx, cy - r); facetPath.lineTo(cx + r * 0.55f, cy - r * 0.35f)
        facetPath.lineTo(cx, cy); facetPath.lineTo(cx - r * 0.55f, cy - r * 0.35f); facetPath.close()
        canvas.drawPath(facetPath, facetPaint)

        facetPaint.color = Color.argb(46, 125, 211, 252)
        facetPath.reset()
        facetPath.moveTo(cx - r, cy); facetPath.lineTo(cx - r * 0.45f, cy - r * 0.55f)
        facetPath.lineTo(cx, cy); facetPath.lineTo(cx - r * 0.45f, cy + r * 0.55f); facetPath.close()
        canvas.drawPath(facetPath, facetPaint)

        facetPaint.color = Color.argb(52, 253, 230, 138)
        facetPath.reset()
        facetPath.moveTo(cx, cy); facetPath.lineTo(cx + r, cy)
        facetPath.lineTo(cx + r * 0.48f, cy + r * 0.72f); facetPath.close()
        canvas.drawPath(facetPath, facetPaint)
        canvas.restore()

        // Outer glass rim
        rimPaint.shader = rimGrad
        canvas.drawCircle(cx, cy, r, rimPaint)

        // Sculpted golden-rimmed blue acoustic wave across the crystal
        val baseAmp = when (mode) {
            "listening" -> r * (0.28f + 0.34f * lvl)
            "speaking" -> r * (0.34f + 0.14f * sin((t * 4.2f).toDouble()).toFloat())
            "thinking" -> r * (0.24f + 0.08f * sin((t * 5.0f).toDouble()).toFloat())
            else -> r * (0.26f + 0.04f * sin((t * 2.1f).toDouble()).toFloat())
        }
        val phaseShift = sin((t * 2.6f).toDouble()).toFloat() * r * 0.08f
        wavePath.reset()
        wavePath.moveTo(cx - r * 0.82f, cy + r * 0.08f)
        wavePath.cubicTo(
            cx - r * 0.52f, cy - baseAmp * 1.45f + phaseShift,
            cx - r * 0.24f, cy - baseAmp * 1.25f - phaseShift,
            cx, cy
        )
        wavePath.cubicTo(
            cx + r * 0.24f, cy + baseAmp * 1.25f + phaseShift,
            cx + r * 0.52f, cy + baseAmp * 1.45f - phaseShift,
            cx + r * 0.82f, cy - r * 0.08f
        )
        canvas.drawPath(wavePath, goldWavePaint)
        blueWavePaint.shader = waveGrad
        canvas.drawPath(wavePath, blueWavePaint)
    }
}
