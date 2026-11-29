package ir.gplus.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import android.widget.Toast
import java.io.File
import android.graphics.Outline
import android.media.tv.TvContract
import android.media.tv.TvInputManager
import android.media.tv.TvView
import android.net.ConnectivityManager
import android.net.Uri
import android.view.View
import android.view.ViewOutlineProvider
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Date
import kotlin.math.roundToInt
import android.view.KeyEvent as AKey
import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Date

// ───────────── طرح جدید ─────────────
val LocalU = compositionLocalOf { 1f }
val Int.u: Dp
    @Composable get() = (this * LocalU.current).dp
val Int.us: TextUnit
    @Composable get() = (this * LocalU.current).sp
val LocalFont = compositionLocalOf<FontFamily> { FontFamily.Default }
val LocalDk = compositionLocalOf { false }      // تم تیره (سیاه‌وسفید و نازک)
val LocalWhite = compositionLocalOf { false }   // نوشته‌ی سفید (تم تیره یا پس‌زمینه‌ی تیره)
val Ink: Color
    @Composable get() = if (LocalWhite.current) Color.White else Color(0xFF1F3A5F)

@Composable
fun T(
    text: String, size: Int, color: Color = Ink, weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier, align: TextAlign? = null, maxLines: Int = 1, shadow: Boolean = false
) {
    val w = if (LocalDk.current) (if (size >= 26) FontWeight.ExtraLight else FontWeight.Light) else weight
    Text(
        text, modifier = modifier, color = color, fontSize = size.us, fontWeight = w, fontFamily = LocalFont.current,
        textAlign = align, maxLines = maxLines, overflow = TextOverflow.Ellipsis,
        style = if (shadow) TextStyle(shadow = Shadow(Color(0x99000000), Offset(0f, 2f), 10f)) else TextStyle.Default
    )
}

@Composable fun VS(h: Int) = Spacer(Modifier.height(h.u))
@Composable fun HS(w: Int) = Spacer(Modifier.width(w.u))

@Composable
fun Ico(res: Int, size: Int, tint: Color, modifier: Modifier = Modifier) =
    Image(painterResource(res), null, modifier.size(size.u), colorFilter = ColorFilter.tint(tint))

@Composable
fun Modifier.tap(onClick: () -> Unit): Modifier =
    this.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)

@Composable
private fun panelBg(f: Boolean): Color =
    if (LocalDk.current) (if (f) Color(0xFF2A2A2D) else Color(0xFF1B1B1D)) else Color.White.copy(if (f) 0.6f else 0.28f)

@Composable
private fun panelBorder(f: Boolean): Color =
    Color.White.copy(if (f) 1f else if (LocalDk.current) 0.3f else 0.55f)

@Composable
fun FocusCard(modifier: Modifier, radius: Int = 18, onClick: () -> Unit, content: @Composable BoxScope.(Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "s")
    val shape = RoundedCornerShape(radius.u)
    Box(
        modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(shape)
            .background(panelBg(focused)).border(if (focused) 2.u else 1.u, panelBorder(focused), shape)
            .onFocusChanged { focused = it.isFocused }.tap(onClick),
        content = { content(focused) }
    )
}

@Composable
private fun Pill(text: String, active: Boolean, fr: FocusRequester? = null, onClick: () -> Unit) {
    val dk = LocalDk.current
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.u)
    val bg = if (active) (if (dk) Color(0xFF1B1B1D) else Color.White) else (if (dk) Color(0xFF1B1B1D) else Color(0x800E1C34))
    val fg = if (active && !dk) Color(0xFF111111) else Color.White
    Box(
        Modifier.clip(shape).background(bg)
            .then(if (fr != null) Modifier.focusRequester(fr) else Modifier)
            .border(if (f) 2.u else 1.u, if (f || active) Color.White else Color.White.copy(0.35f), shape)
            .onFocusChanged { f = it.isFocused }.tap(onClick).padding(horizontal = 22.u, vertical = 8.u)
    ) { T(text, 14, fg, FontWeight.Medium) }
}

