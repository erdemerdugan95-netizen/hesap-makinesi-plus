package com.hesapmakinesiplus.app.domain.model

object CurrencyCatalog {
    val SUPPORTED_CURRENCIES = listOf(
        CurrencyInfo("TRY", "Türk Lirası", "Turkish Lira", "الليرة التركية", "₺", "🇹🇷"),
        CurrencyInfo("USD", "ABD Doları", "US Dollar", "الدولار الأمريكي", "$", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "Euro", "اليورو", "€", "🇪🇺"),
        CurrencyInfo("GBP", "İngiliz Sterlini", "British Pound", "الجنيه الإسترليني", "£", "🇬🇧"),
        CurrencyInfo("CHF", "İsviçre Frangı", "Swiss Franc", "الفرنك السويسري", "CHF", "🇨🇭"),
        CurrencyInfo("JPY", "Japon Yeni", "Japanese Yen", "الين الياباني", "¥", "🇯🇵"),
        CurrencyInfo("SAR", "Suudi Riyali", "Saudi Riyal", "الريال السعودي", "﷼", "🇸🇦"),
        CurrencyInfo("AED", "BAE Dirhemi", "UAE Dirham", "الدرهم الإماراتي", "د.إ", "🇦🇪"),
        CurrencyInfo("CAD", "Kanada Doları", "Canadian Dollar", "الدولار الكندي", "C$", "🇨🇦"),
        CurrencyInfo("AUD", "Avustralya Doları", "Australian Dollar", "الدولار الأسترالي", "A$", "🇦🇺"),
        CurrencyInfo("CNY", "Çin Yuanı", "Chinese Yuan", "اليوان الصيني", "¥", "🇨🇳"),
        CurrencyInfo("RUB", "Rus Rublesi", "Russian Ruble", "الروبل الروسي", "₽", "🇷🇺"),
        CurrencyInfo("AZN", "Azerbaycan Manatı", "Azerbaijani Manat", "المانات الأذربيجاني", "₼", "🇦🇿"),
        CurrencyInfo("QAR", "Katar Riyali", "Qatari Riyal", "الريال القطري", "﷼", "🇶🇦"),
        CurrencyInfo("KWD", "Kuveyt Dinarı", "Kuwaiti Dinar", "الدينار الكويتي", "د.ك", "🇰🇼"),
        CurrencyInfo("SEK", "İsveç Kronu", "Swedish Krona", "الكرونة السويدية", "kr", "🇸🇪"),
        CurrencyInfo("NOK", "Norveç Kronu", "Norwegian Krone", "الكرونة النرويجية", "kr", "🇳🇴"),
        CurrencyInfo("DKK", "Danimarka Kronu", "Danish Krone", "الكرونة الدنماركية", "kr", "🇩🇰"),
        CurrencyInfo("PLN", "Polonya Zlotisi", "Polish Zloty", "الزلوتي البولندي", "zł", "🇵🇱"),
        CurrencyInfo("BGN", "Bulgar Levası", "Bulgarian Lev", "الليف البلغاري", "лв", "🇧🇬"),
        CurrencyInfo("RON", "Rumen Leyi", "Romanian Leu", "الليو الروماني", "lei", "🇷🇴"),
        CurrencyInfo("INR", "Hint Rupisi", "Indian Rupee", "الروبية الهندية", "₹", "🇮🇳"),
        CurrencyInfo("KRW", "Güney Kore Wonu", "South Korean Won", "الوون الكوري الجنوبي", "₩", "🇰🇷"),
        CurrencyInfo("BRL", "Brezilya Reali", "Brazilian Real", "الريال البرازيلي", "R$", "🇧🇷")
    )

    // Built-in fallback rates (base USD) so currency conversion works even before first network call
    val DEFAULT_RATES_USD = mapOf(
        "USD" to 1.0,
        "TRY" to 35.20,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "CHF" to 0.88,
        "JPY" to 154.0,
        "SAR" to 3.75,
        "AED" to 3.6725,
        "CAD" to 1.40,
        "AUD" to 1.54,
        "CNY" to 7.25,
        "RUB" to 99.0,
        "AZN" to 1.70,
        "QAR" to 3.64,
        "KWD" to 0.307,
        "SEK" to 10.95,
        "NOK" to 11.05,
        "DKK" to 6.87,
        "PLN" to 4.05,
        "BGN" to 1.80,
        "RON" to 4.58,
        "INR" to 84.5,
        "KRW" to 1400.0,
        "BRL" to 5.85
    )
}
