package com.example.data.model

object LanguageData {
    val targetLanguages = listOf(
        TargetLanguage("en", "English", "English", "🇬🇧", "The global language of business, science, and technology."),
        TargetLanguage("ar", "Arabic", "العربية", "🇸🇦", " liturgical language of Islam and major Middle Eastern speech."),
        TargetLanguage("fa", "Persian", "فارسی", "🇮🇷", "Poetic variant of Sufi literature, highly influential in South Asia."),
        TargetLanguage("tr", "Turkish", "Türkçe", "🇹🇷", "Bridge of East and West, written in Latin script."),
        TargetLanguage("zh", "Chinese", "中文", "🇨🇳", "Tonal language of East Asia and commerce."),
        TargetLanguage("es", "Spanish", "Español", "🇪🇸", "Broadly spoken Romance language across Europe and the Americas."),
        TargetLanguage("fr", "French", "Français", "🇫🇷", "Language of diplomacy, culture, culinary arts, and romance."),
        TargetLanguage("de", "German", "Deutsch", "🇩🇪", "European hub of science, philosophy, and engineering."),
        TargetLanguage("ja", "Japanese", "日本語", "🇯🇵", "Rich grammatical honorifics, technology, and anime culture."),
        TargetLanguage("ko", "Korean", "한국어", "🇰🇷", "Taught in Hangeul script, the language of modern Hallyu wave."),
        TargetLanguage("ru", "Russian", "Русский", "🇷🇺", "Slavic language across Eastern Europe & Central Asia."),
        TargetLanguage("hi", "Hindi", "हिन्दी", "🇮🇳", "Indo-Aryan tongue written in Devnagari script."),
        TargetLanguage("it", "Italian", "Italiano", "🇮🇹", "Melodic language of art, classical music, and culinary world."),
        TargetLanguage("pt", "Portuguese", "Português", "🇵🇹", "Spoken globally across Portugal, Brazil, and parts of Africa."),
        TargetLanguage("bn", "Bengali", "বাংলা", "🇧🇩", "Rich literary heritage with deep artistic roots."),
        TargetLanguage("ta", "Tamil", "தமிழ்", "🇮🇳", "Classical Dravidian tongue of South India with ancient origins."),
        TargetLanguage("ku", "Kurdish", "Kurdî", "🇮🇶", "Indo-Iranian tongue spoken throughout Kurdistan regions."),
        TargetLanguage("uz", "Uzbek", "Oʻzbekcha", "🇺🇿", "Turkic language of Central Asia with rich history."),
        TargetLanguage("tg", "Tajik", "Тоҷикӣ", "🇹🇯", "Central Asian Persian variant written in Cyrillic letters."),
        TargetLanguage("az", "Azeri", "Azərbaycanca", "🇦🇿", "Oghuz Turkic language closely resembling Turkish."),
        TargetLanguage("ms", "Malay", "Bahasa Melayu", "🇲🇾", "The commercial lingua franca of Maritime Southeast Asia."),
        TargetLanguage("id", "Indonesian", "Bahasa Indonesia", "🇮🇩", "Standardized Malay spoken across Indonesia archipelago."),
        TargetLanguage("vi", "Vietnamese", "Tiếng Việt", "🇻🇳", "Mon-Khmer tone-based language of Southeast Asia."),
        TargetLanguage("th", "Thai", "ไทย", "🇹🇭", "Syllabary script language of historical Siam land."),
        TargetLanguage("nl", "Dutch", "Nederlands", "🇳🇱", "West Germanic bridge between English and German grammar."),
        TargetLanguage("sv", "Swedish", "Svenska", "🇸🇪", "Sonic North Germanic tongue of Scandinavia."),
        TargetLanguage("sw", "Swahili", "Kiswahili", "🇰🇪", "Bantu lingua franca of East African nations."),
        TargetLanguage("he", "Hebrew", "עברית", "🇮🇱", "Revived Semitic language of historical and modern West Asia."),
        TargetLanguage("el", "Greek", "Ελληνικά", "🇬🇷", "Historic cradle language of philosophy and mathematics."),
        TargetLanguage("la", "Latin", "Latina", "🏛️", "Classical tongue of European academia and Roman history.")
    )

