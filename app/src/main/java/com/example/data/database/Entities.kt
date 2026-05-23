package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    var sourceLanguageCode: String = "ur", // default is Urdu ("ur")
    var activeTargetLanguageCode: String = "en", // default learn English ("en")
    var streakCount: Int = 0,
    var lastStudyTimestamp: Long = 0L,
    var totalStars: Int = 0
)

@Entity(tableName = "language_progress")
data class LanguageProgressEntity(
    @PrimaryKey val targetLanguageCode: String,
    val wordsMasteredCount: Int = 0,
    val phrasesMasteredCount: Int = 0,
    val quizzesTakenCount: Int = 0,
    val highQuizScore: Int = 0
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // format: "vocab_lang_id" or "phrase_lang_id"
    val isPhrase: Boolean,
    val targetLanguageCode: String,
    val keyId: String // vocab or phrase ID
)
