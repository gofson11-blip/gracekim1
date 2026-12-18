package com.gracekim.saju.core

/** 화면에 보여 줄 언어. 앱 시작 시 기기 언어에 맞춰 정합니다. */
enum class Lang { KO, EN }

object I18n {
    @Volatile
    var lang: Lang = Lang.KO

    val isEn: Boolean get() = lang == Lang.EN
}

/** 현재 언어에 맞는 문구를 고릅니다. */
fun t(ko: String, en: String): String = if (I18n.isEn) en else ko
