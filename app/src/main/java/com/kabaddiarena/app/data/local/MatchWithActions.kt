package com.kabaddiarena.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithActions(
    @Embedded val match: Match,
    @Relation(
        parentColumn = "id",
        entityColumn = "matchId"
    )
    val actions: List<KabaddiAction>
)
