package com.jaafar.capsule2027.ui.recap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.clock.CountdownCalculator
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassButton
import com.jaafar.capsule2027.core.designsystem.components.LiquidGlassCard
import com.jaafar.capsule2027.core.designsystem.haptics.CapsuleHaptics
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleTheme
import com.jaafar.capsule2027.core.designsystem.theme.TabularStyle
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import com.jaafar.capsule2027.domain.model.Mood
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unlocked-only hidden year-end gift experience (NEVER exposed before 2028-01-01 00:00).
 * Keeps zero spoilers in pre-unlock UI or documentation.
 */
@Composable
fun SecretSurpriseOverlay(
    entries: List<CapsuleMetadata>,
    existingPromise: String,
    onSavePromise: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CapsuleTheme.colors
    val context = LocalContext.current
    var unsealed by remember { mutableStateOf(false) }
    var selectedStar by remember { mutableStateOf<CapsuleMetadata?>(null) }
    var promiseDraft by remember(existingPromise) { mutableStateOf(existingPromise) }
    var promiseSaved by remember { mutableStateOf(false) }

    val stats = remember(entries) { computeSurpriseStats(entries) }

    LaunchedEffect(Unit) {
        delay(240L)
        CapsuleHaptics.magneticSealLock(context)
        unsealed = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF06070B),
                        Color(0xFF0D101B),
                        Color(0xFF08090F)
                    )
                )
            )
    ) {
        // Subtle ambient starfield
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 72) {
                val x = ((i * 197 + 43) % 1000) / 1000f * size.width
                val y = ((i * 353 + 91) % 1000) / 1000f * size.height
                val r = if (i % 7 == 0) 2.1.dp.toPx() else 1.1.dp.toPx()
                drawCircle(
                    color = Color.White.copy(alpha = if (i % 5 == 0) 0.42f else 0.16f),
                    radius = r,
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFF2D99B),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "خريطة نجومك لعام 2027",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFAF6EC)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.recap_surprise_close),
                        tint = Color(0xFFFAF6EC)
                    )
                }
            }

            AnimatedVisibility(
                visible = unsealed,
                enter = fadeIn() + scaleIn(initialScale = 0.94f)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Heartfelt dynamic letter from 2027 Jaafar -> 2028 Jaafar
                    item {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(28.dp),
                            enableBlur = false
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "رسالة من جعفر 2027 إلى جعفر 2028",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFF2D99B)
                                )
                                Text(
                                    text = buildPersonalLetter(stats),
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
                                    color = Color(0xFFECEFF4)
                                )
                            }
                        }
                    }

                    // Interactive 2027 Constellation Map
                    item {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(26.dp),
                            enableBlur = false
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "كوكبة لحظاتك (${entries.size} نجمة)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFFAF6EC)
                                )
                                Text(
                                    text = "كل يوم وثّقته أصبح نجمة مضيئة بلون مزاجك",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFB5BECE)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0x66040509))
                                ) {
                                    ConstellationCanvas(entries = entries)
                                }
                                if (entries.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        entries.take(3).forEach { e ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(Color.White.copy(alpha = 0.08f))
                                                    .clickable { selectedStar = e }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "${e.mood?.emoji ?: "✨"} ${e.dateKey.substring(5)}",
                                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                                    color = Color(0xFFFAF6EC)
                                                )
                                            }
                                        }
                                    }
                                    selectedStar?.let { s ->
                                        Text(
                                            text = "${s.dateKey}: ${s.notePreview ?: "لحظة صامتة جميلة"}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFFF2D99B)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3 Titanium Collector Award Cards
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CollectorCard(
                                label = "أطول سلسلة وفاء",
                                value = "${stats.longestStreak} يوم متواصل",
                                emoji = "🏆"
                            )
                            CollectorCard(
                                label = "الشعور الغالب على سنتك",
                                value = "${stats.dominantMood.emoji} ${stats.dominantMood.arabicLabel}",
                                emoji = "✨"
                            )
                            CollectorCard(
                                label = "أدفأ شهر في 2027",
                                value = stats.brightestMonthName,
                                emoji = "🌅"
                            )
                        }
                    }

                    // Time-Capsule Promise Box to 2029
                    item {
                        LiquidGlassCard(
                            shape = RoundedCornerShape(24.dp),
                            enableBlur = false
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFF2D99B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "رسالتك الجديدة لنهاية 2028",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFFAF6EC)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .padding(14.dp)
                                ) {
                                    if (promiseDraft.isEmpty()) {
                                        Text(
                                            text = "اكتب وعداً أو أمنية لنفسك القادمة…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF9EA5B2)
                                        )
                                    }
                                    BasicTextField(
                                        value = promiseDraft,
                                        onValueChange = { promiseDraft = it.take(280); promiseSaved = false },
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                                        cursorBrush = SolidColor(Color(0xFFF2D99B)),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                LiquidGlassButton(
                                    onClick = {
                                        onSavePromise(promiseDraft)
                                        CapsuleHaptics.magneticSealLock(context)
                                        promiseSaved = true
                                    },
                                    containerColorOverride = Color(0xFFF2D99B),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF1A1405), modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (promiseSaved) "تم حفظ الوعد في ذاكرتك ✓" else "احفظ الوعد",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF1A1405)
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ConstellationCanvas(entries: List<CapsuleMetadata>) {
    Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
        val points = if (entries.isEmpty()) {
            (0 until 12).map { i ->
                val a = (i / 12.0) * 2.0 * Math.PI
                Offset(
                    size.width * 0.5f + (size.width * 0.36f * cos(a)).toFloat(),
                    size.height * 0.5f + (size.height * 0.36f * sin(a)).toFloat()
                ) to Color(0xFFF2D99B)
            }
        } else {
            entries.mapIndexed { idx, e ->
                val frac = if (entries.size == 1) 0.5f else idx.toFloat() / (entries.size - 1).toFloat()
                val valence = (e.mood?.valenceScore ?: 3) / 5f
                val x = size.width * (0.06f + frac * 0.88f)
                val y = size.height * (0.84f - valence * 0.68f) + ((idx % 3) - 1) * 10f
                Offset(x, y.coerceIn(12f, size.height - 12f)) to Color(e.mood?.accentHex ?: 0xFFF2D99B)
            }
        }

        val path = Path()
        points.forEachIndexed { idx, (pt, _) ->
            if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = Color(0xFFF2D99B).copy(alpha = 0.28f),
            style = Stroke(width = 1.5.dp.toPx())
        )
        points.forEach { (pt, col) ->
            drawCircle(color = col.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = pt)
            drawCircle(color = col, radius = 4.dp.toPx(), center = pt)
            drawCircle(color = Color.White, radius = 1.6.dp.toPx(), center = pt)
        }
    }
}

