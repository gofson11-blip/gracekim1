package com.gracekim.saju.i18n

import android.content.Context
import com.gracekim.saju.core.I18n
import com.gracekim.saju.core.Lang
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 기기 언어가 한국어면 한국어, 그 밖에는 영어로 보여 줍니다. */
object AppLang {
    fun apply(context: Context) {
        val lang = context.resources.configuration.locales[0].language
        I18n.lang = if (lang == "ko") Lang.KO else Lang.EN
    }

    /** 예: 12월 18일 / Dec 18 */
    fun monthDay(date: LocalDate): String =
        if (I18n.isEn) date.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH))
        else date.format(DateTimeFormatter.ofPattern("M월 d일"))
}
