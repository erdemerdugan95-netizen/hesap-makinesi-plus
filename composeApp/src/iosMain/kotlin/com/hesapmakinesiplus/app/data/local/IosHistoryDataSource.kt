package com.hesapmakinesiplus.app.data.local

import com.hesapmakinesiplus.app.domain.model.CalculatorMode
import com.hesapmakinesiplus.app.domain.model.HistoryItem
import com.hesapmakinesiplus.app.platform.HistoryDataSource
import com.hesapmakinesiplus.app.platform.currentTimeMillis
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.cstr
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLock
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import cnames.structs.sqlite3
import cnames.structs.sqlite3_stmt
import sqlite3.SQLITE_OK
import sqlite3.SQLITE_ROW
import sqlite3.sqlite3_bind_int64
import sqlite3.sqlite3_bind_text
import sqlite3.sqlite3_close
import sqlite3.sqlite3_column_int64
import sqlite3.sqlite3_column_text
import sqlite3.sqlite3_exec
import sqlite3.sqlite3_finalize
import sqlite3.sqlite3_open
import sqlite3.sqlite3_prepare_v2
import sqlite3.sqlite3_step

/**
 * iOS native SQLite implementation of [HistoryDataSource] via `sqlite3` C-interop.
 * Uses the exact same database filename (`hesap_makinesi_plus.db`), table (`calculation_history`),
 * and columns (`id`, `expression`, `result`, `mode`, `timestamp_millis`) as Android.
 */
@OptIn(ExperimentalForeignApi::class)
class IosHistoryDataSource : HistoryDataSource {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val dbLock = NSLock()
    private val dbPath: String = resolveDatabasePath()

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    override val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    init {
        withDb { db ->
            ensureSchema(db)
            refreshFlowSync(db)
        }
        ioScope.launch {
            withDb { db -> refreshFlowSync(db) }
        }
    }

    override suspend fun insert(expression: String, result: String, mode: CalculatorMode) {
        withContext(Dispatchers.Default) {
            withDb { db ->
                ensureSchema(db)
                val now = currentTimeMillis()
                memScoped {
                    val stmtPtr = alloc<CPointerVar<sqlite3_stmt>>()
                    val sql = "INSERT INTO $TABLE_HISTORY ($COL_EXPRESSION, $COL_RESULT, $COL_MODE, $COL_TIMESTAMP) VALUES (?, ?, ?, ?);"
                    if (sqlite3_prepare_v2(db, sql, -1, stmtPtr.ptr, null) == SQLITE_OK) {
                        val stmt = stmtPtr.value
                        if (stmt != null) {
                            try {
                                sqlite3_bind_text(stmt, 1, expression.cstr.ptr, -1, null)
                                sqlite3_bind_text(stmt, 2, result.cstr.ptr, -1, null)
                                sqlite3_bind_text(stmt, 3, mode.name.cstr.ptr, -1, null)
                                sqlite3_bind_int64(stmt, 4, now)
                                sqlite3_step(stmt)
                            } finally {
                                sqlite3_finalize(stmt)
                            }
                        }
                    }
                }
                refreshFlowSync(db)
            }
        }
    }

    override suspend fun deleteById(id: Long) {
        withContext(Dispatchers.Default) {
            withDb { db ->
                ensureSchema(db)
                memScoped {
                    val stmtPtr = alloc<CPointerVar<sqlite3_stmt>>()
                    val sql = "DELETE FROM $TABLE_HISTORY WHERE $COL_ID = ?;"
                    if (sqlite3_prepare_v2(db, sql, -1, stmtPtr.ptr, null) == SQLITE_OK) {
                        val stmt = stmtPtr.value
                        if (stmt != null) {
                            try {
                                sqlite3_bind_int64(stmt, 1, id)
                                sqlite3_step(stmt)
                            } finally {
                                sqlite3_finalize(stmt)
                            }
                        }
                    }
                }
                refreshFlowSync(db)
            }
        }
    }

    override suspend fun clearAll() {
        withContext(Dispatchers.Default) {
            withDb { db ->
                ensureSchema(db)
                sqlite3_exec(db, "DELETE FROM $TABLE_HISTORY;", null, null, null)
                refreshFlowSync(db)
            }
        }
    }

