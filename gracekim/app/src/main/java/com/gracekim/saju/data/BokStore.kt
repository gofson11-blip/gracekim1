package com.gracekim.saju.data

import android.content.Context
import java.time.LocalDate
import java.time.YearMonth

/** 복주머니 출석 체크 상태 (휴대폰 안에만 저장) */
class BokStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("saju_bok", Context.MODE_PRIVATE)

    data class State(
        val count: Int,
        val streak: Int,
        val checkedToday: Boolean,
        val adUsedToday: Boolean,
    )

    fun state(today: LocalDate = LocalDate.now()): State {
        val day = today.toEpochDay()
        val last = prefs.getLong(KEY_LAST_CHECK, Long.MIN_VALUE)
        val streak = prefs.getInt(KEY_STREAK, 0)
        return State(
            count = prefs.getInt(KEY_COUNT, 0),
            streak = if (last == day || last == day - 1) streak else 0,
            checkedToday = last == day,
            adUsedToday = prefs.getLong(KEY_LAST_AD, Long.MIN_VALUE) == day,
        )
    }

    /** 출석 체크. 받은 복주머니 수를 돌려줍니다 (이미 했으면 0). 7일 연속마다 보너스 3개. */
    fun checkIn(today: LocalDate = LocalDate.now()): Int {
        val day = today.toEpochDay()
        val last = prefs.getLong(KEY_LAST_CHECK, Long.MIN_VALUE)
        if (last == day) return 0
        val streak = if (last == day - 1) prefs.getInt(KEY_STREAK, 0) + 1 else 1
        val gained = 1 + if (streak % 7 == 0) 3 else 0
        prefs.edit()
            .putLong(KEY_LAST_CHECK, day)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_COUNT, prefs.getInt(KEY_COUNT, 0) + gained)
            .apply()
        return gained
    }

    /** 광고 보상: 하루 한 번 2개 */
    fun adReward(today: LocalDate = LocalDate.now()): Int {
        val day = today.toEpochDay()
        if (prefs.getLong(KEY_LAST_AD, Long.MIN_VALUE) == day) return 0
        prefs.edit()
            .putLong(KEY_LAST_AD, day)
            .putInt(KEY_COUNT, prefs.getInt(KEY_COUNT, 0) + 2)
            .apply()
        return 2
    }

    /** [personKey] 사람의 [ym] 처방전이 열려 있는지 (예전 버전에서 연 달은 모두에게 열린 것으로 봅니다) */
    fun isUnlocked(ym: YearMonth, personKey: String): Boolean =
        prefs.getString(KEY_UNLOCKED, "") == ym.toString() ||
            (prefs.getStringSet(KEY_UNLOCKED_SET, emptySet()) ?: emptySet()).contains("$ym#$personKey")

    /** 복주머니 [cost]개로 [personKey] 사람의 이번 달 처방전 열기 */
    fun unlockMonth(ym: YearMonth, personKey: String, cost: Int = COST): Boolean {
        if (isUnlocked(ym, personKey)) return true
        if (!spend(cost)) return false
        val set = (prefs.getStringSet(KEY_UNLOCKED_SET, emptySet()) ?: emptySet())
            .filter { it.startsWith("$ym#") } // 지난 달 기록은 정리
            .toMutableSet()
        set.add("$ym#$personKey")
        prefs.edit().putStringSet(KEY_UNLOCKED_SET, set).apply()
        return true
    }

    /** [personKey] 사람의 [date] 상세 운세가 열려 있는지 */
    fun isDailyUnlocked(date: LocalDate, personKey: String): Boolean =
        (prefs.getStringSet(KEY_DAILY_SET, emptySet()) ?: emptySet()).contains("${date.toEpochDay()}#$personKey")

    /** 복주머니 [cost]개로 [personKey] 사람의 [date] 상세 운세 열기 */
    fun unlockDaily(date: LocalDate, personKey: String, cost: Int = DAILY_COST, today: LocalDate = LocalDate.now()): Boolean {
        if (isDailyUnlocked(date, personKey)) return true
        if (!spend(cost)) return false
        val keep = today.toEpochDay() - 7 // 일주일 지난 기록은 정리
        val set = (prefs.getStringSet(KEY_DAILY_SET, emptySet()) ?: emptySet())
            .filter { (it.substringBefore('#').toLongOrNull() ?: 0L) >= keep }
            .toMutableSet()
        set.add("${date.toEpochDay()}#$personKey")
        prefs.edit().putStringSet(KEY_DAILY_SET, set).apply()
        return true
    }

    /** 복주머니 [n]개 사용. 모자라면 false */
    fun spend(n: Int): Boolean {
        val count = prefs.getInt(KEY_COUNT, 0)
        if (count < n) return false
        prefs.edit().putInt(KEY_COUNT, count - n).apply()
        return true
    }

    companion object {
        const val COST = 3
        private const val KEY_COUNT = "count"
        private const val KEY_STREAK = "streak"
        private const val KEY_LAST_CHECK = "last_check"
        private const val KEY_LAST_AD = "last_ad"
        private const val KEY_UNLOCKED = "unlocked_month"
        private const val KEY_UNLOCKED_SET = "unlocked_people"
        private const val KEY_DAILY_SET = "daily_unlocked"
        const val DAILY_COST = 1
        const val TAROT_COST = 1
        const val TAROT_EXTRA_MAX = 3
    }
}
