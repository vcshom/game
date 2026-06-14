package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val age: Int,
    val avatar: String, // String representation of avatar (e.g. Emoji or ID like "avatar_owl")
    val level: Int = 1,
    val xp: Int = 0,
    val coins: Int = 100, // Starts with some free coins
    val diamonds: Int = 5,
    val stars: Int = 0,
    val isActive: Boolean = false
)

@Entity(tableName = "letter_progress")
data class LetterProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val letter: String, // The Persian letter (e.g., "ب")
    val levelsCompleted: Int = 0, // 0 to 8 levels
    val masteryPercentage: Int = 0, // 0 to 100
    val bestTracingScore: Int = 0,
    val bestSpeechScore: String = "Needs Practice" // Excellent, Good, Needs Practice
)

@Entity(tableName = "unlocked_collectables")
data class UnlockedCollectable(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val collectableId: String, // e.g. "butterfly", "tiger", "moon_cat"
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val childId: Long,
    val dateString: String, // YYYY-MM-DD
    val durationSeconds: Long = 0,
    val lettersPracticedCount: Int = 0
)

data class CollectableItem(
    val id: String,
    val namePersian: String,
    val nameEnglish: String,
    val letter: String,
    val emoji: String,
    val coinCost: Int
)

object CollectablesData {
    val items = listOf(
        CollectableItem("tiger", "ببر جادویی", "Magic Tiger", "ب", "🐯", 50),
        CollectableItem("butterfly", "پروانه طلایی", "Golden Butterfly", "پ", "🦋", 40),
        CollectableItem("moon_cat", "گربه ماه", "Moon Cat", "م", "🐱", 60),
        CollectableItem("magic_horse", "اسب جادویی", "Magic Horse", "گ", "🦄", 80),
        CollectableItem("fox", "روباه دانا", "Clever Fox", "ر", "🦊", 45),
        CollectableItem("lion", "شیر پادشاه", "King Lion", "ش", "🦁", 90),
        CollectableItem("owl_toy", "جغد عروسکی", "Owl Toy", "ج", "🦉", 35),
        CollectableItem("duck", "اردک سخنگو", "Talking Duck", "د", "🦆", 30),
        CollectableItem("elephant", "فیل مهربان", "Kind Elephant", "ف", "🐘", 70),
        CollectableItem("monkey", "میمون بازیگوش", "Playful Monkey", "م", "🐵", 55)
    )
}
