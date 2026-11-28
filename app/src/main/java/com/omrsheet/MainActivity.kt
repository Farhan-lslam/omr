package com.omrsheet

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

// ---------------------------------------------------------------- activity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val pal = if (isSystemInDarkTheme()) DarkPal else LightPal
            CompositionLocalProvider(LocalPal provides pal) { App() }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        enableEdgeToEdge()
    }
}

// ---------------------------------------------------------------- theme

class Pal(
    val desk: Color, val paper: Color, val ink: Color, val muted: Color, val line: Color,
    val pink: Color, val tint: Color, val mark: Color, val warn: Color, val onPink: Color,
    val hover: Color,
)

val LightPal = Pal(
    Color(0xFFE6E4E1), Color(0xFFFDFCFB), Color(0xFF1D1D22), Color(0xFF6E6A72), Color(0xFFD9D4D8),
    Color(0xFFD9457A), Color(0xFFFBE8EF), Color(0xFF1D1D22), Color(0xFFC0182F), Color.White,
    Color(0x1FD9457A),
)
val DarkPal = Pal(
    Color(0xFF131316), Color(0xFF1F1F24), Color(0xFFF1EFF2), Color(0xFFA29EA8), Color(0xFF3A3A42),
    Color(0xFFFF7AA8), Color(0xFF31202A), Color(0xFFF1EFF2), Color(0xFFFF6B7D), Color(0xFF2A0F1A),
    Color(0x29FF7AA8),
)
val LocalPal = staticCompositionLocalOf { LightPal }

val AppFont = FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))

@Composable
fun Txt(
    text: String,
    size: TextUnit,
    weight: FontWeight = FontWeight.Medium,
    color: Color = LocalPal.current.ink,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Start,
) {
    BasicText(
        text,
        modifier,
        TextStyle(
            color = color, fontSize = size, fontWeight = weight, fontFamily = AppFont,
            fontFeatureSettings = "tnum", textAlign = align,
        ),
    )
}

@Composable
fun Dp.asSp(): TextUnit = with(LocalDensity.current) { this@asSp.toSp() }

@Composable
fun Btn(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    size: TextUnit = 17.sp,
    vpad: Dp = 10.dp,
    onClick: () -> Unit,
) {
    val c = LocalPal.current
    val sh = RoundedCornerShape(8.dp)
    Box(
        modifier
            .clip(sh)
            .background(if (primary) c.pink else Color.Transparent)
            .border(2.dp, c.pink, sh)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = vpad),
        contentAlignment = Alignment.Center,
    ) {
        Txt(text, size, FontWeight.Bold, if (primary) c.onPink else c.ink)
    }
}

// ---------------------------------------------------------------- model

@Stable
class Sheet(val n: Int, minutes: Float) {
    val answers = mutableStateListOf<Int>().also { l -> repeat(n) { l.add(-1) } }
    val startAt = System.currentTimeMillis()
    val endAt = startAt + (minutes * 60000f).toLong()
    var done by mutableStateOf(false)
    var auto by mutableStateOf(false)
    var usedMs by mutableLongStateOf(0L)
    var leftMs by mutableLongStateOf(endAt - startAt)

    fun finish(byTimer: Boolean) {
        if (done) return
        val now = System.currentTimeMillis()
        auto = byTimer
        usedMs = minOf(now, endAt) - startAt
        leftMs = maxOf(0L, endAt - now)
        done = true
    }
}

fun fmt(ms: Long): String {
    val t = Math.ceil(ms / 1000.0).toLong()
    val h = t / 3600
    val m = t % 3600 / 60
    val s = t % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}

class Grid(val d: Float, val r: Int, val c: Int)

// Tries 25 or 15 questions per column and keeps whichever gives the larger dots.
fun bestGrid(pw: Float, ph: Float, n: Int): Grid {
    var best: Grid? = null
    for (per in intArrayOf(25, 15)) {
        val r = minOf(per, n)
        val c = Math.ceil(n / per.toDouble()).toInt()
        val d = maxOf(6f, minOf(pw / (5.92f * c + 0.3f * (c - 1)), ph / (1.25f * r), 56f))
        val b = best
        if (b == null || d > b.d + 0.5f) best = Grid(d, r, c)
    }
    return best!!
}

