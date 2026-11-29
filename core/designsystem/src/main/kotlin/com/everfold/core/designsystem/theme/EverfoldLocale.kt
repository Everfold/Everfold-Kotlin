package com.everfold.core.designsystem.theme

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.everfold.core.model.AppLanguage
import java.util.Locale

fun readSystemAppLanguage(context: Context): AppLanguage {
    val locales =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)?.applicationLocales
        } else {
            null
        }
    return if (locales == null || locales.isEmpty) {
        AppLanguage.SYSTEM
    } else {
        AppLanguage.fromLanguageTag(locales[0]?.toLanguageTag())
    }
}

fun applySystemAppLanguage(
    context: Context,
    language: AppLanguage,
) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val localeManager = context.getSystemService(LocaleManager::class.java) ?: return
    val targetLocales =
        if (language == AppLanguage.SYSTEM) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(language.languageTag)
        }
    if (localeManager.applicationLocales != targetLocales) {
        localeManager.applicationLocales = targetLocales
    }
}

@Composable
internal fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val baseResources = LocalResources.current

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(language) {
            applySystemAppLanguage(baseContext, language)
        }
    }

    val (targetConfig, targetResources) =
        remember(language, baseContext, baseConfig, baseResources) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || language == AppLanguage.SYSTEM) {
                baseConfig to baseResources
            } else {
                val locale = Locale.forLanguageTag(language.languageTag)
                val config =
                    Configuration(baseConfig).apply {
                        setLocale(locale)
                        setLayoutDirection(locale)
                    }
                val localizedResources = baseContext.createConfigurationContext(config).resources
                config to localizedResources
            }
        }

    CompositionLocalProvider(
        LocalConfiguration provides targetConfig,
        LocalResources provides targetResources,
        content = content,
    )
}
