package com.kabaddiarena.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kabaddiarena.app.data.MatchRepository
import com.kabaddiarena.app.data.local.KabaddiAction
import com.kabaddiarena.app.data.local.Match
import com.kabaddiarena.app.data.local.MatchWithActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val repository: MatchRepository
) : ViewModel() {

    val allMatches: StateFlow<List<Match>> = repository.getAllMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startMatch(opponentTeam: String, date: String, onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            val matchId = repository.createMatch(opponentTeam, date)
            onComplete(matchId)
        }
    }

    fun getMatchWithActions(matchId: Long): Flow<MatchWithActions?> {
        return repository.getMatchWithActions(matchId)
    }

    fun logRaid(matchId: Long, outcome: String, courtX: Float, courtY: Float) {
        val points = when (outcome) {
            "TOUCH_1" -> 1
            "TOUCH_2" -> 2
            "TOUCH_3" -> 3
            else -> 0 // "EMPTY" or "CAUGHT"
        }
        val action = KabaddiAction(
            matchId = matchId,
            actionType = "RAID",
            outcome = outcome,
            points = points,
            courtX = courtX,
            courtY = courtY
        )
        viewModelScope.launch {
            repository.logAction(action)
        }
    }

    fun logTackle(matchId: Long, outcome: String) {
        val points = when (outcome) {
            "SUCCESS_TACKLE" -> 1
            "SUPER_TACKLE" -> 2
            else -> 0 // "FAILED_TACKLE"
        }
        val action = KabaddiAction(
            matchId = matchId,
            actionType = "TACKLE",
            outcome = outcome,
            points = points
        )
        viewModelScope.launch {
            repository.logAction(action)
        }
    }

    fun undoLastAction(matchId: Long) {
        viewModelScope.launch {
            repository.undoLastAction(matchId)
        }
    }

    fun updateBestRaidVideo(matchId: Long, videoUri: String) {
        viewModelScope.launch {
            repository.updateMatchVideo(matchId, videoUri)
        }
    }

    fun deleteMatch(match: Match) {
        viewModelScope.launch {
            repository.deleteMatch(match)
        }
    }
}
