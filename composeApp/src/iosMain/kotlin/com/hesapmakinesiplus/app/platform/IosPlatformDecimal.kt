package com.hesapmakinesiplus.app.platform

import com.hesapmakinesiplus.app.domain.engine.MultiplatformNumberFormatter

/**
 * iOS `PlatformDecimalFactory` backed by `BignumPlatformDecimalFactory`
 * (`com.ionspin.kotlin:bignum:0.4.0`, 34 significant digits, `ROUND_HALF_TO_EVEN`).
 */
object IosPlatformDecimalFactory : PlatformDecimalFactory by BignumPlatformDecimalFactory

internal val IosNumberFormatterDelegate = MultiplatformNumberFormatter(IosPlatformDecimalFactory)
