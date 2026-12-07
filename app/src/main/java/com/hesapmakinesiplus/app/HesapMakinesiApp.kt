package com.hesapmakinesiplus.app

import android.app.Application
import com.hesapmakinesiplus.app.data.local.HistoryDatabaseHelper
import com.hesapmakinesiplus.app.data.local.PreferencesRepository
import com.hesapmakinesiplus.app.data.remote.CurrencyRepository

class HesapMakinesiApp : Application() {
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var historyDatabase: HistoryDatabaseHelper
        private set
    lateinit var currencyRepository: CurrencyRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
        historyDatabase = HistoryDatabaseHelper(this)
        currencyRepository = CurrencyRepository(preferencesRepository)
    }
}
