package com.app.easyremind.data

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/** Preserve legacy rows while making their IDs valid for the existing Edit route. */
object ClassIdRepair : RoomDatabase.Callback() {
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        repair(db)
    }

    fun repair(db: SupportSQLiteDatabase) {
        db.beginTransaction()
        try {
            val legacyIds = mutableListOf<Long>()
            db.query("SELECT id FROM classes WHERE id <= 0 ORDER BY id").use { cursor ->
                while (cursor.moveToNext()) legacyIds.add(cursor.getLong(0))
            }
            if (legacyIds.isNotEmpty()) {
                var nextId = db.query("SELECT COALESCE(MAX(CASE WHEN id > 0 THEN id ELSE 0 END), 0) + 1 FROM classes").use {
                    it.moveToFirst()
                    it.getLong(0)
                }
                legacyIds.forEach { oldId ->
                    db.execSQL("UPDATE classes SET id = ? WHERE id = ?", arrayOf<Any>(nextId++, oldId))
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
