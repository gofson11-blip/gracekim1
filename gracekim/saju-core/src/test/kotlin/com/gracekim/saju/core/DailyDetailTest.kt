package com.gracekim.saju.core

import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DailyDetailTest {
    private val chart = SajuCalculator.calculate(
        BirthInput(gender = Gender.FEMALE, calendarType = CalendarType.SOLAR, year = 1990, month = 5, day = 15, time = LocalTime.of(10, 0))
    )

    @Test
    fun `상세 운세 구성`() {
        val start = LocalDate.of(2026, 12, 1)
        repeat(60) { i ->
            val d = DailyDetail.of(chart, start.plusDays(i.toLong()))
            assertEquals(listOf("오전", "오후", "저녁"), d.periods.map { it.name })
            assertTrue(d.periods.all { it.stars in 1..5 && it.text.isNotBlank() })
            assertTrue(d.love.isNotBlank() && d.money.isNotBlank() && d.work.isNotBlank())
            assertEquals(3, d.luckyItems.size)
            assertTrue(d.avoid.isNotEmpty())
            assertEquals(3, d.goodZodiac.size) // 육합 1 + 삼합 2
            assertEquals(2, d.cautionZodiac.size) // 충 1 + 원진 1
            assertTrue(d.goodZodiac.none { it in d.cautionZodiac })
        }
    }

    @Test
    fun `오일에는 양띠와 잘 맞고 쥐띠를 조심`() {
        // 2000-01-01 무오일 → 오(말) 일: 미(양)와 육합, 자(쥐)와 충
        val d = DailyDetail.of(chart, LocalDate.of(2000, 1, 1))
        assertTrue("양띠" in d.goodZodiac)
        assertTrue("쥐띠" in d.cautionZodiac)
    }
}