@Composable
private fun CollectorCard(label: String, value: String, emoji: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF171820), Color(0xFF111218))
                )
            )
            .border(1.dp, Color(0x44F2D99B), RoundedCornerShape(22.dp))
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = Color(0xFFB4B9C6))
            Text(text = value, style = MaterialTheme.typography.titleLarge.merge(TabularStyle), color = Color(0xFFFAF6EC))
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0x22F2D99B)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }
    }
}

private data class SurpriseStats(
    val total: Int,
    val longestStreak: Int,
    val dominantMood: Mood,
    val brightestMonthName: String,
    val firstDate: String,
    val lastDate: String
)

private fun computeSurpriseStats(entries: List<CapsuleMetadata>): SurpriseStats {
    if (entries.isEmpty()) {
        return SurpriseStats(
            total = 0,
            longestStreak = 0,
            dominantMood = Mood.CALM,
            brightestMonthName = "كانون الثاني",
            firstDate = "2027-01-01",
            lastDate = "2027-12-31"
        )
    }
    val dates = entries.mapNotNull { runCatching { LocalDate.parse(it.dateKey) }.getOrNull() }.sorted()
    var best = 1
    var run = 1
    for (i in 1 until dates.size) {
        if (dates[i] == dates[i - 1].plusDays(1)) {
            run++
            if (run > best) best = run
        } else if (dates[i] != dates[i - 1]) {
            run = 1
        }
    }
    val domMood = entries.mapNotNull { it.mood }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: Mood.CALM
    val brightestMonth = entries.groupBy {
        runCatching { LocalDate.parse(it.dateKey).monthValue }.getOrDefault(1)
    }.maxByOrNull { (_, list) ->
        list.map { it.mood?.valenceScore ?: 3 }.average()
    }?.key ?: 1

    return SurpriseStats(
        total = entries.size,
        longestStreak = best,
        dominantMood = domMood,
        brightestMonthName = CountdownCalculator.monthNameArabic(brightestMonth),
        firstDate = entries.first().dateKey,
        lastDate = entries.last().dateKey
    )
}

private fun buildPersonalLetter(stats: SurpriseStats): String {
    return if (stats.total == 0) {
        "مرحباً جعفر… وصلنا إلى 2028 معاً. حتى إن لم تُحفظ لحظات كثيرة هنا بعد، تذكّر أن كل بداية صادقة تكفي لتصنع سنة لا تُنسى."
    } else {
        "مرحباً جعفر…\n" +
            "قبل سنة تماماً، اخترت أن تحتفظ بثوانيك لنفسك دون استعجال ودون ضجيج. واليوم جمعت بين يديك ${stats.total} لحظة حقيقية من عام 2027، بدأت في ${stats.firstDate} ووصلت معك حتى ${stats.lastDate}.\n" +
            "أكثر شعور رافقك هذه السنة كان «${stats.dominantMood.arabicLabel}» ${stats.dominantMood.emoji}، وكان «${stats.brightestMonthName}» أدفأ محطاتك، بينما سجّلت أطول سلسلة التزام لك بـ ${stats.longestStreak} يوم متواصل.\n" +
            "فخور فيك إنك وفيت بوعدك مع حالك. كل عام وأنت بخير… وأهلاً بك في 2028 ✨"
    }
}