@Composable
private fun NavBtn(res: Int, thin: Int, selected: Boolean, onClick: () -> Unit) {
    val dk = LocalDk.current
    var f by remember { mutableStateOf(false) }
    Box(
        Modifier.size(44.u).clip(CircleShape)
            .background(if (selected && !dk) Color(0xFF3D8BFF) else Color.Transparent)
            .then(if (f || (selected && dk)) Modifier.border(if (f) 2.u else 1.u, Color.White, CircleShape) else Modifier)
            .onFocusChanged { f = it.isFocused }.tap(onClick),
        contentAlignment = Alignment.Center
    ) { Ico(if (dk) thin else res, 24, Color.White) }
}

@Composable
private fun Sidebar(modifier: Modifier, onSearch: () -> Unit, onSettings: () -> Unit, onHome: () -> Unit, onMenu: () -> Unit) {
    val dk = LocalDk.current
    val shape = RoundedCornerShape(32.u)
    Column(
        modifier.clip(shape).background(if (dk) Color(0xFF1B1B1D) else Color(0x730E1C34))
            .border(1.u, Color.White.copy(if (dk) 0.3f else 0.25f), shape).padding(vertical = 12.u),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.u)
    ) {
        Box(
            Modifier.size(40.u).clip(RoundedCornerShape(11.u))
                .then(if (dk) Modifier.border(1.u, Color.White, RoundedCornerShape(11.u)) else Modifier.background(Brush.linearGradient(listOf(Color(0xFF2F80ED), Color(0xFF56CCF2))))),
            contentAlignment = Alignment.Center
        ) { T("\u200EG+\u200E", 16, Color.White, FontWeight.Bold) }
        NavBtn(R.drawable.ic_search, R.drawable.ic_search_o, false, onSearch)
        NavBtn(R.drawable.ic_settings, R.drawable.ic_settings_o, false, onSettings)
        NavBtn(R.drawable.ic_home, R.drawable.ic_home_o, true, onHome)
        Spacer(Modifier.weight(1f))
        NavBtn(R.drawable.ic_menu, R.drawable.ic_menu_o, false, onMenu)
    }
}

@Composable
private fun Hero(wo: Float, playing: Boolean) {
    val ctx = LocalContext.current
    val rawId = remember { findRes(ctx, "raw", listOf("loop")) }
    Box(
        Modifier.fillMaxWidth().height(200.u)
            .graphicsLayer { alpha = wo; compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.verticalGradient(
                        0f to Color.Black, 0.62f to Color.Black, 0.72f to Color.Black.copy(0.82f),
                        0.83f to Color.Black.copy(0.52f), 0.93f to Color.Black.copy(0.2f), 1f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
    ) {
        if (rawId != 0) {
            AndroidView(factory = { LoopView(it, rawId) }, modifier = Modifier.fillMaxSize(), update = { v -> v.setPlaying(playing) })
        } else {
            DefaultLoopScene(Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun Background(bgId: Int) {
    val ctx = LocalContext.current
    val bmp = remember(bgId) { if (bgId != 0) loadScaled(ctx, bgId, 1920) else null }
    if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    else Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF86B6E8), Color(0xFFCFE3F6)))))
}

@Composable
private fun WeatherBar(w: Weather?) {
    if (w == null) { T("در حال دریافت وضعیت هوا…", 14, Color.White, shadow = true); return }
    val (icon, desc) = wmo(w.code)
    Row(verticalAlignment = Alignment.CenterVertically) {
        T(icon, 40); HS(12)
        Column {
            T("${Fa.n(w.temp)}°", 34, Color.White, FontWeight.Medium, shadow = true)
            T("$desc · ساری", 13, Color.White, shadow = true)
        }
        HS(22)
        Box(Modifier.width(1.u).height(54.u).background(Color.White.copy(0.35f)))
        HS(22)
        Row(horizontalArrangement = Arrangement.spacedBy(20.u)) {
            w.days.forEach { d ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    T(d.label, 12, Color.White, shadow = true)
                    T(wmo(d.code).first, 22)
                    T("${Fa.n(d.temp)}°", 12, Color.White, shadow = true)
                }
            }
        }
    }
}

@Composable
private fun TopRow(now: Date, online: Boolean, weather: Weather?, onSettings: () -> Unit) {
    val dk = LocalDk.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        WeatherBar(weather)
        Spacer(Modifier.weight(1f))
        Ico(if (dk) R.drawable.ic_wifi_o else R.drawable.ic_wifi, 28, Color.White, Modifier.alpha(if (online) 1f else 0.35f))
        HS(16)
        FocusCard(Modifier.size(40.u), 20, onSettings) {
            Ico(if (dk) R.drawable.ic_settings_o else R.drawable.ic_settings, 22, Color.White, Modifier.align(Alignment.Center))
        }
        HS(18)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            T(Fa.time(now), 24, Color.White, FontWeight.Medium, shadow = true)
            T(Fa.date(now), 11, Color.White, shadow = true)
        }
    }
}

