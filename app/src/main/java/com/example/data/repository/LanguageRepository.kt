package com.example.data.repository

import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LanguageRepository(private val languageDao: LanguageDao) {

    // Target Languages Catalog
    fun getTargetLanguages(): List<TargetLanguage> = LanguageData.targetLanguages

    fun getTargetLanguage(code: String): TargetLanguage? {
        return LanguageData.targetLanguages.firstOrNull { it.code == code }
    }

    // Get Vocab & Phrases for learning
    fun getVocabularyFor(code: String): List<VocabItem> = LanguageData.getVocabularyFor(code)

    fun getPhrasesFor(code: String): List<PhraseItem> = LanguageData.getPhrasesFor(code)

    // Room DB integrations
    val userSettingsFlow: Flow<UserSettingsEntity> = languageDao.getUserSettingsFlow().map { entity ->
        entity ?: UserSettingsEntity() // default if null
    }

    suspend fun getOrCreateUserSettings(): UserSettingsEntity {
        val existing = languageDao.getUserSettings()
        if (existing == null) {
            val defaultSettings = UserSettingsEntity()
            languageDao.saveUserSettings(defaultSettings)
            return defaultSettings
        }
        return existing
    }

    suspend fun updateUserSettings(settings: UserSettingsEntity) {
        languageDao.saveUserSettings(settings)
    }

    val allProgressFlow: Flow<List<LanguageProgressEntity>> = languageDao.getAllProgressFlow()

    suspend fun getProgressFor(code: String): LanguageProgressEntity {
        return languageDao.getProgressForLanguage(code) ?: LanguageProgressEntity(code)
    }

    suspend fun saveProgress(progress: LanguageProgressEntity) {
        languageDao.saveProgress(progress)
    }

    val bookmarksFlow: Flow<List<BookmarkEntity>> = languageDao.getAllBookmarksFlow()

    suspend fun addBookmark(id: String, isPhrase: Boolean, targetLanguageCode: String, keyId: String) {
        languageDao.addBookmark(BookmarkEntity(id, isPhrase, targetLanguageCode, keyId))
    }

    suspend fun removeBookmark(id: String) {
        languageDao.removeBookmark(id)
    }

    suspend fun isBookmarked(id: String): Boolean {
        return languageDao.isBookmarked(id)
    }

    // Helpers to award stars and update daily streak
    suspend fun awardStars(stars: Int) {
        val settings = getOrCreateUserSettings()
        settings.totalStars += stars
        languageDao.saveUserSettings(settings)
    }

    suspend fun recordStudySession(targetLanguageCode: String, isQuiz: Boolean = false, score: Int = 0) {
        val settings = getOrCreateUserSettings()
        val currentTime = System.currentTimeMillis()
        val lastTime = settings.lastStudyTimestamp

        // Simple daily streak increment calculation
        if (lastTime > 0) {
            val diffMs = currentTime - lastTime
            val diffDays = diffMs / (1000 * 60 * 60 * 24)
            if (diffDays in 1..2) {
                // Studied yesterday or today, keep/increment streak
                if (diffDays == 1L) {
                    settings.streakCount += 1
                }
            } else if (diffDays > 2) {
                // Streak broken
                settings.streakCount = 1
            }
        } else {
            // First time studying
            settings.streakCount = 1
        }
        settings.lastStudyTimestamp = currentTime
        languageDao.saveUserSettings(settings)

        // Update target language progress
        val currentProgress = getProgressFor(targetLanguageCode)
        val updatedProgress = if (isQuiz) {
            currentProgress.copy(
                quizzesTakenCount = currentProgress.quizzesTakenCount + 1,
                highQuizScore = maxOf(currentProgress.highQuizScore, score)
            )
        } else {
            // Studied vocab or phrases
            currentProgress.copy(
                wordsMasteredCount = minOf(10, currentProgress.wordsMasteredCount + 2),
                phrasesMasteredCount = minOf(5, currentProgress.phrasesMasteredCount + 1)
            )
        }
        languageDao.saveProgress(updatedProgress)
    }
}
