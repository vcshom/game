package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class GameRepository(private val childDao: ChildDao) {

    val allProfilesFlow: Flow<List<ChildProfile>> = childDao.getAllProfilesFlow()
    val activeProfileFlow: Flow<ChildProfile?> = childDao.getActiveProfileFlow()

    suspend fun getActiveProfile(): ChildProfile? = childDao.getActiveProfile()

    suspend fun createProfile(name: String, age: Int, avatar: String): Long {
        val isFirst = childDao.getAllProfilesFlow().firstOrNull()?.isEmpty() ?: true
        val profile = ChildProfile(
            name = name,
            age = age,
            avatar = avatar,
            isActive = isFirst // set active if first profile
        )
        return childDao.insertProfile(profile)
    }

    suspend fun updateProfile(profile: ChildProfile) {
        childDao.updateProfile(profile)
    }

    suspend fun switchProfile(profileId: Long) {
        childDao.setActiveProfile(profileId)
    }

    suspend fun deleteProfile(profileId: Long) {
        childDao.deleteProfile(profileId)
    }

    fun getProgressFlow(childId: Long): Flow<List<LetterProgress>> {
        return childDao.getProgressForChildFlow(childId)
    }

    suspend fun getOrCreateLetterProgress(childId: Long, letter: String): LetterProgress {
        val existing = childDao.getProgressForLetter(childId, letter)
        if (existing != null) return existing
        
        val newProgress = LetterProgress(childId = childId, letter = letter)
        childDao.insertOrUpdateProgress(newProgress)
        return newProgress
    }

    suspend fun completeLevel(childId: Long, letter: String, levelNumber: Int, score: Int = 100): Boolean {
        // levelNumber from 1 to 8
        val progress = getOrCreateLetterProgress(childId, letter)
        if (levelNumber > progress.levelsCompleted) {
            val totalLevels = 8
            val newLevelsCompleted = levelNumber
            val newMastery = (newLevelsCompleted * 100) / totalLevels
            
            val updatedProgress = progress.copy(
                levelsCompleted = newLevelsCompleted,
                masteryPercentage = newMastery,
                bestTracingScore = if (levelNumber == 5) maxOf(progress.bestTracingScore, score) else progress.bestTracingScore
            )
            childDao.insertOrUpdateProgress(updatedProgress)

            // Reward child: 20 Coins and 15 XP per level
            addXpAndCoins(childId, xpAmount = 15, coinAmount = 20)
            
            // Log today's activity
            logActivity(childId, durationSeconds = 30, practicedLetter = true)
            return true
        } else {
            // Replaying level gives 5 coins, 5 XP
            addXpAndCoins(childId, xpAmount = 5, coinAmount = 5)
            logActivity(childId, durationSeconds = 20, practicedLetter = false)
            return false
        }
    }

    suspend fun saveTracingScore(childId: Long, letter: String, score: Int) {
        val progress = getOrCreateLetterProgress(childId, letter)
        val updated = progress.copy(
            bestTracingScore = maxOf(progress.bestTracingScore, score)
        )
        childDao.insertOrUpdateProgress(updated)
    }

    suspend fun saveSpeechEvaluation(childId: Long, letter: String, evaluation: String) {
        val progress = getOrCreateLetterProgress(childId, letter)
        val updated = progress.copy(
            bestSpeechScore = evaluation
        )
        childDao.insertOrUpdateProgress(updated)
    }

    fun getUnlockedCollectables(childId: Long): Flow<List<UnlockedCollectable>> {
        return childDao.getUnlockedCollectablesFlow(childId)
    }

    suspend fun purchaseCollectable(childId: Long, itemId: String, cost: Int): Boolean {
        val active = childDao.getActiveProfile() ?: return false
        if (active.coins >= cost) {
            // Deduct coins
            val updatedProfile = active.copy(coins = active.coins - cost)
            childDao.updateProfile(updatedProfile)

            // Add unlocked collectable
            val unlocked = UnlockedCollectable(childId = childId, collectableId = itemId)
            childDao.insertUnlockedCollectable(unlocked)
            return true
        }
        return false
    }

    suspend fun addXpAndCoins(childId: Long, xpAmount: Int, coinAmount: Int) {
        val profile = childDao.getActiveProfile() ?: return
        if (profile.id == childId) {
            val totalXp = profile.xp + xpAmount
            // Basic level up algorithm: every 100 XP is a level
            val newLevel = 1 + (totalXp / 100)
            val updated = profile.copy(
                xp = totalXp,
                level = newLevel,
                coins = profile.coins + coinAmount
            )
            childDao.updateProfile(updated)
        }
    }

    fun getActivityLogs(childId: Long): Flow<List<ActivityLog>> {
        return childDao.getActivityLogsFlow(childId)
    }

    suspend fun logActivity(childId: Long, durationSeconds: Long, practicedLetter: Boolean) {
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = df.format(Date())
        val existing = childDao.getTodayLog(childId, dateString)
        if (existing != null) {
            val updated = existing.copy(
                durationSeconds = existing.durationSeconds + durationSeconds,
                lettersPracticedCount = existing.lettersPracticedCount + (if (practicedLetter) 1 else 0)
            )
            childDao.insertActivityLog(updated)
        } else {
            val newLog = ActivityLog(
                childId = childId,
                dateString = dateString,
                durationSeconds = durationSeconds,
                lettersPracticedCount = if (practicedLetter) 1 else 0
            )
            childDao.insertActivityLog(newLog)
        }
    }
}
