package com.gracekim.saju.core

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/** In English mode no Korean letters (Hangul) may appear in any generated text. Hanja is allowed. */
class EnglishTest {
    private val hangul = Regex("[\\uAC00-\\uD7A3\\u3131-\\u318E]")

    private fun chart(y: Int, m: Int, d: Int, h: Int?, g: Gender) =
        SajuCalculator.calculate(BirthInput("", g, CalendarType.SOLAR, y, m, d, false, h?.let { LocalTime.of(it, 0) }))

    private fun check(label: String, text: Any?) {
        val s = text.toString()
        hangul.find(s)?.let { fail("$label contains Korean near '${s.substring((it.range.first - 30).coerceAtLeast(0), (it.range.first + 30).coerceAtMost(s.length))}'") }
    }

    @AfterTest
    fun reset() { I18n.lang = Lang.KO }

    @Test
    fun `english mode has no hangul`() {
        I18n.lang = Lang.EN
        val charts = listOf(
            chart(1995, 3, 15, 14, Gender.FEMALE), chart(1988, 11, 2, 6, Gender.MALE), chart(2001, 7, 21, null, Gender.FEMALE),
            chart(1972, 1, 30, 23, Gender.MALE), chart(1964, 5, 5, 11, Gender.MALE), chart(1999, 12, 31, 18, Gender.FEMALE),
        )
        for (s in Stem.entries) {
            check("stem", listOf(s.label, Explain.stemImage(s), Explain.persona(s), Interpretation.dayMaster(s), Detail.deepPersona(s)))
        }
        for (b in Branch.entries) check("branch", listOf(b.label, b.animalLabel, Explain.season(b), Explain.animalPersonality(b)))
        for (e in Element.entries) check("element", listOf(e.label, Explain.element(e), Interpretation.elementAdvice(e), Interpretation.elementExcess(e)))
        for (g in TenGod.entries) {
            check("god", listOf(g.label, Explain.tenGodShort(g), Explain.tenGodExplain(g), Explain.daeunMeaning(g), Interpretation.tenGodMeaning(g),
                Interpretation.yearlyFortune(g), Detail.spousePalace(g), Detail.socialPalace(g), Detail.yearAreas(g), Detail.monthText(g),
                Detail.daeunAreas(g), Detail.dailyTodo(g), CompatibilityDetail.partnerRole(g), YearReport.keyword(g)))
        }
        for (gr in Detail.TenGroup.entries) check("group", listOf(gr.title, gr.ability, gr.meaning, gr.many, gr.some, gr.none))
        for (i in 0..5) check("status", Explain.elementStatus(i))
        for (i in 0..3) check("role", Explain.pillarRole(i))
        check("glossary", Explain.glossary)
        check("gender", Gender.entries.map { it.label })
        check("tarot", Tarot.cards)

        val start = LocalDate.of(2026, 1, 1)
        for (c in charts) {
            check("chart", c.pillars.map { it.label })
            check("lunar", c.lunarDate)
            check("summary", Interpretation.overallSummary(c))
            check("strength", listOf(Interpretation.strength(c), Explain.strengthFriendly(c)))
            check("lucky", Detail.lucky(c))
            check("groups", Detail.tenGroupCounts(c).keys.map { it.title })
            for (col in 0..3) for (st in listOf(true, false)) check("char", Explain.charDetail(c, col, st))
            for (d in 0 until 400 step 3) {
                val date = start.plusDays(d.toLong())
                check("daily $date", DailyFortune.of(c, date))
                check("dailyDetail $date", DailyDetail.of(c, date))
            }
            for (y in 2024..2028) check("year $y", YearReport.build(c, y, y - c.solarDate.year + 1))
            for (m in 1..12) check("month $m", MonthGuide.of(c, YearMonth.of(2026, m)))
            for (other in charts) {
                check("compat", Compatibility.analyze(c, other))
                check("compatDetail", CompatibilityDetail.analyze(c, other))
            }
        }
        for (d in 0 until 60) check("zodiac", Zodiac.daily(start.plusDays(d.toLong())))
        for (y in 2024..2030) check("zodiacYear", Zodiac.yearly(y))
        assertTrue(Tarot.cards.size == 22)
    }
}
