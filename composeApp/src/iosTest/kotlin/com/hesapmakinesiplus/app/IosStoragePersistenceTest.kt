package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.data.local.IosHistoryDataSource
import com.hesapmakinesiplus.app.data.local.IosPreferencesDataSource
import com.hesapmakinesiplus.app.domain.model.AngleMode
import com.hesapmakinesiplus.app.domain.model.AppLanguage
import com.hesapmakinesiplus.app.domain.model.AppThemeMode
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.platform.currentTimeMillis
import kotlinx.coroutines.runBlocking
import platform.Foundation.NSUserDefaults
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Verifies iOS SQLite schema parity, insert/read/delete persistence across fresh instances,
 * and `NSUserDefaults` persistence across relaunch when run on macOS (`iosSimulatorArm64Test`).
 */
class IosStoragePersistenceTest {

    @Test
    fun sqliteHistory_schemaMatchesAndroid_andPersistsAcrossReopen() = runBlocking {
        val db1 = IosHistoryDataSource()
        try {
            assertEquals(
                listOf("id", "expression", "result", "mode", "timestamp_millis"),
                db1.inspectColumnNames()
            )
            db1.clearAll()
            db1.insert("7 × 8", "56", CalculatorMode.STANDARD)
            db1.insert("sin(30)", "0.5", CalculatorMode.SCIENTIFIC)
            assertEquals(2, db1.history.value.size)

            // Simulate app restart with a fresh IosHistoryDataSource reading the same DB file
            val db2 = IosHistoryDataSource()
            assertEquals(2, db2.history.value.size)
            val firstItem = db2.history.value.first { it.expression == "7 × 8" }
            assertEquals("56", firstItem.result)

            db2.deleteById(firstItem.id)
            assertEquals(1, db2.history.value.size)
            assertEquals("sin(30)", db2.history.value.single().expression)
        } finally {
            db1.clearAll()
        }
    }

    @Test
    fun userDefaults_persistsSettingsAndCachedRatesAcrossReopen() {
        val suiteName = "com.hesapmakinesiplus.test.${currentTimeMillis()}"
        val defaults1 = NSUserDefaults(suiteName = suiteName)
        val prefs1 = IosPreferencesDataSource(defaults1)
        prefs1.setLanguage(AppLanguage.ARABIC)
        prefs1.setThemeMode(AppThemeMode.DARK)
        prefs1.setAngleMode(AngleMode.RAD)
        prefs1.setHapticsEnabled(false)
        prefs1.saveLastCurrencyPair("EUR", "TRY")
        prefs1.saveCachedRates(mapOf("USD" to 1.0, "TRY" to 36.25), 1_796_655_000_000L)

        // Fresh instance on the same NSUserDefaults suite simulates app relaunch
        val prefs2 = IosPreferencesDataSource(NSUserDefaults(suiteName = suiteName))
        assertEquals(AppLanguage.ARABIC, prefs2.language.value)
        assertEquals(AppThemeMode.DARK, prefs2.themeMode.value)
        assertEquals(AngleMode.RAD, prefs2.angleMode.value)
        assertFalse(prefs2.hapticsEnabled.value)
        assertEquals("EUR" to "TRY", prefs2.getLastCurrencyPair())
        val cached = prefs2.loadCachedRates()
        assertNotNull(cached)
        assertTrue(cached.first["TRY"]!! > 36.0)

        NSUserDefaults.standardUserDefaults.removePersistentDomainForName(suiteName)
    }
}
