package com.hesapmakinesiplus.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dbLock = Any()

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    init {
        ioScope.launch {
            synchronized(dbLock) {
                refreshFlowSync()
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_EXPRESSION TEXT NOT NULL,
                $COL_RESULT TEXT NOT NULL,
                $COL_MODE TEXT NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        onCreate(db)
    }

    suspend fun insert(expression: String, result: String, mode: CalculatorMode) =
        withContext(Dispatchers.IO) {
            synchronized(dbLock) {
                val values = ContentValues().apply {
                    put(COL_EXPRESSION, expression)
                    put(COL_RESULT, result)
                    put(COL_MODE, mode.name)
                    put(COL_TIMESTAMP, System.currentTimeMillis())
                }
                writableDatabase.insert(TABLE_HISTORY, null, values)
                refreshFlowSync()
            }
        }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        synchronized(dbLock) {
            writableDatabase.delete(TABLE_HISTORY, "$COL_ID = ?", arrayOf(id.toString()))
            refreshFlowSync()
        }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        synchronized(dbLock) {
            writableDatabase.delete(TABLE_HISTORY, null, null)
            refreshFlowSync()
        }
    }

    private fun refreshFlowSync() {
        val items = mutableListOf<HistoryItem>()
        readableDatabase.query(
            TABLE_HISTORY,
            arrayOf(COL_ID, COL_EXPRESSION, COL_RESULT, COL_MODE, COL_TIMESTAMP),
            null,
            null,
            null,
            null,
            "$COL_TIMESTAMP DESC, $COL_ID DESC",
            "500"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val expr = cursor.getString(1)
                val res = cursor.getString(2)
                val modeStr = cursor.getString(3)
                val ts = cursor.getLong(4)
                val mode = runCatching { CalculatorMode.valueOf(modeStr) }
                    .getOrDefault(CalculatorMode.STANDARD)
                items.add(HistoryItem(id = id, expression = expr, result = res, mode = mode, timestampMillis = ts))
            }
        }
        _history.value = items
    }

    companion object {
        private const val DB_NAME = "hesap_makinesi_plus.db"
        private const val DB_VERSION = 1
        private const val TABLE_HISTORY = "calculation_history"
        private const val COL_ID = "id"
        private const val COL_EXPRESSION = "expression"
        private const val COL_RESULT = "result"
        private const val COL_MODE = "mode"
        private const val COL_TIMESTAMP = "timestamp_millis"
    }
}
