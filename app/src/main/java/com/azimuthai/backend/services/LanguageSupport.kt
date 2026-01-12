package com.azimuthai.backend.services

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import com.azimuthai.AzimuthApplication
import com.azimuthai.utils.Logger
import java.util.*

/**
 * Language support manager for multi-language AI interactions
 */
object LanguageSupport {
    
    // Supported languages
    enum class Language(
        val code: String,
        val displayName: String,
        val systemPrompt: String
    ) {
        ENGLISH(
            "en",
            "English",
            "You are a helpful AI assistant. Please respond in English."
        ),
        RUSSIAN(
            "ru",
            "Русский",
            "Вы - полезный ИИ-ассистент. Пожалуйста, отвечайте на русском языке."
        ),
        SPANISH(
            "es",
            "Español",
            "Eres un asistente de IA útil. Por favor, responde en español."
        ),
        FRENCH(
            "fr",
            "Français",
            "Vous êtes un assistant IA utile. Veuillez répondre en français."
        ),
        GERMAN(
            "de",
            "Deutsch",
            "Sie sind ein hilfreicher KI-Assistent. Bitte antworten Sie auf Deutsch."
        ),
        CHINESE(
            "zh",
            "中文",
            "您是一个有用的AI助手。请用中文回复。"
        ),
        JAPANESE(
            "ja",
            "日本語",
            "あなたは役立つAIアシスタントです。日本語で答えてください。"
        )
    }
    
    /**
     * Get current system language
     */
    fun getCurrentLanguage(): Language {
        val context = AzimuthApplication.appContext
        val locale = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
        
        return when (locale.language) {
            "ru" -> Language.RUSSIAN
            "es" -> Language.SPANISH
            "fr" -> Language.FRENCH
            "de" -> Language.GERMAN
            "zh" -> Language.CHINESE
            "ja" -> Language.JAPANESE
            else -> Language.ENGLISH
        }
    }
    
    /**
     * Get system prompt for current language
     */
    fun getSystemPrompt(language: Language = getCurrentLanguage()): String {
        return language.systemPrompt
    }
    
    /**
     * Create localized system prompt
     */
    fun createLocalizedSystemPrompt(
        basePrompt: String,
        language: Language = getCurrentLanguage()
    ): String {
        return """
            ${language.systemPrompt}
            
            Основные инструкции:
            $basePrompt
            
            Важно: Отвечайте строго на ${language.displayName} языке.
            Используйте формальный или полуформальный стиль общения.
            Будьте полезны, точны и вежливы.
        """.trimIndent()
    }
    
    /**
     * Detect language from text
     */
    fun detectLanguage(text: String): Language {
        // Simple language detection based on character patterns
        return when {
            // Russian Cyrillic characters
            text.matches(".*[а-яА-ЯёЁ].*") -> Language.RUSSIAN
            // Chinese characters
            text.matches(".*[\u4e00-\u9fff].*") -> Language.CHINESE
            // Japanese characters
            text.matches(".*[\u3040-\u309f\u30a0-\u30ff].*") -> Language.JAPANESE
            // Spanish special characters
            text.matches(".*[áéíóúñüÁÉÍÓÚÑÜ].*") -> Language.SPANISH
            // French special characters
            text.matches(".*[àâäéèêëîïôöùûüçÀÂÄÉÈÊËÎÏÔÖÙÛÜÇ].*") -> Language.FRENCH
            // German special characters
            text.matches(".*[äöüßÄÖÜẞ].*") -> Language.GERMAN
            // Default to English
            else -> Language.ENGLISH
        }
    }
    
    /**
     * Format message for multilingual support
     */
    fun formatMessageForLanguage(
        message: String,
        targetLanguage: Language
    ): String {
        return when (targetLanguage) {
            Language.RUSSIAN -> {
                // Add Russian language markers if needed
                if (!message.contains("[RU]") && !message.contains("[EN]")) {
                    "[RU] $message"
                } else {
                    message
                }
            }
            else -> message
        }
    }
    
    /**
     * Get language-specific formatting
     */
    fun getLanguageFormatting(language: Language): LanguageFormatting {
        return when (language) {
            Language.RUSSIAN -> LanguageFormatting(
                decimalSeparator = ',',
                thousandsSeparator = ' ',
                dateFormat = "dd.MM.yyyy",
                timeFormat = "HH:mm:ss",
                currencySymbol = "₽",
                textDirection = TextDirection.LEFT_TO_RIGHT
            )
            else -> LanguageFormatting(
                decimalSeparator = '.',
                thousandsSeparator = ',',
                dateFormat = "yyyy-MM-dd",
                timeFormat = "HH:mm:ss",
                currencySymbol = "$",
                textDirection = TextDirection.LEFT_TO_RIGHT
            )
        }
    }
    
    /**
     * Switch app language
     */
    fun switchLanguage(languageCode: String, context: Context = AzimuthApplication.appContext) {
        try {
            Logger.d("LanguageSupport", "Switching language to: $languageCode")
            
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            
            val resources = context.resources
            val configuration = resources.configuration
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN_MR1) {
                configuration.setLocale(locale)
            } else {
                @Suppress("DEPRECATION")
                configuration.locale = locale
            }
            
            @Suppress("DEPRECATION")
            resources.updateConfiguration(configuration, resources.displayMetrics)
            
            Logger.d("LanguageSupport", "Language switched successfully")
            
        } catch (e: Exception) {
            Logger.e("LanguageSupport", "Failed to switch language", e)
        }
    }
    
    /**
     * Get available languages
     */
    fun getAvailableLanguages(): List<Language> {
        return Language.values().toList()
    }
    
    /**
     * Check if language is supported
     */
    fun isLanguageSupported(languageCode: String): Boolean {
        return Language.values().any { it.code == languageCode }
    }
}

/**
 * Language-specific formatting options
 */
data class LanguageFormatting(
    val decimalSeparator: Char,
    val thousandsSeparator: Char,
    val dateFormat: String,
    val timeFormat: String,
    val currencySymbol: String,
    val textDirection: TextDirection
)

/**
 * Text direction enum
 */
enum class TextDirection {
    LEFT_TO_RIGHT,
    RIGHT_TO_LEFT
}

/**
 * Extension functions for language support
 */
fun String.localizeNumber(language: LanguageSupport.Language): String {
    val formatting = LanguageSupport.getLanguageFormatting(language)
    return this.replace('.', formatting.decimalSeparator)
        .replace(',', formatting.thousandsSeparator)
}

fun String.localizeDate(language: LanguageSupport.Language): String {
    // Simple date localization
    return this // In real implementation, use proper date formatting
}

fun String.toLocalizedCurrency(language: LanguageSupport.Language): String {
    val formatting = LanguageSupport.getLanguageFormatting(language)
    return "${this} ${formatting.currencySymbol}"
}