package com.kabaddiarena.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [Match::class, KabaddiAction::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
}
