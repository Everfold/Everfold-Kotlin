package com.everfold.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {
    @Test
    fun fromLanguageTagMapsSupportedTagsAndRegionalVariants() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromLanguageTag(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromLanguageTag("  "))
        assertEquals(AppLanguage.SIMPLIFIED_CHINESE, AppLanguage.fromLanguageTag("zh-Hans"))
        assertEquals(AppLanguage.SIMPLIFIED_CHINESE, AppLanguage.fromLanguageTag("zh-Hans-CN"))
        assertEquals(AppLanguage.SIMPLIFIED_CHINESE, AppLanguage.fromLanguageTag("zh_CN"))
        assertEquals(AppLanguage.TRADITIONAL_CHINESE, AppLanguage.fromLanguageTag("zh-Hant"))
        assertEquals(AppLanguage.TRADITIONAL_CHINESE, AppLanguage.fromLanguageTag("zh-Hant-TW"))
        assertEquals(AppLanguage.TRADITIONAL_CHINESE, AppLanguage.fromLanguageTag("zh-HK"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromLanguageTag("en-US"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromLanguageTag("ja-JP"))
    }
}
