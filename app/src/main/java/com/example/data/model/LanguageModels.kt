package com.example.data.model

enum class SourceLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isRtl: Boolean = true
) {
    URDU("ur", "Urdu", "اردو"),
    BALOCHI("bal", "Balochi", "بلوچی"),
    SINDHI("sd", "Sindhi", "سنڌي"),
    PASHTO("ps", "Pashto", "پښتو"),
    PUNJABI_SHAHMUKHI("pnb", "Punjabi", "پنجابی شاہ مکھی")
}

data class TargetLanguage(
    val code: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val description: String = ""
)

data class VocabItem(
    val id: String,
    val category: String,
    val targetLanguageCode: String,
    val targetWord: String,
    val englishMeaning: String,
    val pronunciationHelp: String, // Phonetic spelling in Perso-Arabic script for the learner
    // Meaning for each of our 5 source languages
    val urduMeaning: String,
    val balochiMeaning: String,
    val sindhiMeaning: String,
    val pashtoMeaning: String,
    val punjabiMeaning: String
) {
    fun getMeaningFor(sourceLang: SourceLanguage): String {
        return when (sourceLang) {
            SourceLanguage.URDU -> urduMeaning
            SourceLanguage.BALOCHI -> balochiMeaning
            SourceLanguage.SINDHI -> sindhiMeaning
            SourceLanguage.PASHTO -> pashtoMeaning
            SourceLanguage.PUNJABI_SHAHMUKHI -> punjabiMeaning
        }
    }
}

data class PhraseItem(
    val id: String,
    val category: String,
    val targetLanguageCode: String,
    val targetPhrase: String,
    val englishMeaning: String,
    val pronunciationHelp: String, // phonetic in Perso-Arabic script
    // Meaning for each of our 5 source languages
    val urduMeaning: String,
    val balochiMeaning: String,
    val sindhiMeaning: String,
    val pashtoMeaning: String,
    val punjabiMeaning: String
) {
    fun getMeaningFor(sourceLang: SourceLanguage): String {
        return when (sourceLang) {
            SourceLanguage.URDU -> urduMeaning
            SourceLanguage.BALOCHI -> balochiMeaning
            SourceLanguage.SINDHI -> sindhiMeaning
            SourceLanguage.PASHTO -> pashtoMeaning
            SourceLanguage.PUNJABI_SHAHMUKHI -> punjabiMeaning
        }
    }
}

data class QuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val cardIndex: Int
)