@Composable
private fun AppTile(a: AppEntry, modifier: Modifier, badge: Boolean = false, onClick: () -> Unit) {
    FocusCard(modifier.height(100.u), 18, onClick) {
        Column(Modifier.fillMaxSize().padding(horizontal = 6.u), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Image(a.icon, null, Modifier.size(52.u).clip(RoundedCornerShape(12.u)))
            VS(6)
            T(a.label, 11, align = TextAlign.Center)
        }
        if (badge) {
            Box(
                Modifier.align(Alignment.TopStart).padding(6.u).size(22.u).clip(CircleShape).background(Color(0xFF3D8BFF)),
                contentAlignment = Alignment.Center
            ) { T("✓", 14, Color.White, FontWeight.Bold) }
        }
    }
}

@Composable
private fun RecentCard(a: AppEntry, onClick: () -> Unit) =
    FocusCard(Modifier.width(200.u).height(104.u), 14, onClick) {
        Image(a.icon, null, Modifier.align(Alignment.TopStart).padding(12.u).size(44.u).clip(RoundedCornerShape(11.u)))
        Box(Modifier.align(Alignment.BottomStart).padding(12.u)) { T(a.label, 13) }
    }

@Composable
private fun ColumnScope.HomeBody(
    fr: FocusRequester, openLive: () -> Unit, onApps: () -> Unit,
    recentApps: List<AppEntry>, popular: List<AppEntry>, onLaunch: (AppEntry) -> Unit
) {
    Column {
        T("تلویزیون زنده", 38, Color.White, FontWeight.Bold, shadow = true)
        T("برای تماشای شبکه‌ها OK را بزنید", 14, Color.White.copy(0.92f), shadow = true)
        VS(10)
        Pill("▶ تماشا", true, fr) { openLive() }
    }
    VS(18)
    Row(horizontalArrangement = Arrangement.spacedBy(10.u)) {
        Pill("برای شما", true) { }
        Pill("تلویزیون زنده", false) { openLive() }
        Pill("برنامه‌ها", false) { onApps() }
    }
    VS(22)
    T("اخیراً باز شده", 15, weight = FontWeight.Medium); VS(8)
    Row(horizontalArrangement = Arrangement.spacedBy(16.u)) { recentApps.forEach { a -> RecentCard(a) { onLaunch(a) } } }
    VS(16)
    T("برنامه‌های محبوب", 15, weight = FontWeight.Medium); VS(8)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.u)) {
        popular.forEach { a -> AppTile(a, Modifier.width(96.u)) { onLaunch(a) } }
        FocusCard(Modifier.width(96.u).height(100.u), 18, onApps) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                T("＋", 30); T("بیشتر", 12)
            }
        }
    }
}

@Composable
private fun ColumnScope.AppsBody(
    apps: List<AppEntry>, pinned: List<String>, edit: Boolean, onEdit: (Boolean) -> Unit,
    onReset: () -> Unit, onToggle: (String) -> Unit, onLaunch: (AppEntry) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        T("همه‌ی برنامه‌ها", 24, weight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        if (edit) { Pill("برگشت به پیش‌فرض", false) { onReset() }; HS(10) }
        Pill(if (edit) "پایان" else "انتخاب برنامه‌های محبوب", edit) { onEdit(!edit) }
    }
    if (edit) { VS(6); T("روی هر برنامه بزنید تا به صفحه‌ی اصلی اضافه یا حذف شود (حداکثر ۹).", 13, maxLines = 2) }
    VS(12)
    LazyVerticalGrid(
        GridCells.Fixed(8), Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(14.u), verticalArrangement = Arrangement.spacedBy(14.u),
        contentPadding = PaddingValues(6.u)
    ) {
        items(apps, key = { it.pkg }) { a ->
            AppTile(a, Modifier.fillMaxWidth(), badge = edit && a.pkg in pinned) { if (edit) onToggle(a.pkg) else onLaunch(a) }
        }
    }
}

