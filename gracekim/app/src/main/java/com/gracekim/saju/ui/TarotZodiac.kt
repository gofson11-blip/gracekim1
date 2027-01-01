package com.gracekim.saju.ui

import com.gracekim.saju.core.t as tr
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gracekim.saju.core.Detail
import com.gracekim.saju.core.Explain
import com.gracekim.saju.core.SajuChart
import com.gracekim.saju.core.Tarot
import com.gracekim.saju.core.Zodiac
import com.gracekim.saju.data.BokStore
import java.time.LocalDate

private val Gold = Color(0xFFE8B66F)
private val Ink = Color(0xFF2E1146)

// ── 🃏 오늘의 타로 ────────────────────────────────────────────

@Composable
fun TarotSection(chart: SajuChart, bokTick: Int = 0, onBokChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("saju_tarot", Context.MODE_PRIVATE) }
    val today = LocalDate.now()
    val personKey = personKeyOf(chart)
    val prefKey = "${today.toEpochDay()}|$personKey"
    var pick by remember(prefKey) { mutableIntStateOf(prefs.getInt(prefKey, -1)) }
    var extra by remember(prefKey) { mutableIntStateOf(prefs.getInt("extra|$prefKey", 0)) }
    val bok = remember { BokStore(context) }
    val bokCount = remember(bokTick, extra) { bok.state().count }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("🃏 오늘의 타로", "🃏 Today's Tarot"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (pick < 0) {
                Text(
                    tr("마음속으로 오늘 궁금한 것을 떠올리고, 끌리는 카드 한 장을 골라 주세요.", "Think of a question for today, then pick the card you feel drawn to."),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    (0..2).forEach { i ->
                        CardBack(
                            Modifier
                                .weight(1f)
                                .clickable {
                                    pick = i
                                    prefs.edit().putInt(prefKey, i).apply()
                                },
                        )
                    }
                }
            } else {
                val d = Tarot.draw(personKey, today, pick)
                Row(verticalAlignment = Alignment.Top) {
                    CardFace(d, Modifier.width(120.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${d.card.roman}. ${d.card.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (!com.gracekim.saju.core.I18n.isEn) Text(d.card.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            if (d.reversed) tr("역방향 🔄", "Reversed 🔄") else tr("정방향 ✨", "Upright ✨"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(tr("키워드: ${d.card.keyword}", "Keywords: ${d.card.keyword}"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Text(if (d.reversed) d.card.reversed else d.card.upright, style = MaterialTheme.typography.bodyMedium)
                Text(tr("💕 연애  ${d.card.love}", "💕 Love  ${d.card.love}"), style = MaterialTheme.typography.bodyMedium)
                Text(tr("💼 일·금전  ${d.card.work}", "💼 Work & money  ${d.card.work}"), style = MaterialTheme.typography.bodyMedium)
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)) {
                    Text(
                        tr("💡 오늘의 한마디: ${d.card.advice}", "💡 Today's word: ${d.card.advice}"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    )
                }
                // 🧧 복주머니로 한 장 더 (같은 카드가 겹치지 않게)
                val extras = remember(personKey, today, pick, extra) {
                    val used = mutableSetOf(d.card.name)
                    val list = mutableListOf<Tarot.Draw>()
                    var p = 3
                    while (list.size < extra && p < 60) {
                        val x = Tarot.draw(personKey, today, p++)
                        if (used.add(x.card.name)) list.add(x)
                    }
                    list
                }
                extras.forEachIndexed { i, x -> ExtraCard(i + 2, x) }
                if (extra < BokStore.TAROT_EXTRA_MAX) {
                    val enough = bokCount >= BokStore.TAROT_COST
                    OutlinedButton(
                        onClick = {
                            if (bok.spend(BokStore.TAROT_COST)) {
                                extra += 1
                                prefs.edit().putInt("extra|$prefKey", extra).apply()
                                onBokChanged()
                            }
                        },
                        enabled = enough,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (enough) tr("🧧 복주머니 ${BokStore.TAROT_COST}개로 한 장 더 뽑기 (오늘 ${extra}/${BokStore.TAROT_EXTRA_MAX})", "🧧 Draw another for ${BokStore.TAROT_COST} pouches (today ${extra}/${BokStore.TAROT_EXTRA_MAX})")
                            else tr("복주머니가 부족해요 · 출석이나 광고로 모아 보세요", "Not enough pouches · collect more by checking in or watching ads"),
                        )
                    }
                }
                Text(
                    tr("무료 카드는 하루에 한 장, 복주머니로 하루 최대 ${BokStore.TAROT_EXTRA_MAX}장 더 뽑을 수 있어요. (재미로 보는 타로예요)", "One free card a day, plus up to ${BokStore.TAROT_EXTRA_MAX} more with lucky pouches. (Tarot is just for fun.)"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExtraCard(order: Int, x: Tarot.Draw) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            CardFace(x, Modifier.width(72.dp))
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    tr("${order}번째 카드", "Card $order") + " · ${x.card.name} ${if (x.reversed) "🔄" else "✨"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(tr("키워드: ${x.card.keyword}", "Keywords: ${x.card.keyword}"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text(if (x.reversed) x.card.reversed else x.card.upright, style = MaterialTheme.typography.bodySmall)
                Text("💡 ${x.card.advice}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun CardBack(modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .aspectRatio(0.62f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF6E3F95), Color(0xFF241238))))
            .border(2.dp, Gold, shape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🌙", fontSize = 26.sp)
            Text("✦", color = Gold, fontSize = 18.sp)
            Text(tr("터치", "Tap"), color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
private fun CardFace(d: Tarot.Draw, modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .aspectRatio(0.62f)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF4D6), Color(0xFFF2C984))))
            .border(2.dp, Color(0xFFC98E48), shape)
            .rotate(if (d.reversed) 180f else 0f),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 10.dp),
        ) {
            Text(d.card.roman, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(d.card.emoji, fontSize = 44.sp)
            Text(d.card.name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

// ── 🐯 띠별 운세 ─────────────────────────────────────────────

@Composable
fun ZodiacSection(chart: SajuChart) {
    val today = LocalDate.now()
    // 달력 기준: 1~10월은 올해, 11~12월은 다가오는 새해의 띠별 운세
    val nextYear = Detail.fortuneYearOf(today)
    // 0 = 오늘, 그 외 = 연도
    var mode by rememberSaveable { mutableIntStateOf(0) }
    val list = remember(mode, today) { if (mode == 0) Zodiac.daily(today) else Zodiac.yearly(mode) }
    val mine = chart.year.branch

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tr("🐯 띠별 운세", "🐯 Zodiac fortunes"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text(tr("오늘", "Today")) })
                FilterChip(selected = mode == nextYear, onClick = { mode = nextYear }, label = { Text(tr("${nextYear}년", "$nextYear")) })
            }
            Text(
                tr("가족·친구의 띠도 찾아보세요. 내 띠(${Explain.animalEmoji(mine)} ${mine.animal}띠)는 맨 위에 보여 드려요.", "Look up family and friends' signs too. Your sign (${Explain.animalEmoji(mine)} ${mine.animalEn}) is shown at the top."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val ordered = list.sortedBy { if (it.branch == mine) -1 else it.branch.ordinal }
            ordered.forEach { f ->
                val isMine = f.branch == mine
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMine) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(Explain.animalEmoji(f.branch), fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                            Column(Modifier.widthIn(min = 92.dp)) {
                                Text(
                                    tr("${f.branch.animal}띠", f.branch.animalEn) + if (isMine) tr(" (나)", " (me)") else "",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    Zodiac.birthYears(f.branch, today.year, 4).joinToString("·") { (it % 100).toString().padStart(2, '0') } + tr("년생", ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(f.score / 100f)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                            Text(
                                tr("${f.score}점", "${f.score} pts"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                        Text(f.text, style = MaterialTheme.typography.bodyMedium)
                        Text(f.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
