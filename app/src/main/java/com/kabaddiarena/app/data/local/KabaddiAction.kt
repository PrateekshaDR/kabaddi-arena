package com.kabaddiarena.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "actions",
    foreignKeys = [
        ForeignKey(
            entity = Match::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class KabaddiAction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val actionType: String, // "RAID" or "TACKLE"
    val outcome: String,     // "EMPTY", "TOUCH_1", "TOUCH_2", "TOUCH_3", "CAUGHT", "SUCCESS_TACKLE", "SUPER_TACKLE", "FAILED_TACKLE"
    val points: Int,        // Points earned
    val courtX: Float = -1f, // X coordinate on the court (-1f if not set/not applicable)
    val courtY: Float = -1f  // Y coordinate on the court (-1f if not set/not applicable)
)
