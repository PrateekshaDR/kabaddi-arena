package com.kabaddiarena.app.data

import com.kabaddiarena.app.data.local.KabaddiAction
import com.kabaddiarena.app.data.local.Match
import com.kabaddiarena.app.data.local.MatchDao
import com.kabaddiarena.app.data.local.MatchWithActions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepository @Inject constructor(
    private val matchDao: MatchDao
) {
    fun getAllMatches(): Flow<List<Match>> = matchDao.getAllMatches()

    fun getMatchWithActions(matchId: Long): Flow<MatchWithActions?> = matchDao.getMatchWithActions(matchId)

    suspend fun createMatch(opponentTeam: String, date: String): Long {
        val match = Match(opponentTeam = opponentTeam, date = date)
        return matchDao.insertMatch(match)
    }

    suspend fun updateMatchVideo(matchId: Long, videoUri: String) {
        val match = matchDao.getMatchById(matchId) ?: return
        matchDao.updateMatch(match.copy(bestRaidVideoUri = videoUri))
    }

    suspend fun deleteMatch(match: Match) {
        matchDao.deleteMatch(match)
    }

    suspend fun logAction(action: KabaddiAction) {
        matchDao.insertAction(action)
        recalculateMatchStats(action.matchId)
    }

    suspend fun undoLastAction(matchId: Long) {
        val lastAction = matchDao.getLastActionForMatch(matchId)
        if (lastAction != null) {
            matchDao.deleteActionById(lastAction.id)
            recalculateMatchStats(matchId)
        }
    }

    private suspend fun recalculateMatchStats(matchId: Long) {
        val match = matchDao.getMatchById(matchId) ?: return
        val actions = matchDao.getActionsForMatch(matchId).first()

        var totalPoints = 0
        var totalRaids = 0
        var successfulRaids = 0
        var totalTackles = 0
        var successfulTackles = 0

        for (action in actions) {
            totalPoints += action.points
            if (action.actionType == "RAID") {
                totalRaids++
                if (action.outcome.startsWith("TOUCH")) {
                    successfulRaids++
                }
            } else if (action.actionType == "TACKLE") {
                totalTackles++
                if (action.outcome == "SUCCESS_TACKLE" || action.outcome == "SUPER_TACKLE") {
                    successfulTackles++
                }
            }
        }

        val raidSuccessRate = if (totalRaids > 0) (successfulRaids.toFloat() / totalRaids.toFloat()) * 100f else 0f
        val tackleSuccessRate = if (totalTackles > 0) (successfulTackles.toFloat() / totalTackles.toFloat()) * 100f else 0f

        val updatedMatch = match.copy(
            totalPoints = totalPoints,
            raidSuccessRate = raidSuccessRate,
            tackleSuccessRate = tackleSuccessRate
        )
        matchDao.updateMatch(updatedMatch)
    }
}
