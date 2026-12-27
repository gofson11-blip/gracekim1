package com.gracekim.saju.data

import android.content.Context

/**
 * 광고를 보고 연 상세 풀이를 기억합니다 (휴대폰 안에만 저장).
 * 한 번 열면 같은 사람·같은 항목은 다시 광고를 보지 않아도 됩니다.
 */
class UnlockStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("saju_unlock", Context.MODE_PRIVATE)

    fun isUnlocked(key: String): Boolean =
        (prefs.getStringSet(KEY_SET, emptySet()) ?: emptySet()).contains(key)

    fun unlock(key: String) {
        val set = (prefs.getStringSet(KEY_SET, emptySet()) ?: emptySet()).toMutableSet()
        set.add(key)
        prefs.edit().putStringSet(KEY_SET, set).apply()
    }

    companion object {
        private const val KEY_SET = "unlocked"

        /** 신년운세 12개월 운세: 사람 + 해 */
        fun yearMonths(personKey: String, year: Int) = "year12#$year#$personKey"

        /** 전체 대운 풀이: 사람 */
        fun allDaeun(personKey: String) = "daeunAll#$personKey"
    }
}