@Suppress("DEPRECATION")
private fun legacyVibrator(ctx: Context): Vibrator? =
    ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

fun vibrate(ctx: Context) {
    val v: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
        ctx.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        legacyVibrator(ctx)
    }
    if (v == null || !v.hasVibrator()) return
    val amp = if (v.hasAmplitudeControl()) 255 else VibrationEffect.DEFAULT_AMPLITUDE
    v.vibrate(VibrationEffect.createOneShot(45, amp))
}

// ---------------------------------------------------------------- app

@Composable
fun App() {
    val c = LocalPal.current
    var dots by remember { mutableIntStateOf(30) }
    var time by remember { mutableStateOf("30") }
    var error by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf<Sheet?>(null) }

    Box(Modifier.fillMaxSize().background(c.desk)) {
        val s = sheet
        if (s == null) {
            Setup(dots, { dots = it }, time, { time = it }, error) {
                val m = time.toFloatOrNull()
                if (m == null || m < 1f || m > 300f) {
                    error = "Enter a time from 1 to 300 minutes."
                } else {
                    error = ""
                    sheet = Sheet(dots, m)
                }
            }
        } else {
            Exam(s) { sheet = null }
        }
    }
}

// ---------------------------------------------------------------- setup screen

@Composable
fun Setup(
    dots: Int,
    setDots: (Int) -> Unit,
    time: String,
    setTime: (String) -> Unit,
    error: String,
    onCreate: () -> Unit,
) {
    val c = LocalPal.current
    val card = RoundedCornerShape(8.dp)
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 40.dp),
    ) {
        Column(
            Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(card)
                .background(c.paper)
                .border(1.dp, c.line, card)
                .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            Txt("OMR sheet", 30.sp, FontWeight.Bold)

            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Txt("Dot count", 17.sp, FontWeight.SemiBold, modifier = Modifier.alignByBaseline())
                Txt("$dots", 34.sp, FontWeight.Bold, modifier = Modifier.alignByBaseline())
            }
            DotSlider(dots, setDots)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 13.dp).padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                repeat(20) { i ->
                    val major = i == 0 || i == 4 || i == 9 || i == 14 || i == 19
                    Box(
                        Modifier
                            .width(2.dp)
                            .height(if (major) 11.dp else 6.dp)
                            .background(if (major) c.muted else c.line),
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Txt("5", 15.sp, color = c.muted)
                Txt("100", 15.sp, color = c.muted)
            }

            Box(Modifier.padding(top = 18.dp, bottom = 6.dp)) {
                Txt("Time in minutes", 17.sp, FontWeight.SemiBold)
            }
            val field = RoundedCornerShape(8.dp)
            BasicTextField(
                value = time,
                onValueChange = { v -> setTime(v.filter { ch -> ch.isDigit() || ch == '.' }.take(6)) },
                singleLine = true,
                textStyle = TextStyle(
                    color = c.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFamily = AppFont,
                ),
                cursorBrush = SolidColor(c.pink),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onCreate() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(field)
                    .background(c.paper)
                    .border(2.dp, c.pink, field)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            )
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 30, 60, 180).forEach { v ->
                    val act = time == v.toString()
                    val pill = RoundedCornerShape(50)
                    Box(
                        Modifier
                            .clip(pill)
                            .background(if (act) c.tint else Color.Transparent)
                            .border(1.5.dp, if (act) c.pink else c.line, pill)
                            .clickable { setTime(v.toString()) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Txt("$v", 17.sp, FontWeight.SemiBold)
                    }
                }
            }

            Btn("Create sheet", true, Modifier.padding(top = 18.dp).fillMaxWidth(), 19.sp, 12.dp, onCreate)
            Box(Modifier.padding(top = 10.dp).heightIn(min = 24.dp)) {
                Txt(error, 17.sp, FontWeight.SemiBold, c.warn)
            }
        }
    }
}

