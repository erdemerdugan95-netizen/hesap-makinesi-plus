package com.hesapmakinesiplus.app

import com.hesapmakinesiplus.app.data.remote.CurrencyJsonParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CurrencyRepositoryAndJsonTest {

    @Test
    fun jsonParser_roundTripsRatesMapCleanly() {
        val original = mapOf("USD" to 1.0, "TRY" to 36.45, "EUR" to 0.9234, "JPY" to 150.25)
        val encoded = CurrencyJsonParser.encodeRatesMap(original)
        val decoded = CurrencyJsonParser.decodeRatesMap(encoded)
        assertEquals(original.size, decoded.size)
        for ((k, v) in original) {
            assertEquals(v, decoded[k]!!, 1e-6)
        }
    }

    @Test
    fun jsonParser_extractsOpenErAndFrankfurterPayloads() {
        val openErPayload = """{"result":"success","base_code":"USD","rates":{"USD":1,"TRY":36.12,"EUR":0.92}}"""
        val openErRates = CurrencyJsonParser.extractRatesFromApiResponse(openErPayload, requireSuccessResult = true)
        assertNotNull(openErRates)
        assertEquals(36.12, openErRates["TRY"]!!, 1e-6)

        val failedOpenEr = """{"result":"error","error-type":"invalid-key"}"""
        assertNull(CurrencyJsonParser.extractRatesFromApiResponse(failedOpenEr, requireSuccessResult = true))

        val frankfurterPayload = """{"amount":1.0,"base":"USD","date":"2026-12-07","rates":{"EUR":0.918,"TRY":36.2,"GBP":0.79}}"""
        val frankRates = CurrencyJsonParser.extractRatesFromApiResponse(frankfurterPayload, requireSuccessResult = false)
        assertNotNull(frankRates)
        assertTrue(frankRates.containsKey("GBP"))
        assertEquals(0.918, frankRates["EUR"]!!, 1e-6)
    }
}
