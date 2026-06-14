package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildDao {
    @Query("SELECT * FROM child_profiles")
    fun getAllProfilesFlow(): Flow<List<ChildProfile>>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfileFlow(): Flow<ChildProfile?>

    @Query("SELECT * FROM child_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfile(): ChildProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfile): Long

    @Update
    suspend fun updateProfile(profile: ChildProfile)

    @Query("UPDATE child_profiles SET isActive = 0")
    suspend fun deactivateAllProfiles()

    @Transaction
    suspend fun setActiveProfile(profileId: Long) {
        deactivateAllProfiles()
        activateProfileInternal(profileId)
    }

    @Query("UPDATE child_profiles SET isActive = 1 WHERE id = :profileId")
    suspend fun activateProfileInternal(profileId: Long)

    @Query("DELETE FROM child_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Long)

    // Letter progress
    @Query("SELECT * FROM letter_progress WHERE childId = :childId")
    fun getProgressForChildFlow(childId: Long): Flow<List<LetterProgress>>

    @Query("SELECT * FROM letter_progress WHERE childId = :childId AND letter = :letter LIMIT 1")
    suspend fun getProgressForLetter(childId: Long, letter: String): LetterProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: LetterProgress)

    // Unlocked collectibles
    @Query("SELECT * FROM unlocked_collectables WHERE childId = :childId")
    fun getUnlockedCollectablesFlow(childId: Long): Flow<List<UnlockedCollectable>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnlockedCollectable(unlocked: UnlockedCollectable)

    // Activity Logs
    @Query("SELECT * FROM activity_logs WHERE childId = :childId")
    fun getActivityLogsFlow(childId: Long): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog)

    @Query("SELECT * FROM activity_logs WHERE childId = :childId AND dateString = :dateString LIMIT 1")
    suspend fun getTodayLog(childId: Long, dateString: String): ActivityLog?
}