@Composable
fun DotSlider(value: Int, onChange: (Int) -> Unit) {
    val c = LocalPal.current
    val cur by rememberUpdatedState(onChange)
    BoxWithConstraints(Modifier.fillMaxWidth().height(32.dp)) {
        val wDp = maxWidth
        val density = LocalDensity.current
        val wPx = with(density) { wDp.toPx() }
        val rPx = with(density) { 14.dp.toPx() }
        fun fromX(x: Float): Int {
            val f = ((x - rPx) / (wPx - 2 * rPx)).coerceIn(0f, 1f)
            return 5 + Math.round(f * 19) * 5
        }
        val frac = (value - 5) / 95f
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(wPx) { detectTapGestures { cur(fromX(it.x)) } }
                .pointerInput(wPx) {
                    detectHorizontalDragGestures(onDragStart = { cur(fromX(it.x)) }) { change, _ ->
                        change.consume()
                        cur(fromX(change.position.x))
                    }
                },
        ) {
            Box(
                Modifier.align(Alignment.CenterStart).fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(4.dp)).background(c.line),
            )
            Box(
                Modifier.align(Alignment.CenterStart).fillMaxWidth(frac).height(8.dp)
                    .clip(RoundedCornerShape(4.dp)).background(c.pink),
            )
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = (wDp - 28.dp) * frac - 2.dp)
                    .size(32.dp)
                    .background(c.pink, CircleShape)
                    .padding(2.dp)
                    .background(c.paper, CircleShape)
                    .padding(3.dp)
                    .background(c.mark, CircleShape),
            )
        }
    }
}

// ---------------------------------------------------------------- exam screen