    internal fun inspectColumnNames(): List<String> = withDb { db ->
        ensureSchema(db)
        val cols = mutableListOf<String>()
        memScoped {
            val stmtPtr = alloc<CPointerVar<sqlite3_stmt>>()
            if (sqlite3_prepare_v2(db, "PRAGMA table_info($TABLE_HISTORY);", -1, stmtPtr.ptr, null) == SQLITE_OK) {
                val stmt = stmtPtr.value
                if (stmt != null) {
                    try {
                        while (sqlite3_step(stmt) == SQLITE_ROW) {
                            sqlite3_column_text(stmt, 1)?.reinterpret<ByteVar>()?.toKString()?.let(cols::add)
                        }
                    } finally {
                        sqlite3_finalize(stmt)
                    }
                }
            }
        }
        cols
    } ?: emptyList()

    private fun ensureSchema(db: CPointer<sqlite3>) {
        val createSql = """
            CREATE TABLE IF NOT EXISTS $TABLE_HISTORY (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_EXPRESSION TEXT NOT NULL,
                $COL_RESULT TEXT NOT NULL,
                $COL_MODE TEXT NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL
            );
        """.trimIndent()
        sqlite3_exec(db, createSql, null, null, null)
    }

    private fun refreshFlowSync(db: CPointer<sqlite3>) {
        val items = mutableListOf<HistoryItem>()
        memScoped {
            val stmtPtr = alloc<CPointerVar<sqlite3_stmt>>()
            val sql = "SELECT $COL_ID, $COL_EXPRESSION, $COL_RESULT, $COL_MODE, $COL_TIMESTAMP " +
                "FROM $TABLE_HISTORY ORDER BY $COL_TIMESTAMP DESC, $COL_ID DESC LIMIT 500;"
            if (sqlite3_prepare_v2(db, sql, -1, stmtPtr.ptr, null) == SQLITE_OK) {
                val stmt = stmtPtr.value
                if (stmt != null) {
                    try {
                        while (sqlite3_step(stmt) == SQLITE_ROW) {
                            val id = sqlite3_column_int64(stmt, 0)
                            val expr = sqlite3_column_text(stmt, 1)?.reinterpret<ByteVar>()?.toKString() ?: ""
                            val res = sqlite3_column_text(stmt, 2)?.reinterpret<ByteVar>()?.toKString() ?: ""
                            val modeStr = sqlite3_column_text(stmt, 3)?.reinterpret<ByteVar>()?.toKString() ?: CalculatorMode.STANDARD.name
                            val ts = sqlite3_column_int64(stmt, 4)
                            val mode = runCatching { CalculatorMode.valueOf(modeStr) }.getOrDefault(CalculatorMode.STANDARD)
                            items.add(HistoryItem(id = id, expression = expr, result = res, mode = mode, timestampMillis = ts))
                        }
                    } finally {
                        sqlite3_finalize(stmt)
                    }
                }
            }
        }
        _history.value = items
    }

    private inline fun <T> withDb(block: (CPointer<sqlite3>) -> T): T? {
        dbLock.lock()
        try {
            memScoped {
                val dbPtr = alloc<CPointerVar<sqlite3>>()
                if (sqlite3_open(dbPath, dbPtr.ptr) != SQLITE_OK) {
                    dbPtr.value?.let { sqlite3_close(it) }
                    return null
                }
                val db = dbPtr.value ?: return null
                return try {
                    block(db)
                } finally {
                    sqlite3_close(db)
                }
            }
        } finally {
            dbLock.unlock()
        }
    }

    private fun resolveDatabasePath(): String {
        val dirs = NSSearchPathForDirectoriesInDomains(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            true
        )
        val appSupportDir = dirs.firstOrNull() as? String ?: NSHomeDirectoryFallback()
        NSFileManager.defaultManager.createDirectoryAtPath(
            appSupportDir,
            withIntermediateDirectories = true,
            attributes = null,
            error = null
        )
        return "$appSupportDir/$DB_NAME"
    }

    private fun NSHomeDirectoryFallback(): String =
        (NSSearchPathForDirectoriesInDomains(
            platform.Foundation.NSDocumentDirectory,
            NSUserDomainMask,
            true
        ).firstOrNull() as? String) ?: "/tmp"

    companion object {
        private const val DB_NAME = "hesap_makinesi_plus.db"
        private const val TABLE_HISTORY = "calculation_history"
        private const val COL_ID = "id"
        private const val COL_EXPRESSION = "expression"
        private const val COL_RESULT = "result"
        private const val COL_MODE = "mode"
        private const val COL_TIMESTAMP = "timestamp_millis"
    }
}
