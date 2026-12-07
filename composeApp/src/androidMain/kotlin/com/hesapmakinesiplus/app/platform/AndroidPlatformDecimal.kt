package com.hesapmakinesiplus.app.platform

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Android implementation preserving exact existing java.math.BigDecimal and
 * MathContext.DECIMAL128 / 28-digit HALF_UP cleaning semantics.
 */
class AndroidPlatformDecimal(val value: BigDecimal) : PlatformDecimal {

    override operator fun plus(other: PlatformDecimal): PlatformDecimal =
        AndroidPlatformDecimal(value.add((other as AndroidPlatformDecimal).value, MC_DECIMAL128))

    override operator fun minus(other: PlatformDecimal): PlatformDecimal =
        AndroidPlatformDecimal(value.subtract((other as AndroidPlatformDecimal).value, MC_DECIMAL128))

    override operator fun times(other: PlatformDecimal): PlatformDecimal =
        AndroidPlatformDecimal(value.multiply((other as AndroidPlatformDecimal).value, MC_DECIMAL128))

    override operator fun div(other: PlatformDecimal): PlatformDecimal =
        AndroidPlatformDecimal(value.divide((other as AndroidPlatformDecimal).value, MC_DECIMAL128))

    override operator fun unaryMinus(): PlatformDecimal =
        AndroidPlatformDecimal(value.negate())

    override fun abs(): PlatformDecimal =
        AndroidPlatformDecimal(value.abs())

    override fun powInt(exponent: Int): PlatformDecimal =
        AndroidPlatformDecimal(value.pow(exponent, MC_DECIMAL128))

    override operator fun compareTo(other: PlatformDecimal): Int =
        value.compareTo((other as AndroidPlatformDecimal).value)

    override fun isZero(): Boolean = value.compareTo(BigDecimal.ZERO) == 0

    override fun isWholeNumber(): Boolean = value.stripTrailingZeros().scale() <= 0

    override fun toIntOrNull(): Int? = runCatching { value.intValueExact() }.getOrNull()

    override fun toDouble(): Double = value.toDouble()

    override fun toPlainString(): String = value.toPlainString()

    override fun toCleanedPlainString(): String {
        if (value.abs() < ZERO_SNAP_THRESHOLD) return "0"
        val rounded = value.round(MC_CLEAN_28)
        val stripped = rounded.stripTrailingZeros()
        return if (stripped.compareTo(BigDecimal.ZERO) == 0) "0" else stripped.toPlainString()
    }

    override fun equals(other: Any?): Boolean =
        other is AndroidPlatformDecimal && value.compareTo(other.value) == 0

    override fun hashCode(): Int = value.stripTrailingZeros().hashCode()

    companion object {
        val MC_DECIMAL128: MathContext = MathContext.DECIMAL128
        val MC_CLEAN_28: MathContext = MathContext(28, RoundingMode.HALF_UP)
        private val ZERO_SNAP_THRESHOLD = BigDecimal("1E-13")
    }
}

object AndroidPlatformDecimalFactory : PlatformDecimalFactory {
    override val zero: PlatformDecimal = AndroidPlatformDecimal(BigDecimal.ZERO)
    override val one: PlatformDecimal = AndroidPlatformDecimal(BigDecimal.ONE)

    override fun fromString(raw: String): PlatformDecimal? =
        raw.trim().toBigDecimalOrNull()?.let(::AndroidPlatformDecimal)

    override fun fromDouble(value: Double): PlatformDecimal =
        AndroidPlatformDecimal(BigDecimal.valueOf(value))
}