@Composable
private fun Opt(text: String, modifier: Modifier = Modifier, selected: Boolean = false, fr: FocusRequester? = null, onClick: () -> Unit) {
    val dk = LocalDk.current
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.u)
    Box(
        modifier.clip(shape)
            .background(if (selected && !dk) Color(0xFF3D8BFF) else Color.White.copy(0.1f))
            .then(if (fr != null) Modifier.focusRequester(fr) else Modifier)
            .border(if (f) 2.u else 1.u, if (f || (selected && dk)) Color.White else Color.White.copy(0.25f), shape)
            .onFocusChanged { f = it.isFocused }.tap(onClick).padding(horizontal = 14.u, vertical = 11.u),
        contentAlignment = Alignment.CenterStart
    ) { T(text, 14, Color.White) }
}

@Composable
private fun Thumb(id: Int, sel: Boolean, onClick: () -> Unit) {
    val ctx = LocalContext.current
    val bmp = remember(id) { if (id != 0) loadScaled(ctx, id, 320) else null }
    var f by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.u)
    Box(
        Modifier.width(100.u).height(56.u).clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF86B6E8), Color(0xFFCFE3F6))))
            .border(if (f) 3.u else 2.u, if (f) Color.White else if (sel) Color(0xFF3D8BFF) else Color.Transparent, shape)
            .onFocusChanged { f = it.isFocused }.tap(onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else T("ساده", 12, Color(0xFF1F3A5F))
    }
}

@Composable
private fun Drawer(
    dk: Boolean, setDk: (Boolean) -> Unit, walls: List<Pair<String, Int>>, wallName: String, onWall: (String) -> Unit,
    wo: Int, onWo: (Int) -> Unit, onEdit: () -> Unit, onSettings: () -> Unit
) {
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { delay(120); runCatching { fr.requestFocus() } }
    val entries = listOf("none" to 0) + walls
    val cur = if (entries.any { it.first == wallName }) wallName else (walls.firstOrNull()?.first ?: "none")
    val shape = RoundedCornerShape(26.u)
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.align(Alignment.CenterStart).padding(start = 104.u, top = 18.u, bottom = 18.u).width(380.u).fillMaxHeight()
                .clip(shape).background(if (dk) Color.Black else Color(0xEB0C182C))
                .border(1.u, Color.White.copy(if (dk) 0.3f else 0.15f), shape).padding(22.u),
            verticalArrangement = Arrangement.spacedBy(8.u)
        ) {
            T("تنظیمات بیشتر و شخصی‌سازی", 18, Color.White, FontWeight.Bold)
            T("تم دستگاه", 13, Color.White.copy(0.7f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.u)) {
                Opt("روشن", Modifier.weight(1f), !dk, fr) { setDk(false) }
                Opt("تیره", Modifier.weight(1f), dk) { setDk(true) }
            }
            T("پس‌زمینه", 13, Color.White.copy(0.7f))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.u), contentPadding = PaddingValues(4.u)) {
                items(entries, key = { it.first }) { (name, id) -> Thumb(id, name == cur) { onWall(name) } }
            }
            T("شفافیت پس‌زمینه‌ی آب‌وهوا (برای هر تم جدا)", 13, Color.White.copy(0.7f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.u), verticalAlignment = Alignment.CenterVertically) {
                Opt("−", Modifier.weight(1f)) { onWo(-10) }
                T("${Fa.n(wo)}٪", 16, Color.White, align = TextAlign.Center, modifier = Modifier.weight(1f))
                Opt("+", Modifier.weight(1f)) { onWo(10) }
            }
            T("برنامه‌ها", 13, Color.White.copy(0.7f))
            Opt("انتخاب برنامه‌های محبوب", Modifier.fillMaxWidth(), onClick = onEdit)
            Opt("تنظیمات سیستم", Modifier.fillMaxWidth(), onClick = onSettings)
        }
    }
}

// ───────────── ریشه ─────────────
@Composable
fun LauncherApp(resumed: Boolean, homeSignal: Int, reloadKey: Int) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("gplus", Context.MODE_PRIVATE) }
    val font = remember { loadFont(ctx) }
    var dk by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var wallDark by remember { mutableStateOf(false) }
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl, LocalFont provides font,
        LocalDk provides dk, LocalWhite provides (dk || wallDark)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalU provides maxWidth.value / 1280f) {
                Launcher(resumed, homeSignal, prefs, dk, { dk = it; prefs.edit().putBoolean("dark", it).apply() }, { wallDark = it })
            }
        }
    }
}