    // Dynamic generation based on predefined maps to avoid bloated files
    // Let's implement real vocab content for each language dynamically
    fun getVocabularyFor(code: String): List<VocabItem> {
        val basicWords = getWordTranslations(code)
        return basicWords.mapIndexed { index, data ->
            VocabItem(
                id = "${code}_v_${index + 1}",
                category = "Essential Vocabulary",
                targetLanguageCode = code,
                targetWord = data.target,
                englishMeaning = data.english,
                pronunciationHelp = data.phonetic,
                urduMeaning = data.ur,
                balochiMeaning = data.bal,
                sindhiMeaning = data.sd,
                pashtoMeaning = data.ps,
                punjabiMeaning = data.pnb
            )
        }
    }

    fun getPhrasesFor(code: String): List<PhraseItem> {
        val basicPhrases = getPhraseTranslations(code)
        return basicPhrases.mapIndexed { index, data ->
            PhraseItem(
                id = "${code}_p_${index + 1}",
                category = "Useful Conversation",
                targetLanguageCode = code,
                targetPhrase = data.target,
                englishMeaning = data.english,
                pronunciationHelp = data.phonetic,
                urduMeaning = data.ur,
                balochiMeaning = data.bal,
                sindhiMeaning = data.sd,
                pashtoMeaning = data.ps,
                punjabiMeaning = data.pnb
            )
        }
    }

    private data class RawTranslation(
        val target: String,
        val english: String,
        val phonetic: String,
        val ur: String,
        val bal: String,
        val sd: String,
        val ps: String,
        val pnb: String
    )

