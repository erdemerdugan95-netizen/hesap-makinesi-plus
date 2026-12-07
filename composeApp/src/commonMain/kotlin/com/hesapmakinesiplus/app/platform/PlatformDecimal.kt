package com.hesapmakinesiplus.app.platform

/**
 * High-precision decimal contract for sharing calculation accuracy across Android
 * (java.math.BigDecimal with MathContext.DECIMAL128) and future iOS targets
 * (com.ionspin.kotlin:bignum with 34-digit ROUND_HALF_TO_EVEN) without Double fallback.
 */
interface PlatformDecimal {
    operator fun plus(other: PlatformDecimal): PlatformDecimal
    operator fun minus(other: PlatformDecimal): PlatformDecimal
    operator fun times(other: PlatformDecimal): PlatformDecimal
    operator fun div(other: PlatformDecimal): PlatformDecimal
    operator fun unaryMinus(): PlatformDecimal
    fun abs(): PlatformDecimal
    fun powInt(exponent: Int): PlatformDecimal
    operator fun compareTo(other: PlatformDecimal): Int
    fun isZero(): Boolean
    fun isWholeNumber(): Boolean
    fun toIntOrNull(): Int?
    fun toDouble(): Double
    fun toPlainString(): String
    fun toCleanedPlainString(): String
}

interface PlatformDecimalFactory {
    val zero: PlatformDecimal
    val one: PlatformDecimal
    fun fromString(raw: String): PlatformDecimal?
    fun fromDouble(value: Double): PlatformDecimal
}
