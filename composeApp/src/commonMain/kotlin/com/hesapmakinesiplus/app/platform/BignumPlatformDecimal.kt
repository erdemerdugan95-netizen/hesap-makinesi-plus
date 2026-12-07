package com.hesapmakinesiplus.app.platform

import com.ionspin.kotlin.bignum.decimal.BigDecimal as BignumDecimal
import com.ionspin.kotlin.bignum.decimal.DecimalMode
import com.ionspin.kotlin.bignum.decimal.RoundingMode as BignumRoundingMode

/**
 * Pure Kotlin Multiplatform high-precision decimal implementation powered by `com.ionspin.kotlin:bignum:0.4.0`.
 * Configured to mirror Android's `java.math.BigDecimal` (`MathContext.DECIMAL128`: 34 significant digits,
 * `HALF_EVEN` rounding) and 28-digit `HALF_UP` display cleaning with `1E-13` near-zero snapping.
 */
class BignumPlatformDecimal(val value: BignumDecimal) : PlatformDecimal {

    override operator fun plus(other: PlatformDecimal): PlatformDecimal =
        BignumPlatformDecimal(value.add((other as BignumPlatformDecimal).value, DECIMAL128_MODE))

    override operator fun minus(other: PlatformDecimal): PlatformDecimal =
        BignumPlatformDecimal(value.subtract((other as BignumPlatformDecimal).value, DECIMAL128_MODE))

    override operator fun times(other: PlatformDecimal): PlatformDecimal =
        BignumPlatformDecimal(value.multiply((other as BignumPlatformDecimal).value, DECIMAL128_MODE))

    override operator fun div(other: PlatformDecimal): PlatformDecimal =
        BignumPlatformDecimal(value.divide((other as BignumPlatformDecimal).value, DECIMAL128_MODE))

    override operator fun unaryMinus(): PlatformDecimal =
        BignumPlatformDecimal(value.negate())

    override fun abs(): PlatformDecimal =
        BignumPlatformDecimal(value.abs())

    override fun powInt(exponent: Int): PlatformDecimal {
        if (exponent == 0) return BignumPlatformDecimal(BignumDecimal.ONE)
        if (value.isZero()) {
            if (exponent < 0) throw ArithmeticException("Division by zero")
            return BignumPlatformDecimal(BignumDecimal.ZERO)
        }
        val absExp = if (exponent < 0) -exponent.toLong() else exponent.toLong()
        var result = BignumDecimal.ONE
        var base = value
        var e = absExp
        while (e > 0L) {
            if ((e and 1L) == 1L) {
                result = result.multiply(base, DECIMAL128_MODE)
            }
            e = e shr 1
            if (e > 0L) {
                base = base.multiply(base, DECIMAL128_MODE)
            }
        }
        if (exponent < 0) {
            result = BignumDecimal.ONE.divide(result, DECIMAL128_MODE)
        }
        return BignumPlatformDecimal(result.roundSignificand(DECIMAL128_MODE))
    }

    override operator fun compareTo(other: PlatformDecimal): Int =
        value.compareTo((other as BignumPlatformDecimal).value)

    override fun isZero(): Boolean = value.isZero()

    override fun isWholeNumber(): Boolean = value.isWholeNumber()

    override fun toIntOrNull(): Int? {
        if (!value.isWholeNumber()) return null
        val asLong = runCatching { value.longValue(exactRequired = true) }.getOrNull() ?: return null
        return if (asLong in Int.MIN_VALUE..Int.MAX_VALUE) asLong.toInt() else null
    }

    override fun toDouble(): Double =
        runCatching { value.toPlainString().toDouble() }.getOrElse { Double.POSITIVE_INFINITY * value.signum() }

    override fun toPlainString(): String = value.toPlainString()

    override fun toCleanedPlainString(): String {
        if (value.isZero() || value.abs() < ZERO_SNAP_THRESHOLD) return "0"
        val rounded = if (value.numberOfDecimalDigits() > 28L || value.precision > 28L) {
            value.roundSignificand(CLEAN_28_MODE)
        } else {
            value
        }
        if (rounded.isZero()) return "0"
        return stripTrailingZerosPlain(rounded.toPlainString())
    }

    override fun equals(other: Any?): Boolean =
        other is BignumPlatformDecimal && value.compareTo(other.value) == 0

    override fun hashCode(): Int = stripTrailingZerosPlain(value.toPlainString()).hashCode()

    companion object {
        val DECIMAL128_MODE = DecimalMode(
            decimalPrecision = 34L,
            roundingMode = BignumRoundingMode.ROUND_HALF_TO_EVEN
        )
        val CLEAN_28_MODE = DecimalMode(
            decimalPrecision = 28L,
            roundingMode = BignumRoundingMode.ROUND_HALF_AWAY_FROM_ZERO
        )
        private val ZERO_SNAP_THRESHOLD = BignumDecimal.parseString("1E-13")

        internal fun stripTrailingZerosPlain(plain: String): String {
            if (!plain.contains('.')) return if (plain == "-0") "0" else plain
            var end = plain.length
            while (end > 0 && plain[end - 1] == '0') {
                end--
            }
            if (end > 0 && plain[end - 1] == '.') {
                end--
            }
            val result = plain.substring(0, end)
            return if (result.isEmpty() || result == "-" || result == "-0") "0" else result
        }
    }
}

object BignumPlatformDecimalFactory : PlatformDecimalFactory {
    override val zero: PlatformDecimal = BignumPlatformDecimal(BignumDecimal.ZERO)
    override val one: PlatformDecimal = BignumPlatformDecimal(BignumDecimal.ONE)

    override fun fromString(raw: String): PlatformDecimal? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val normalized = trimmed.replace('e', 'E').let {
                if (it.startsWith("+")) it.substring(1) else it
            }
            BignumPlatformDecimal(BignumDecimal.parseString(normalized))
        }.getOrNull()
    }

    override fun fromDouble(value: Double): PlatformDecimal {
        if (value.isNaN() || value.isInfinite()) {
            throw ArithmeticException("Non-finite double: $value")
        }
        if (value == 0.0) return zero
        return fromString(value.toString())
            ?: BignumPlatformDecimal(BignumDecimal.tryFromDouble(value, exactRequired = false))
    }
}