@Composable
private fun Launcher(
    resumed: Boolean, homeSignal: Int, prefs: SharedPreferences, dk: Boolean,
    setDk: (Boolean) -> Unit, onWallDark: (Boolean) -> Unit
) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var drawer by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(emptyList<AppEntry>()) }
    var appsKey by remember { mutableIntStateOf(0) }
    var weather by remember { mutableStateOf<Weather?>(null) }
    var now by remember { mutableStateOf(Date()) }
    var online by remember { mutableStateOf(true) }
    var pinned by remember { mutableStateOf<List<String>?>(prefs.getString("pinned", null)?.split(",")?.filter { it.isNotBlank() }) }
    var recent by remember { mutableStateOf((prefs.getString("recent", "") ?: "").split(",").filter { it.isNotBlank() }) }
    var wallName by remember { mutableStateOf<String?>(prefs.getString("wallpaper", null)) }
    var woL by remember { mutableIntStateOf(prefs.getInt("wo_light", 100)) }
    var woD by remember { mutableIntStateOf(prefs.getInt("wo_dark", 6)) }
    val fr = remember { FocusRequester() }

    LaunchedEffect(appsKey) { apps = withContext(Dispatchers.IO) { loadApps(ctx) } }
    DisposableEffect(Unit) {
        val r = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) { appsKey++ } }
        val f = IntentFilter().apply { addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REMOVED); addDataScheme("package") }
        ctx.registerReceiver(r, f)
        onDispose { ctx.unregisterReceiver(r) }
    }
    LaunchedEffect(Unit) {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        while (true) { now = Date(); online = cm.activeNetworkInfo?.isConnected == true; delay(10_000) }
    }
    LaunchedEffect(Unit) {
        while (true) { fetchWeather()?.let { weather = it }; delay(if (weather == null) 60_000L else 30 * 60_000L) }
    }
    LaunchedEffect(homeSignal) { if (homeSignal > 0) { tab = 0; drawer = false; edit = false } }
    LaunchedEffect(tab, drawer) { if (tab == 0 && !drawer) { delay(200); runCatching { fr.requestFocus() } } }
    BackHandler(enabled = drawer || edit || tab != 0) {
        when { drawer -> drawer = false; edit -> edit = false; else -> tab = 0 }
    }

    val popular = remember(apps, pinned) {
        val by = apps.associateBy { it.pkg }
        val saved = pinned
        if (saved != null) saved.mapNotNull { by[it] }.take(9)
        else {
            val p = PINNED.mapNotNull { by[it] }.distinctBy { it.pkg }
            (p + apps.filter { a -> p.none { it.pkg == a.pkg } }).take(9)
        }
    }
    val recentApps = remember(apps, recent, popular) {
        val by = apps.associateBy { it.pkg }
        val r = recent.mapNotNull { by[it] }
        (r + popular.filter { p -> r.none { it.pkg == p.pkg } }).take(5)
    }
    val liveApp = remember(apps) { findLiveApp(apps) }
    fun launch(a: AppEntry) {
        launchApp(ctx, a)
        val l = (listOf(a.pkg) + recent.filter { it != a.pkg }).take(8)
        recent = l; prefs.edit().putString("recent", l.joinToString(",")).apply()
    }
    fun togglePin(pkg: String) {
        val cur = (pinned ?: popular.map { it.pkg }).toMutableList()
        if (!cur.remove(pkg) && cur.size < 9) cur.add(pkg)
        pinned = cur; prefs.edit().putString("pinned", cur.joinToString(",")).apply()
    }
    fun openLive() {
        if (liveApp != null) launch(liveApp) else Toast.makeText(ctx, "برنامه‌ی تلویزیون پیدا نشد", Toast.LENGTH_SHORT).show()
    }

    val walls = remember {
        (listOf("bg") + (1..20).map { "bg_$it" }).mapNotNull { n ->
            val id = findRes(ctx, "drawable", listOf(n)); if (id != 0) n to id else null
        }
    }
    val bgId = when (wallName) {
        "none" -> 0
        else -> walls.firstOrNull { it.first == wallName }?.second ?: walls.firstOrNull { it.first == "bg" }?.second ?: walls.firstOrNull()?.second ?: 0
    }
    val darkBg = remember(bgId) { isDarkRes(ctx, bgId) }
    LaunchedEffect(darkBg) { onWallDark(darkBg) }
    LaunchedEffect(Unit) {
        val missing = buildList {
            if (walls.isEmpty()) add("پس‌زمینه (bg)")
            if (findRes(ctx, "font", DIPLOMAT_NAMES) == 0) add("فونت (diplomat)")
        }
        if (missing.isNotEmpty()) { delay(1500); Toast.makeText(ctx, "داخل برنامه پیدا نشد: " + missing.joinToString("، "), Toast.LENGTH_LONG).show() }
    }

    val wo = (if (dk) woD else woL)
    Box(Modifier.fillMaxSize()) {
        Background(bgId)
        Hero(wo / 100f, resumed)
        Box(Modifier.fillMaxWidth().height(200.u).background(Brush.verticalGradient(listOf(Color(0x9E081226), Color.Transparent))))
        Row(Modifier.fillMaxSize().padding(18.u)) {
            Sidebar(
                Modifier.width(64.u).fillMaxHeight(),
                onSearch = { runCatching { ctx.startActivity(Intent(Intent.ACTION_ASSIST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } },
                onSettings = { openSettings(ctx) }, onHome = { tab = 0; edit = false }, onMenu = { drawer = true }
            )
            HS(22)
            Column(Modifier.weight(1f).fillMaxHeight()) {
                TopRow(now, online, weather) { openSettings(ctx) }
                if (tab == 0) {
                    VS(78)
                    HomeBody(fr, { openLive() }, { tab = 1 }, recentApps, popular) { launch(it) }
                } else {
                    VS(70)
                    AppsBody(apps, popular.map { it.pkg }, edit, { edit = it }, { pinned = null; prefs.edit().remove("pinned").apply() }, { togglePin(it) }) { launch(it) }
                }
            }
        }
        if (drawer) {
            Drawer(
                dk, setDk, walls, wallName ?: "bg", { n -> wallName = n; prefs.edit().putString("wallpaper", n).apply() },
                wo, { d ->
                    if (dk) { woD = (woD + d).coerceIn(0, 100); prefs.edit().putInt("wo_dark", woD).apply() }
                    else { woL = (woL + d).coerceIn(0, 100); prefs.edit().putInt("wo_light", woL).apply() }
                },
                { drawer = false; tab = 1; edit = true }, { openSettings(ctx) }
            )
        }
    }
}

/** اگر فایل‌های diplomat.ttf (و اختیاری diplomat_bold.ttf) در res/font باشند استفاده می‌شوند. */
private fun loadFont(ctx: Context): FontFamily {
    val r = ctx.resources
    val reg = findRes(ctx, "font", DIPLOMAT_NAMES)
    val bold = findRes(ctx, "font", listOf("diplomat_bold", "bold"))
    val list = mutableListOf<Font>()
    if (reg != 0) list += Font(reg, FontWeight.Normal)
    if (bold != 0) list += Font(bold, FontWeight.Bold)
    return if (list.isEmpty()) FontFamily.Default else FontFamily(list)
}

private val WEATHER_NAMES = listOf("weather_bg", "weather", "weather_card")
private val DIPLOMAT_NAMES = listOf("diplomat", "diplomat_regular", "regular")

private fun findRes(ctx: Context, type: String, names: List<String>): Int {
    for (n in names) {
        val id = ctx.resources.getIdentifier(n, type, ctx.packageName)
        if (id != 0) return id
    }
    return 0
}

/** عکس بزرگ (حتی 4K) را کوچک‌تر می‌خواند تا حافظه‌ی تلویزیون پر نشود. */
private fun loadScaled(ctx: Context, resId: Int, maxW: Int): ImageBitmap? {
    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    runCatching { BitmapFactory.decodeResource(ctx.resources, resId, o) }
    var sample = 1
    while (o.outWidth > 0 && o.outWidth / (sample * 2) >= maxW) sample *= 2
    repeat(3) {
        val r = runCatching {
            BitmapFactory.decodeResource(ctx.resources, resId, BitmapFactory.Options().apply { inSampleSize = sample })
        }.getOrNull()
        if (r != null) return r.asImageBitmap()
        sample *= 2
    }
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

