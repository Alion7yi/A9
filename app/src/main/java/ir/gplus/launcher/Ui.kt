    return null
}

private class LoopView(ctx: Context, private val resId: Int) : TextureView(ctx), TextureView.SurfaceTextureListener {
    private var mp: MediaPlayer? = null
    private var surface: Surface? = null
    private var wantPlay = true

    init { surfaceTextureListener = this }

    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
        runCatching {
            val f = File(context.cacheDir, "loop.mp4")
            val upd = context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
            if (!f.exists() || f.lastModified() < upd) {
                resources.openRawResource(resId).use { i -> f.outputStream().use { o -> i.copyTo(o) } }
            }
            val sf = Surface(st)
            surface = sf
            mp = MediaPlayer().apply {
                setDataSource(f.absolutePath)
                setSurface(sf)
                isLooping = true
                setVolume(0f, 0f)
                runCatching { setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING) }
                setOnPreparedListener { p ->
                    runCatching { p.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING) }
                    if (wantPlay) p.start()
                }
                setOnErrorListener { _, _, _ -> true }
                prepareAsync()
            }
        }
    }

    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
    override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
        runCatching { mp?.release() }
        mp = null
        runCatching { surface?.release() }
        surface = null
        return true
    }

    fun setPlaying(play: Boolean) {
        wantPlay = play
        runCatching { if (play) mp?.start() else mp?.pause() }
    }
}

@Composable
private fun DefaultLoopScene(modifier: Modifier) {
    val t by rememberInfiniteTransition(label = "scene").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(90_000, easing = LinearEasing)), label = "t"
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF2C5282), Color(0xFF6FA0D8), Color(0xFFF4C9A3), Color(0xFFFFE6BE)),
                startY = 0f, endY = h * 0.8f
            )
        )
        val sun = Offset(w * 0.74f, h * 0.5f)
        drawCircle(
            Brush.radialGradient(listOf(Color(0xE6FFF3CF), Color.Transparent), center = sun, radius = h * 0.55f),
            radius = h * 0.55f, center = sun
        )
        // ابرهای دور (هر ابر در هر دور عدد صحیحی از عرض را طی می‌کند، پس لوپ بی‌درز است)
        for (i in 0 until 5) {
            val k = if (i % 2 == 0) 1 else 2
            val cw = w * (0.22f + 0.04f * (i % 3))
            val x = (((i * 0.21f) + t * k) % 1f) * (w + cw * 2) - cw
            val y = h * (0.08f + 0.09f * i)
            val a = 0.35f + 0.08f * (i % 3)
            drawOval(Color.White.copy(a), Offset(x, y), Size(cw, cw * 0.28f))
            drawOval(Color.White.copy(a), Offset(x + cw * 0.2f, y - cw * 0.08f), Size(cw * 0.6f, cw * 0.28f))
        }
        val far = Path().apply {
            moveTo(0f, h); lineTo(0f, h * 0.7f)
            lineTo(w * 0.16f, h * 0.52f); lineTo(w * 0.28f, h * 0.64f); lineTo(w * 0.46f, h * 0.38f)
            lineTo(w * 0.62f, h * 0.62f); lineTo(w * 0.8f, h * 0.46f); lineTo(w, h * 0.66f)
            lineTo(w, h); close()
        }
        drawPath(far, Brush.verticalGradient(listOf(Color(0xFF6B86AA), Color(0xFF9DB2CE)), startY = h * 0.38f, endY = h))
        val near = Path().apply {
            moveTo(0f, h); lineTo(0f, h * 0.82f)
            cubicTo(w * 0.2f, h * 0.7f, w * 0.38f, h * 0.9f, w * 0.55f, h * 0.8f)
            cubicTo(w * 0.72f, h * 0.7f, w * 0.88f, h * 0.88f, w, h * 0.78f)
            lineTo(w, h); close()
        }
        drawPath(near, Color(0xFF35566E))
        // ابرهای نزدیک جلوی کوه‌ها
        for (i in 0 until 3) {
            val cw = w * 0.34f
            val x = (((i * 0.37f) + t * 3) % 1f) * (w + cw * 2) - cw
            val y = h * (0.55f + 0.1f * i)
            drawOval(Color.White.copy(0.28f), Offset(x, y), Size(cw, cw * 0.22f))
        }
    }
}

/** میانگین روشنایی عکس؛ برای انتخاب رنگ نوشته‌ها (روشن/تیره). */
private fun isDarkRes(ctx: Context, resId: Int): Boolean {
    if (resId == 0) return false
    return runCatching {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(ctx.resources, resId, o)
        var sample = 1
        while (o.outWidth > 0 && o.outWidth / (sample * 2) >= 64) sample *= 2
        val b = BitmapFactory.decodeResource(ctx.resources, resId, BitmapFactory.Options().apply { inSampleSize = sample })!!
        var sum = 0.0
        var n = 0
        for (y in 0 until b.height) for (x in 0 until b.width) {
            val c = b.getPixel(x, y)
            sum += 0.2126 * ((c shr 16) and 0xFF) + 0.7152 * ((c shr 8) and 0xFF) + 0.0722 * (c and 0xFF)
            n++
        }
        (sum / n / 255.0) < 0.42
    }.getOrDefault(false)
}

