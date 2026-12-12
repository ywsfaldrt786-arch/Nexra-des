package com.nexra.desktop.util

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.unit.LayoutDirection
import com.nexra.desktop.data.model.AppLanguage
import java.util.Locale

object LocaleHelper {

    fun resolveLocale(language: AppLanguage, systemLocale: Locale = Locale.getDefault()): Locale {
        return when (language) {
            AppLanguage.SYSTEM -> systemLocale
            AppLanguage.ENGLISH -> Locale("en")
            AppLanguage.ARABIC -> Locale("ar")
        }
    }

    fun resolveLayoutDirection(locale: Locale): LayoutDirection {
        val isRtl = android.text.TextUtils.getLayoutDirectionFromLocale(locale) ==
            android.view.View.LAYOUT_DIRECTION_RTL
        return if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    fun createLocalizedContext(base: Context, language: AppLanguage): Context {
        if (language == AppLanguage.SYSTEM) return base
        val targetLocale = resolveLocale(language)
        Locale.setDefault(targetLocale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(targetLocale)
        config.setLayoutDirection(targetLocale)
        return base.createConfigurationContext(config)
    }
}
