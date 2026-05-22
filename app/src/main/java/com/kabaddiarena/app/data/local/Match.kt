package com.kabaddiarena.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponentTeam: String,
    val date: String,
    val notes: String = "",
    val bestRaidVideoUri: String? = null,
    val totalPoints: Int = 0,
    val raidSuccessRate: Float = 0f,
    val tackleSuccessRate: Float = 0f
)
