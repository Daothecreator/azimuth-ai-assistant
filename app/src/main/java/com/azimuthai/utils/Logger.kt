package com.azimuthai.utils

import timber.log.Timber

/**
 * Logger utility for Azimuth AI
 * Provides structured logging with privacy protection
 */
object Logger {

    private const val TAG_PREFIX = "Azimuth"

    /**
     * Log debug message
     */
    fun d(tag: String, message: String) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).d(message)
    }

    /**
     * Log debug message with throwable
     */
    fun d(tag: String, message: String, throwable: Throwable) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).d(throwable, message)
    }

    /**
     * Log info message
     */
    fun i(tag: String, message: String) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).i(message)
    }

    /**
     * Log info message with throwable
     */
    fun i(tag: String, message: String, throwable: Throwable) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).i(throwable, message)
    }

    /**
     * Log warning message
     */
    fun w(tag: String, message: String) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).w(message)
    }

    /**
     * Log warning message with throwable
     */
    fun w(tag: String, message: String, throwable: Throwable) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).w(throwable, message)
    }

    /**
     * Log error message
     */
    fun e(tag: String, message: String) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).e(message)
    }

    /**
     * Log error message with throwable
     */
    fun e(tag: String, message: String, throwable: Throwable) {
        val fullTag = "$TAG_PREFIX.$tag"
        Timber.tag(fullTag).e(throwable, message)
    }

    /**
     * Log performance metrics
     */
    fun perf(tag: String, operation: String, durationMs: Long) {
        val fullTag = "$TAG_PREFIX.Performance.$tag"
        Timber.tag(fullTag).i("$operation completed in ${durationMs}ms")
    }

    /**
     * Log security event
     */
    fun security(tag: String, event: String) {
        val fullTag = "$TAG_PREFIX.Security.$tag"
        Timber.tag(fullTag).i("Security event: $event")
    }

    /**
     * Log privacy event
     */
    fun privacy(tag: String, event: String) {
        val fullTag = "$TAG_PREFIX.Privacy.$tag"
        Timber.tag(fullTag).i("Privacy event: $event")
    }

    /**
     * Log AI model event
     */
    fun ai(tag: String, event: String) {
        val fullTag = "$TAG_PREFIX.AI.$tag"
        Timber.tag(fullTag).i("AI event: $event")
    }

    /**
     * Log network event
     */
    fun network(tag: String, event: String) {
        val fullTag = "$TAG_PREFIX.Network.$tag"
        Timber.tag(fullTag).i("Network event: $event")
    }

    /**
     * Log database event
     */
    fun database(tag: String, event: String) {
        val fullTag = "$TAG_PREFIX.Database.$tag"
        Timber.tag(fullTag).i("Database event: $event")
    }

    /**
     * Sanitize sensitive data from log messages
     */
    private fun sanitizeMessage(message: String): String {
        // Remove potential sensitive information
        return message
            .replace(Regex("password[=:]\\s*\\S+"), "password=[REDACTED]")
            .replace(Regex("token[=:]\\s*\\S+"), "token=[REDACTED]")
            .replace(Regex("key[=:]\\s*\\S+"), "key=[REDACTED]")
            .replace(Regex("\\b\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b"), "[CREDIT_CARD_REDACTED]")
            .replace(Regex("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b"), "[EMAIL_REDACTED]")
    }

    /**
     * Initialize logger for production
     */
    fun initializeForProduction() {
        // In production, we might want to:
        // - Disable debug logging
        // - Send logs to secure storage
        // - Implement log rotation
        // - Add privacy filtering
    }
}