@Composable
fun Exam(s: Sheet, onNew: () -> Unit) {
    val c = LocalPal.current
    val ctx = LocalContext.current
    var confirm by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf(false) }

    LaunchedEffect(s) {
        while (!s.done) {
            val left = maxOf(0L, s.endAt - System.currentTimeMillis())
            s.leftMs = left
            if (left <= 0L) {
                s.finish(true)
                break
            }
            delay(250)
        }
    }
    LaunchedEffect(s.done) {
        if (s.done) {
            confirm = false
            results = true
        }
    }
    BackHandler(enabled = results) { results = false }
    BackHandler(enabled = confirm) { confirm = false }

    val pick: (Int, Int) -> Unit = { i, j ->
        if (!s.done && s.answers[i] < 0) {
            s.answers[i] = j
            vibrate(ctx)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Bar(s) { if (s.done) results = true else confirm = true }

            val paper = RoundedCornerShape(8.dp)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp)
                    .clip(paper)
                    .background(c.paper)
                    .border(1.dp, c.line, paper)
                    .drawBehind {
                        // timing marks along the left edge
                        val x = 8.dp.toPx()
                        val w = 8.dp.toPx()
                        val on = 6.dp.toPx()
                        val period = 14.dp.toPx()
                        val bottom = size.height - 11.dp.toPx()
                        var y = 11.dp.toPx()
                        while (y < bottom) {
                            drawRect(c.mark.copy(alpha = 0.85f), Offset(x, y), Size(w, minOf(on, bottom - y)))
                            y += period
                        }
                    }
                    .padding(1.dp),
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val pw = (maxWidth - 36.dp).value
                    val ph = (maxHeight - 20.dp).value
                    val g = remember(pw, ph, s.n) { bestGrid(pw, ph, s.n) }
                    val d = g.d.dp
                    Row(
                        Modifier
                            .fillMaxSize()
                            .padding(start = 26.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(d * 0.3f),
                    ) {
                        repeat(g.c) { col ->
                            Column(Modifier.weight(1f).fillMaxHeight()) {
                                repeat(g.r) { row ->
                                    val idx = col * g.r + row
                                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        if (idx < s.n) QRow(s, idx, d, pick)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (confirm) {
            Overlay {
                Column(dialogMod(340.dp)) {
                    val left = s.answers.count { it < 0 }
                    Txt(
                        if (left > 0) "$left unanswered. Submit now?" else "Submit your sheet?",
                        19.sp, modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    ) {
                        Btn("Keep going", false) { confirm = false }
                        Btn("Submit sheet", true) { s.finish(false) }
                    }
                }
            }
        }

        if (results) {
            Overlay { ResultDialog(s, onReview = { results = false }, onNew = { results = false; onNew() }) }
        }
    }
}

@Composable
fun Bar(s: Sheet, onSubmit: () -> Unit) {
    val c = LocalPal.current
    val answered = s.answers.count { it >= 0 }
    Row(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Txt("$answered/${s.n}", 22.sp, FontWeight.Bold)
            Txt("answered", 15.sp, color = c.muted)
        }
        Txt(fmt(s.leftMs), 32.sp, FontWeight.Bold, if (s.leftMs <= 60000L) c.warn else c.ink)
        Btn(if (s.done) "Results" else "Submit", true, onClick = onSubmit)
    }
}

@Composable
fun QRow(s: Sheet, i: Int, d: Dp, pick: (Int, Int) -> Unit) {
    val c = LocalPal.current
    val a = s.answers[i]
    val locked = a >= 0
    Row(
        Modifier
            .clip(RoundedCornerShape(d * 0.3f))
            .background(if (locked) c.tint else Color.Transparent)
            .padding(horizontal = d * 0.15f, vertical = d * 0.1f),
        horizontalArrangement = Arrangement.spacedBy(d * 0.18f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(
            "${i + 1}", (d * 0.5f).asSp(), FontWeight.SemiBold, c.muted,
            Modifier.width(d * 0.9f), TextAlign.End,
        )
        for (j in 0..3) {
            val letter = "ABCD"[j].toString()
            Dot(
                letter = letter,
                on = a == j,
                enabled = !locked && !s.done,
                dimmed = locked && a != j,
                d = d,
                desc = "Question ${i + 1}, option $letter",
            ) { pick(i, j) }
        }
    }
}

@Composable
fun Dot(letter: String, on: Boolean, enabled: Boolean, dimmed: Boolean, d: Dp, desc: String, onClick: () -> Unit) {
    val c = LocalPal.current
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val bw = maxOf(1.5.dp, d * 0.08f)
    Box(
        Modifier
            .size(d)
            .alpha(if (dimmed) 0.3f else 1f)
            .clip(CircleShape)
            .background(if (on) c.mark else if (pressed && enabled) c.hover else Color.Transparent)
            .border(bw, if (on) c.mark else c.pink, CircleShape)
            .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center,
    ) {
        if (!on) Txt(letter, (d * 0.45f).asSp(), FontWeight.Bold, c.pink)
    }
}

// ---------------------------------------------------------------- dialogs

@Composable
fun Overlay(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(20.dp),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun dialogMod(max: Dp): Modifier {
    val c = LocalPal.current
    val sh = RoundedCornerShape(10.dp)
    return Modifier
        .widthIn(max = max)
        .fillMaxWidth()
        .clip(sh)
        .background(c.paper)
        .border(1.dp, c.line, sh)
        .padding(20.dp)
}

@Composable
fun Stat(label: String, value: String) {
    val c = LocalPal.current
    Column {
        Txt(label, 15.sp, color = c.muted)
        Txt(value, 30.sp, FontWeight.Bold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultDialog(s: Sheet, onReview: () -> Unit, onNew: () -> Unit) {
    val c = LocalPal.current
    val got = s.answers.count { it >= 0 }
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.36f).dp
    val box = RoundedCornerShape(8.dp)
    Column(dialogMod(400.dp)) {
        Txt(
            if (s.auto) "Time’s up" else "Sheet submitted",
            26.sp, FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp),
        )
        Row(Modifier.padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            Stat("Answered", "$got")
            Stat("Unanswered", "${s.n - got}")
            Stat("Time used", fmt(s.usedMs))
        }
        Box(
            Modifier
                .padding(bottom = 16.dp)
                .fillMaxWidth()
                .heightIn(max = maxH)
                .clip(box)
                .border(1.dp, c.line, box)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                s.answers.forEachIndexed { i, a ->
                    val label = (i + 1).toString() + "." + (if (a < 0) "-" else "ABCD"[a].toString())
                    Txt(label, 17.sp, FontWeight.SemiBold, if (a < 0) c.muted else c.ink)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
        ) {
            Btn("Review sheet", false, onClick = onReview)
            Btn("New sheet", true, onClick = onNew)
        }
    }
}
