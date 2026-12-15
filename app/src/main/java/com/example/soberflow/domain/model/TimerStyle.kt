package com.example.soberflow.domain.model

/**
 * Defines the visual clock/timer styles available in SoberFlow (HU-27).
 */
enum class TimerStyle {
    DIGITAL_STANDARD,
    CIRCULAR_PROGRESS,
    MINIMALIST;

    companion object {
        fun fromString(value: String?): TimerStyle {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: DIGITAL_STANDARD
        }
    }
}
