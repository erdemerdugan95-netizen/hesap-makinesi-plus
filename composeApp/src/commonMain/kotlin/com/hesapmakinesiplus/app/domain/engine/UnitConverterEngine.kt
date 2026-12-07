package com.hesapmakinesiplus.app.domain.engine

import com.hesapmakinesiplus.app.domain.model.UnitCategory
import com.hesapmakinesiplus.app.domain.model.UnitDef

object UnitConverterEngine {

    val allUnits: List<UnitDef> = listOf(
        // LENGTH (base: meter)
        UnitDef("mm", "mm", "Milimetre", "Millimeter", "مليمتر", UnitCategory.LENGTH, 0.001),
        UnitDef("cm", "cm", "Santimetre", "Centimeter", "سنتيمتر", UnitCategory.LENGTH, 0.01),
        UnitDef("m", "m", "Metre", "Meter", "متر", UnitCategory.LENGTH, 1.0),
        UnitDef("km", "km", "Kilometre", "Kilometer", "كيلومتر", UnitCategory.LENGTH, 1000.0),
        UnitDef("in", "in", "İnç", "Inch", "بوصة", UnitCategory.LENGTH, 0.0254),
        UnitDef("ft", "ft", "Fit", "Foot", "قدم", UnitCategory.LENGTH, 0.3048),
        UnitDef("yd", "yd", "Yarda", "Yard", "ياردة", UnitCategory.LENGTH, 0.9144),
        UnitDef("mi", "mi", "Mil", "Mile", "ميل", UnitCategory.LENGTH, 1609.344),

        // WEIGHT (base: kilogram)
        UnitDef("mg", "mg", "Miligram", "Milligram", "مليغرام", UnitCategory.WEIGHT, 1e-6),
        UnitDef("g", "g", "Gram", "Gram", "غرام", UnitCategory.WEIGHT, 0.001),
        UnitDef("kg", "kg", "Kilogram", "Kilogram", "كيلوغرام", UnitCategory.WEIGHT, 1.0),
        UnitDef("t", "t", "Ton", "Metric Ton", "طن متري", UnitCategory.WEIGHT, 1000.0),
        UnitDef("oz", "oz", "Ons", "Ounce", "أوقية", UnitCategory.WEIGHT, 0.028349523125),
        UnitDef("lb", "lb", "Libre (Pound)", "Pound", "رطل", UnitCategory.WEIGHT, 0.45359237),

        // AREA (base: square meter)
        UnitDef("mm2", "mm²", "Milimetrekare", "Square Millimeter", "مليمتر مربع", UnitCategory.AREA, 1e-6),
        UnitDef("cm2", "cm²", "Santimetrekare", "Square Centimeter", "سنتيمتر مربع", UnitCategory.AREA, 1e-4),
        UnitDef("m2", "m²", "Metrekare", "Square Meter", "متر مربع", UnitCategory.AREA, 1.0),
        UnitDef("daa", "da", "Dönüm (Dekar)", "Decare", "دونم", UnitCategory.AREA, 1000.0),
        UnitDef("ha", "ha", "Hektar", "Hectare", "هكتار", UnitCategory.AREA, 10_000.0),
        UnitDef("km2", "km²", "Kilometrekare", "Square Kilometer", "كيلومتر مربع", UnitCategory.AREA, 1_000_000.0),
        UnitDef("sqft", "ft²", "Fitkare", "Square Foot", "قدم مربع", UnitCategory.AREA, 0.09290304),
        UnitDef("acre", "ac", "Akre", "Acre", "فدان", UnitCategory.AREA, 4046.8564224),

        // VOLUME (base: liter)
        UnitDef("ml", "ml", "Mililitre", "Milliliter", "مليلتر", UnitCategory.VOLUME, 0.001),
        UnitDef("cl", "cl", "Santilitre", "Centiliter", "سنتيلتر", UnitCategory.VOLUME, 0.01),
        UnitDef("l", "L", "Litre", "Liter", "لتر", UnitCategory.VOLUME, 1.0),
        UnitDef("m3", "m³", "Metreküp", "Cubic Meter", "متر مكعب", UnitCategory.VOLUME, 1000.0),
        UnitDef("gal", "gal", "Galon (ABD)", "US Gallon", "غالون أمريكي", UnitCategory.VOLUME, 3.785411784),
        UnitDef("floz", "fl oz", "Sıvı Ons", "Fluid Ounce", "أوقية سائلة", UnitCategory.VOLUME, 0.0295735295625),

        // TEMPERATURE (special affine conversion)
        UnitDef("c", "°C", "Santigrat", "Celsius", "مئوية", UnitCategory.TEMPERATURE),
        UnitDef("f", "°F", "Fahrenhayt", "Fahrenheit", "فهرنهايت", UnitCategory.TEMPERATURE),
        UnitDef("k", "K", "Kelvin", "Kelvin", "كلفن", UnitCategory.TEMPERATURE),

        // SPEED (base: m/s)
        UnitDef("ms", "m/s", "Metre/Saniye", "Meter/Sec", "متر/ثانية", UnitCategory.SPEED, 1.0),
        UnitDef("kmh", "km/sa", "Kilometre/Saat", "Kilometer/Hour", "كيلومتر/ساعة", UnitCategory.SPEED, 1.0 / 3.6),
        UnitDef("mph", "mph", "Mil/Saat", "Mile/Hour", "ميل/ساعة", UnitCategory.SPEED, 0.44704),
        UnitDef("kn", "kn", "Knot", "Knot", "عقدة", UnitCategory.SPEED, 0.514444444444),

        // DATA (base: Byte, binary 1024)
        UnitDef("b", "B", "Bayt", "Byte", "بايت", UnitCategory.DATA, 1.0),
        UnitDef("kb", "KB", "Kilobayt", "Kilobyte", "كيلوبايت", UnitCategory.DATA, 1024.0),
        UnitDef("mb", "MB", "Megabayt", "Megabyte", "ميغابايت", UnitCategory.DATA, 1024.0 * 1024.0),
        UnitDef("gb", "GB", "Gigabayt", "Gigabyte", "غيغابايت", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0),
        UnitDef("tb", "TB", "Terabayt", "Terabyte", "تيرابايت", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0 * 1024.0),

        // TIME (base: second)
        UnitDef("s", "sn", "Saniye", "Second", "ثانية", UnitCategory.TIME, 1.0),
        UnitDef("min", "dk", "Dakika", "Minute", "دقيقة", UnitCategory.TIME, 60.0),
        UnitDef("hr", "sa", "Saat", "Hour", "ساعة", UnitCategory.TIME, 3600.0),
        UnitDef("day", "gün", "Gün", "Day", "يوم", UnitCategory.TIME, 86_400.0),
        UnitDef("wk", "hf", "Hafta", "Week", "أسبوع", UnitCategory.TIME, 604_800.0),
        UnitDef("mo", "ay", "Ay (30 gün)", "Month (30d)", "شهر (30 يوماً)", UnitCategory.TIME, 2_592_000.0),
        UnitDef("yr", "yıl", "Yıl (365 gün)", "Year (365d)", "سنة (365 يوماً)", UnitCategory.TIME, 31_536_000.0)
    )

    fun unitsForCategory(category: UnitCategory): List<UnitDef> =
        allUnits.filter { it.category == category }

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double {
        if (from.id == to.id) return value
        if (from.category != to.category) return value

        if (from.category == UnitCategory.TEMPERATURE) {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> celsius * 9.0 / 5.0 + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }

        val baseValue = value * from.toBaseFactor
        return baseValue / to.toBaseFactor
    }
}