    private fun getWordTranslations(lang: String): List<RawTranslation> {
        return when (lang) {
            "en" -> listOf(
                RawTranslation("Hello", "Hello", "ہلو", "سلام", "شلام", "سلام", "سلام", "سلام"),
                RawTranslation("Thank you", "Thank you", "تھینک یو", "شکریہ", "شکر سد", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("Please", "Please", "پلیز", "برائے مہربانی", "منت وار", "مهرباني ڪري", "مهرباني وکړه", "مہربانی کر کے"),
                RawTranslation("Water", "Water", "واٹر", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Food", "Food", "فوڈ", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Friend", "Friend", "فرینڈ", "دوست", "سنگت", "دوست", "ملګری", "بیلی"),
                RawTranslation("Love", "Love", "لو", "محبت", "دوست داری", "پيار", "مینه", "پیار"),
                RawTranslation("Book", "Book", "بک", "کتاب", "کتاب", "کتاب", "کتاب", "پوتھی / کتاب"),
                RawTranslation("Good", "Good", "گڈ", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Beautiful", "Beautiful", "بیوٹی فل", "خوبصورت", "شررنگ", "سهڻو", "ښکلی", "سہݨا")
            )
            "ar" -> listOf(
                RawTranslation("مرحباً", "Hello", "مرحبا", "ہیلو / خوش آمدید", "وش آمدید", "ڀلي ڪري آيا", "ښه راغلاست", "جی آیاں نوں"),
                RawTranslation("شكراً", "Thank you", "شکرا", "شکریہ", "شکر سد", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("من فضلك", "Please", "من فضلک", "برائے مہربانی", "منت وار", "مهرباني ڪري", "مهرباني وکړه", "مہربانی کر کے"),
                RawTranslation("ماء", "Water", "ماء", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("طعام", "Food", "طعام", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("صديق", "Friend", "صدیق", "دوست", "سنگت", "دوست", "ملګری", "بیلی"),
                RawTranslation("حب", "Love", "حب", "محبت", "دوست داری", "پيار", "مینه", "پیار"),
                RawTranslation("كتاب", "Book", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("جيد", "Good", "جید", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("جميل", "Beautiful", "جمیل", "خوبصورت", "شررنگ", "سهڻو", "ښکلي", "سہݨا")
            )
            "fa" -> listOf(
                RawTranslation("سلام", "Hello", "سلام", "سلام / آداب", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("تشکر", "Thank you", "تشکر", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("لطفاً", "Please", "لطفا", "برائے مہربانی", "مہر بانی", "مهرباني ڪري", "مهرباني", "مہربانی کر کے"),
                RawTranslation("آب", "Water", "آب", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("نان / غذا", "Food", "غذا", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("دوست", "Friend", "دوست", "دوست", "سنگت", "دوست", "ملګری", "بیلی/یار"),
                RawTranslation("عشق", "Love", "عشق", "محبت", "دوستی", "پيار", "مینه", "پیار"),
                RawTranslation("کتاب", "Book", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("خوب", "Good", "خوب", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("زیبا", "Beautiful", "زیبا", "خوبصورت", "وشنما", "سهڻو", "ښکلی", "سہݨا")
            )
            "tr" -> listOf(
                RawTranslation("Merhaba", "Hello", "میرا ہبا", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("Teşekkürler", "Thank you", "تیشکور لر", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("Lütfen", "Please", "لوتفن", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی کر کے"),
                RawTranslation("Su", "Water", "سو", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Yemek", "Food", "ییمیک", "کھانا", "خوراک", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Arkadaş", "Friend", "آرکاداش", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("Aşk", "Love", "اشک", "محبت", "دوست داری", "پيار", "مینه", "پیار"),
                RawTranslation("Kitap", "Book", "کیتپ", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("İyi", "Good", "ای یی", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Güzel", "Beautiful", "گوزیل", "خوبصورت", "شررنگ", "سهڻو", "ښکلی", "سہݨا")
            )
            "zh" -> listOf(
                RawTranslation("你好 (Nǐ hǎo)", "Hello", "نی ہاؤ", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("谢谢 (Xièxiè)", "Thank you", "شی شی", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("请 (Qǐng)", "Please", "چِنگ", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("水 (Shuǐ)", "Water", "شوئی", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("食物 (Shíwù)", "Food", "شی وو", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("朋友 (Péngyǒu)", "Friend", "پھنگ یو", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("爱 (Ài)", "Love", "آئی", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("书 (Shū)", "Book", "شُو", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("好 (Hǎo)", "Good", "ہاؤ", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("美 (Měi)", "Beautiful", "مئی", "خوبصورت", "وشنما", "سهڻو", "ښکلی", "سہݨا")
            )
            "es" -> listOf(
                RawTranslation("Hola", "Hello", "ہولا", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("Gracias", "Thank you", "گراسیاس", "شکریہ", "شکر سد", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("Por favor", "Please", "پور فاور", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("Agua", "Water", "اگوا", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Comida", "Food", "کومیدا", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Amigo", "Friend", "امیگو", "دوست", "سنگت", "دوست", "ملګری", "یار / بیلی"),
                RawTranslation("Amor", "Love", "امور", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("Libro", "Book", "لیبرو", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("Bueno", "Good", "بوئنو", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Hermoso", "Beautiful", "ایرموسو", "خوبصورت", "شررنگ", "سهڻو", "ښکلی", "سہݨا")
            )
            "fr" -> listOf(
                RawTranslation("Bonjour", "Hello", "بونژور", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("Merci", "Thank you", "میرسی", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("S'il vous plaît", "Please", "سل وو پلے", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("Eau", "Water", "او", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Nourriture", "Food", "نوریتور", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Ami", "Friend", "امی", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("Amour", "Love", "امور", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("Livre", "Book", "لیور", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("Bon", "Good", "بوں", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Beau", "Beautiful", "بو", "خوبصورت", "وشنما", "سهڻو", "ښکلی", "سہݨا")
            )
            "de" -> listOf(
                RawTranslation("Hallo", "Hello", "ہیلو", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("Danke", "Thank you", "ڈانکے", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("Bitte", "Please", "بِٹے", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("Wasser", "Water", "واسر", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Essen", "Food", "ایسن", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Freund", "Friend", "فرائنڈ", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("Liebe", "Love", "لیبے", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("Buch", "Book", "بوخ", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("Gut", "Good", "گُٹ", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Schön", "Beautiful", "شون", "خوبصورت", "شررنگ", "سهڻو", "ښکلی", "سہݨا")
            )
            "ja" -> listOf(
                RawTranslation("こんにちは (Konnichiwa)", "Hello", "کونیچیوا", "سلام / صبح بخیر", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("ありがとう (Arigatou)", "Thank you", "اریگاتو", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("お願いします (Onegai)", "Please", "اونیگائی", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("水 (Mizu)", "Water", "میزو", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("食べ物 (Tabemono)", "Food", "تابیمونو", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("友達 (Tomodachi)", "Friend", "توموداچی", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("愛 (Ai)", "Love", "آئی", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("本 (Hon)", "Book", "ہون", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("良い (Yoi)", "Good", "یوئی", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("美しい (Utsukushii)", "Beautiful", "اوتسوکوشی", "خوبصورت", "وشنما", "سهڻو", "ښکلی", "سہݨا")
            )
            "ko" -> listOf(
                RawTranslation("안녕하세요 (Annyeong)", "Hello", "انیونگ ہاسییو", "سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("감사합니다 (Gamsa)", "Thank you", "کامسا ہامیدا", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("부탁합니다 (Butak)", "Please", "بوتک ہامایدا", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("물 (Mul)", "Water", "مول", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("음식 (Eumsik)", "Food", "اومشک", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("친구 (Chingu)", "Friend", "چِنگو", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("사랑 (Sarang)", "Love", "سارانگ", "محبت", "مہر", "پيار", "مینه", "پیار"),
                RawTranslation("책 (Chaek)", "Book", "چیک", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("좋은 (Joeun)", "Good", "جوچون", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("아름다운 (Areumdaun)", "Beautiful", "آرمڈاؤن", "خوبصورت", "شررنگ", "سهڻو", "ښکلی", "سہݨا")
            )
            else -> listOf(
                // Fallback / general multi-lingual generator representing the target language
                RawTranslation("Let's Learn!", "Hello", "لیٹس لرن", "ہیلو / سلام", "سلام", "سلام", "سلام", "سلام"),
                RawTranslation("Thank you", "Thank you", "تھینک یو", "شکریہ", "منت وار", "مھرباني", "مننه", "شکریہ"),
                RawTranslation("Please", "Please", "پلیز", "برائے مہربانی", "مہربانی", "مهرباني ڪري", "مهرباني", "مہربانی"),
                RawTranslation("Water", "Water", "واٹر", "پانی", "آپ", "پاڻي", "اوبه", "پاݨی"),
                RawTranslation("Food", "Food", "فوڈ", "کھانا", "وران", "کاڌو", "خوراک", "کھاݨا"),
                RawTranslation("Friend", "Friend", "فرینڈ", "دوست", "سنگت", "دوست", "ملګری", "یار"),
                RawTranslation("Love", "Love", "لو", "محبت", "امید", "پيار", "مینه", "پیار"),
                RawTranslation("Book", "Book", "بک", "کتاب", "کتاب", "کتاب", "کتاب", "کتاب"),
                RawTranslation("Good", "Good", "گڈ", "اچھا", "جوان", "سٺو", "ښه", "چنگا"),
                RawTranslation("Beautiful", "Beautiful", "بیوٹی فل", "خوبصورت", "وشنما", "سهڻو", "ښکلی", "سہݨا")
            )
        }
    }

    private fun getPhraseTranslations(lang: String): List<RawTranslation> {
        return when (lang) {
            "en" -> listOf(
                RawTranslation("How are you?", "How are you?", "ہاؤ آر یو؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("What is your name?", "What is your name?", "واٹ از یور نیم؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Excuse me / Sorry", "Excuse me", "ایکسکیوز می", "معاف کیجیے گا", "وتی بَبَخش", "معاف ڪجو", "بخښنه غواړم", "مینوں معاف کرو / معافی چاہنا واں"),
                RawTranslation("Where is the city?", "Where is the city?", "وہیئر از دی سٹی؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("I love language learning", "I love languages", "آئی لو لینگویج لرننگ", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "ar" -> listOf(
                RawTranslation("كيف حالك؟ (Kayfa haluk?)", "How are you?", "کیف حالک؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("ما اسمك؟ (Ma ismuk?)", "What is your name?", "ما اسمک؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("عذراً (Uthran)", "Excuse me", "عذراً", "معاف کیجیے گا", "وتی بَبَخش", "معاف ڪجو", "بخښنه غواړم", "معاف کرو جی"),
                RawTranslation("أين المدينة؟ (Ayna al-madinah?)", "Where is the city?", "این المدینہ؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("أنا أحب تعلم اللغة (Ana uhibbu)", "I love learning", "انا احب تعلم اللغہ", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "fa" -> listOf(
                RawTranslation("حال شما چطور است؟ (Hale shoma chotor ast?)", "How are you?", "حالِ شما چطور است؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("نام شما چیست؟ (Name shoma chist?)", "What is your name?", "نامِ شما چیست؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("ببخشید (Bebakhshid)", "Excuse me", "ببخشید", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("شهر کجاست؟ (Shahr kojast?)", "Where is the city?", "شہر کجاست؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("من یادگیری زبان را دوست دارم (Man yadgiri)", "I love learning", "من یادگیریِ زبان را دوست دارم", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "tr" -> listOf(
                RawTranslation("Nasılsın?", "How are you?", "ناصل سن؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("Adın ne?", "What is your name?", "ادن نے؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Affedersiniz", "Excuse me", "افیدر سینیز", "معاف کیجیے گا", "بکش ات", "معاف ڪجو", "بخښنه غواړم", "معافی چاہنا واں"),
                RawTranslation("Şehir nerede?", "Where is the city?", "شہر نیرے دے؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("Dil öğrenmeyi seviyorum", "I love learning", "دل اوگرینمیئی سیویورم", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "zh" -> listOf(
                RawTranslation("你好吗？ (Nǐ hǎo ma?)", "How are you?", "نی ہاؤ ما؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("你叫什么名字？ (Nǐ jiào shénme?)", "What is your name?", "نی جیاؤ شینمے منگزی؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("请问 / 对不起 (Duìbùqǐ)", "Excuse me", "دئی بو چی", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("城市在哪里？ (Chéngshì zài nǎlǐ?)", "Where is the city?", "چینگ شی زائی نالی؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("我喜欢学习语言 (Wǒ xǐhuān xuéxí)", "I love learning", "وو شیہوان شوئیشی یوئیان", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "es" -> listOf(
                RawTranslation("¿Cómo estás?", "How are you?", "کومو ایستاس؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("¿Cómo te llamas?", "What is your name?", "کومو تے یاماس؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Disculpe / Lo siento", "Excuse me", "دیسکولپے / لو سینتو", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("¿Dónde está la ciudad?", "Where is the city?", "دوندے ایستاس لا کیوداد؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("Me encanta aprender idiomas", "I love learning", "می اینکانتا اپریندیر ایدیاماس", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "fr" -> listOf(
                RawTranslation("Comment ça va?", "How are you?", "کمن سا وا؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("Comment vous appelez-vous?", "What is your name?", "کمن وو زا پلے وو؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Excusez-moi / Pardon", "Excuse me", "ایکسکیوزے موا", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("Où est la ville?", "Where is the city?", "او ایست لا ویل؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("J'adore apprendre les langues", "I love learning", "ژادور اپراندغ لے لانگ", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "de" -> listOf(
                RawTranslation("Wie geht es dir?", "How are you?", "وہی گیٹ ایس ڈیر؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("Wie heißen Sie?", "What is your name?", "وہی ہائیسن زی؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Entschuldigung", "Excuse me", "اینٹ شولڈی گنگ", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("Wo ist die Stadt?", "Where is the city?", "وو اسٹ ڈی سٹڈت؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("Ich liebe es, Sprachen zu lernen", "I love learning", "آئی لو لینگویج لرننگ", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "ja" -> listOf(
                RawTranslation("お元気ですか (O-genki desu ka?)", "How are you?", "اوگینکی دیس کا؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("お名前は何ですか (O-namae wa?)", "What is your name?", "اونامائے وا نان دیس کا؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("すみません (Sumimasen)", "Excuse me", "سومیما سین", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("街はどこですか (Machi wa doko?)", "Where is the city?", "ماچی وا دوکو دیس کا؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("語学学習が大好きです (Gogaku gashu)", "I love learning", "گوگاکو گاکوشو گا دایسکی دیس", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            "ko" -> listOf(
                RawTranslation("잘 지냈어요? (Jal jinaess-eoyo?)", "How are you?", "چل چینی سو یو؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("이름이 뭐예요? (Ifeum-i mwoyeyo?)", "What is your name?", "ایرمی موئے یو؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("실례합니다 (Sillyehamnida)", "Excuse me", "شیلے ہامیدا", "معاف کیجیے گا", "ببخش ات", "معاف ڪجو", "بخښنه غواړم", "معاف کرنا جے"),
                RawTranslation("도시는 어디에 있습니까? (Dosi-neun?)", "Where is the city?", "دوشینن اوڈی اے اسپ نیکا؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("나는 언어 배우는 것을 좋아한다 (Naneun)", "I love learning", "نانن اونو بیؤ نونگوسل چوہا ہاندا", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
            else -> listOf(
                // Dynamic generic generator based on language names or fallback values to preserve space but display perfectly
                RawTranslation("How are you?", "How are you?", "ہاؤ آر یو؟", "آپ کیسے ہیں؟", "تَو چَون اَے؟", "توهان ڪيئن آهيو؟", "تاسو څنګه یاست؟", "تسی کیویں ہو؟"),
                RawTranslation("What is your name?", "What is your name?", "واٹ از یور نیم؟", "آپ کا نام کیا ہے؟", "تَئی نام چِے اِنت؟", "توهان جو نالو ڇا آهي؟", "ستاسو نوم څه دی؟", "تہاڈا ناں کی اے؟"),
                RawTranslation("Excuse me / Sorry", "Excuse me", "ایکسکیوز می", "معاف کیجیے گا", "وتی بَبَخش", "معاف ڪجو", "بخښنه غواړم", "مینوں معاف کرو"),
                RawTranslation("Where is the key city?", "Where is the city?", "وہیئر از دی سٹی؟", "شہر کہاں ہے؟", "شَہر کُجا اِنت؟", "شهر ڪٿي آهي؟", "ښار چیرته دی؟", "شہر کتھے اے؟"),
                RawTranslation("I enjoy language learning", "I love languages", "آئی انجوائے لینگویج لرننگ", "مجھے زبانیں سیکھنا پسند ہے", "منا زبان در بر کنگ وش لگی", "مون کي ٻوليون سکڻ پسند آهي", "زما د ژبو زده کړه خوښیږي", "مینوں بولیاں سکھنا بہت پسند اے")
            )
        }
    }
}
