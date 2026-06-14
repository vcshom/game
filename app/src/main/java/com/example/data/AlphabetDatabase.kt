package com.example.data

data class PersianLetterData(
    val letter: String,          // e.g., "ب"
    val fullNamePersian: String, // e.g., "بِ"
    val soundExplanation: String, // e.g., "صدای ب مثل باران"
    val mainWordPersian: String,  // e.g., "باران"
    val mainWordEnglish: String,  // e.g., "Rain"
    val mainWordEmoji: String,    // e.g., "🌧️"
    val extraWords: List<String>, // Words for Level 7 word builder (letters to arrange, e.g., "ب", "ا", "ر")
    val unlockRewardEmoji: String, // Collectable unlocked, e.g. "🐯"
    val unlockRewardName: String,  // e.g. "ببر جادویی"
    val drawingPathGuide: String   // Dummy path instructions
)

object AlphabetDatabase {
    val letters = listOf(
        PersianLetterData(
            letter = "ا",
            fullNamePersian = "الف",
            soundExplanation = "صدای آ مثل انار شیرین و سرخ",
            mainWordPersian = "انار",
            mainWordEnglish = "Pomegranate",
            mainWordEmoji = "🍎",
            extraWords = listOf("اسب", "ابر", "انگور"),
            unlockRewardEmoji = "🐴",
            unlockRewardName = "اسب جنگلی",
            drawingPathGuide = "M 50,20 L 50,80"
        ),
        PersianLetterData(
            letter = "ب",
            fullNamePersian = "بِ",
            soundExplanation = "صدای ب مثل بادکنک‌های رنگارنگ",
            mainWordPersian = "بادکنک",
            mainWordEnglish = "Balloon",
            mainWordEmoji = "🎈",
            extraWords = listOf("باران", "برگ", "بابا"),
            unlockRewardEmoji = "🐯",
            unlockRewardName = "ببر جادویی",
            drawingPathGuide = "M 20,40 C 20,60 80,60 80,40 M 50,75 A 5,5 0 1,1 50,74"
        ),
        PersianLetterData(
            letter = "پ",
            fullNamePersian = "پِ",
            soundExplanation = "صدای پ مثل پروانه‌های زیبا",
            mainWordPersian = "پروانه",
            mainWordEnglish = "Butterfly",
            mainWordEmoji = "🦋",
            extraWords = listOf("پدر", "پا", "پرتغال"),
            unlockRewardEmoji = "🦋",
            unlockRewardName = "پروانه طلایی",
            drawingPathGuide = "M 20,40 C 20,60 80,60 80,40 M 35,75 A 3,3 0 1,1 35,74 M 50,75 A 3,3 0 1,1 50,74 M 65,75 A 3,3 0 1,1 65,74"
        ),
        PersianLetterData(
            letter = "ت",
            fullNamePersian = "تِ",
            soundExplanation = "صدای ت مثل توپ پرتابی",
            mainWordPersian = "توپ",
            mainWordEnglish = "Ball",
            mainWordEmoji = "⚽",
            extraWords = listOf("تاب", "توت", "تاج"),
            unlockRewardEmoji = "🐯",
            unlockRewardName = "ببر تندرو",
            drawingPathGuide = "M 20,40 C 20,60 80,60 80,40 M 35,30 A 3,3 0 1,1 35,29 M 65,30 A 3,3 0 1,1 65,29"
        ),
        PersianLetterData(
            letter = "ث",
            fullNamePersian = "ثِ",
            soundExplanation = "صدای ث مثل ثریا خانم مهربان",
            mainWordPersian = "ثریا",
            mainWordEnglish = "Starry Sky",
            mainWordEmoji = "✨",
            extraWords = listOf("ثلث", "ثمر", "ثنا"),
            unlockRewardEmoji = "🦉",
            unlockRewardName = "جغد پرنده",
            drawingPathGuide = "M 20,40 C 20,60 80,60 80,40"
        ),
        PersianLetterData(
            letter = "ج",
            fullNamePersian = "جیم",
            soundExplanation = "صدای ج مثل جوجه زرد کوچک",
            mainWordPersian = "جوجه",
            mainWordEnglish = "Chick",
            mainWordEmoji = "🐥",
            extraWords = listOf("جوراب", "جنگل", "جغد"),
            unlockRewardEmoji = "🦉",
            unlockRewardName = "جغد دانا",
            drawingPathGuide = "M 30,20 L 70,20 L 40,50 C 30,65 70,80 70,80"
        ),
        PersianLetterData(
            letter = "چ",
            fullNamePersian = "چِ",
            soundExplanation = "صدای چ مثل چتر بارانی",
            mainWordPersian = "چتر",
            mainWordEnglish = "Umbrella",
            mainWordEmoji = "☂️",
            extraWords = listOf("چشم", "چوپان", "چوب"),
            unlockRewardEmoji = "🐸",
            unlockRewardName = "قورباغه درختی",
            drawingPathGuide = "M 30,20 L 70,20"
        ),
        PersianLetterData(
            letter = "ح",
            fullNamePersian = "حِ",
            soundExplanation = "صدای ح مثل حلزون آرام",
            mainWordPersian = "حلزون",
            mainWordEnglish = "Snail",
            mainWordEmoji = "🐌",
            extraWords = listOf("حوض", "حباب", "حوله"),
            unlockRewardEmoji = "🐚",
            unlockRewardName = "صدف دریایی",
            drawingPathGuide = "M 30,20 L 70,20"
        ),
        PersianLetterData(
            letter = "خ",
            fullNamePersian = "خِ",
            soundExplanation = "صدای خ مثل خرگوش کوچولو با گوش‌های دراز",
            mainWordPersian = "خرگوش",
            mainWordEnglish = "Rabbit",
            mainWordEmoji = "🐇",
            extraWords = listOf("خانه", "خورشید", "خروس"),
            unlockRewardEmoji = "🐰",
            unlockRewardName = "خرگوش تندرو",
            drawingPathGuide = "M 30,20"
        ),
        PersianLetterData(
            letter = "د",
            fullNamePersian = "دال",
            soundExplanation = "صدای د مثل درخت سبز بزرگ",
            mainWordPersian = "درخت",
            mainWordEnglish = "Tree",
            mainWordEmoji = "🌳",
            extraWords = listOf("دست", "دندان", "دروازه"),
            unlockRewardEmoji = "🦆",
            unlockRewardName = "اردک زیبا",
            drawingPathGuide = "M 60,30 C 40,40 40,70 60,80"
        ),
        PersianLetterData(
            letter = "ذ",
            fullNamePersian = "ذال",
            soundExplanation = "صدای ذ مثل ذره‌بین جادویی",
            mainWordPersian = "ذره‌بین",
            mainWordEnglish = "Magnifier",
            mainWordEmoji = "🔍",
            extraWords = listOf("ذرت", "ذوب", "ذهن"),
            unlockRewardEmoji = "🔍",
            unlockRewardName = "کارآگاه دانا",
            drawingPathGuide = "M 60,30"
        ),
        PersianLetterData(
            letter = "ر",
            fullNamePersian = "رِ",
            soundExplanation = "صدای ر مثل روباه نارنجی دانا",
            mainWordPersian = "روباه",
            mainWordEnglish = "Fox",
            mainWordEmoji = "🦊",
            extraWords = listOf("روز", "رایانه", "رنگارنگ"),
            unlockRewardEmoji = "🦊",
            unlockRewardName = "روباه صحرایی",
            drawingPathGuide = "M 60,30 C 50,55 30,75 20,80"
        ),
        PersianLetterData(
            letter = "ز",
            fullNamePersian = "زِ",
            soundExplanation = "صدای ز مثل زنبور طلایی پروازکنان",
            mainWordPersian = "زنبور",
            mainWordEnglish = "Bee",
            mainWordEmoji = "🐝",
            extraWords = listOf("زمین", "زرافه", "زنگنه"),
            unlockRewardEmoji = "🐝",
            unlockRewardName = "عسل بانو",
            drawingPathGuide = "M 60,30"
        ),
        PersianLetterData(
            letter = "ژ",
            fullNamePersian = "ژه",
            soundExplanation = "صدای ژ مثل ژله خوشمزه صورتی",
            mainWordPersian = "ژله",
            mainWordEnglish = "Jelly",
            mainWordEmoji = "🍮",
            extraWords = listOf("ژاکت", "ژانر", "ژیروسکوپ"),
            unlockRewardEmoji = "🍮",
            unlockRewardName = "ژله طلایی",
            drawingPathGuide = "M 60,30"
        ),
        PersianLetterData(
            letter = "س",
            fullNamePersian = "سین",
            soundExplanation = "صدای س مثل سیب سرخ شیرین",
            mainWordPersian = "سیب",
            mainWordEnglish = "Apple",
            mainWordEmoji = "🍎",
            extraWords = listOf("سبد", "ساعت", "ستاره"),
            unlockRewardEmoji = "🐿️",
            unlockRewardName = "سنجاب فندق‌شکن",
            drawingPathGuide = "M 30,30 C 30,50 ..."
        ),
        PersianLetterData(
            letter = "ش",
            fullNamePersian = "شین",
            soundExplanation = "صدای ش مثل شیر شاهلند",
            mainWordPersian = "شیر",
            mainWordEnglish = "Lion",
            mainWordEmoji = "🦁",
            extraWords = listOf("شب", "شکلات", "شلوار"),
            unlockRewardEmoji = "🦁",
            unlockRewardName = "شیر شاخ‌دار",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ص",
            fullNamePersian = "صاد",
            soundExplanation = "صدای ص مثل صابون خوشبو",
            mainWordPersian = "صابون",
            mainWordEnglish = "Soap",
            mainWordEmoji = "🧼",
            extraWords = listOf("صدف", "صندوق", "صدا"),
            unlockRewardEmoji = "🐚",
            unlockRewardName = "صدف صوتی",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ض",
            fullNamePersian = "ضاد",
            soundExplanation = "صدای ض مثل خورشید درخشان ضد رطوبت",
            mainWordPersian = "ضربه",
            mainWordEnglish = "Hit",
            mainWordEmoji = "🥁",
            extraWords = listOf("ضخیم", "ضد", "ضریح"),
            unlockRewardEmoji = "🥁",
            unlockRewardName = "طبل برنزی",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ط",
            fullNamePersian = "طی",
            soundExplanation = "صدای ط مثل طوطی پرحرف رنگارنگ",
            mainWordPersian = "طوطی",
            mainWordEnglish = "Parrot",
            mainWordEmoji = "🦜",
            extraWords = listOf("طناب", "طرح", "طوفان"),
            unlockRewardEmoji = "🦜",
            unlockRewardName = "طوطی بلبل‌زبان",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ظ",
            fullNamePersian = "ظی",
            soundExplanation = "صدای ظ مثل ظرف زرین میوه",
            mainWordPersian = "ظرف",
            mainWordEnglish = "Dish",
            mainWordEmoji = "🥣",
            extraWords = listOf("ظاهر", "ظهر", "ظلمت"),
            unlockRewardEmoji = "🥣",
            unlockRewardName = "ظرف سفالی",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ع",
            fullNamePersian = "عین",
            soundExplanation = "صدای ع مثل عینک کارآگاهی دانا",
            mainWordPersian = "عینک",
            mainWordEnglish = "Glasses",
            mainWordEmoji = "👓",
            extraWords = listOf("عکس", "عسل", "عنکبوت"),
            unlockRewardEmoji = "🕷️",
            unlockRewardName = "عنکبوت بندباز",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "غ",
            fullNamePersian = "غین",
            soundExplanation = "صدای غ مثل غاز پر سفید رودخانه",
            mainWordPersian = "غاز",
            mainWordEnglish = "Goose",
            mainWordEmoji = "🪿",
            extraWords = listOf("غار", "غلات", "غذا"),
            unlockRewardEmoji = "🪿",
            unlockRewardName = "غاز رودخانه",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ف",
            fullNamePersian = "فِ",
            soundExplanation = "صدای ف مثل فیل کوچولوی مهربان",
            mainWordPersian = "فیل",
            mainWordEnglish = "Elephant",
            mainWordEmoji = "🐘",
            extraWords = listOf("فانوس", "فردا", "فرفره"),
            unlockRewardEmoji = "🐘",
            unlockRewardName = "فیل سفید",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ق",
            fullNamePersian = "قاف",
            soundExplanation = "صدای ق مثل قورباغه پرشی",
            mainWordPersian = "قورباغه",
            mainWordEnglish = "Frog",
            mainWordEmoji = "🐸",
            extraWords = listOf("قایق", "قند", "قاشق"),
            unlockRewardEmoji = "🐸",
            unlockRewardName = "وزغ سخنگو",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ک",
            fullNamePersian = "کاف",
            soundExplanation = "صدای ک مثل کتاب‌های داستان رنگین",
            mainWordPersian = "کتاب",
            mainWordEnglish = "Book",
            mainWordEmoji = "📚",
            extraWords = listOf("کفش", "کرم", "کمک"),
            unlockRewardEmoji = "🐨",
            unlockRewardName = "کوالای خندان",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "گ",
            fullNamePersian = "گاف",
            soundExplanation = "صدای گ مثل گلبرگ‌های رز زیبا",
            mainWordPersian = "گل",
            mainWordEnglish = "Flower",
            mainWordEmoji = "🌹",
            extraWords = listOf("گاو", "گهواره", "گیلاس"),
            unlockRewardEmoji = "🦄",
            unlockRewardName = "اسب تک‌شاخ",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ل",
            fullNamePersian = "لام",
            soundExplanation = "صدای ل مثل لیمو ترش زرد زرق و برق دار",
            mainWordPersian = "لیمو",
            mainWordEnglish = "Lemon",
            mainWordEmoji = "🍋",
            extraWords = listOf("لباس", "لبخند", "لانه"),
            unlockRewardEmoji = "🦎",
            unlockRewardName = "مارمولک سبز",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "م",
            fullNamePersian = "میم",
            soundExplanation = "صدای م مثل ماهی قرمزی حوض بزرگ",
            mainWordPersian = "ماهی",
            mainWordEnglish = "Fish",
            mainWordEmoji = "🐟",
            extraWords = listOf("مادر", "موز", "ماه"),
            unlockRewardEmoji = "🐱",
            unlockRewardName = "گربه ملوس",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ن",
            fullNamePersian = "نون",
            soundExplanation = "صدای ن مثل نقشه گنج پنهان",
            mainWordPersian = "نقشه",
            mainWordEnglish = "Map",
            mainWordEmoji = "🗺️",
            extraWords = listOf("نان", "نرده", "نوه"),
            unlockRewardEmoji = "🦦",
            unlockRewardName = "سمور ابی منگول",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "و",
            fullNamePersian = "واو",
            soundExplanation = "صدای و مثل ورزش زرق و برق دار پر انرژی",
            mainWordPersian = "ورزش",
            mainWordEnglish = "Sport",
            mainWordEmoji = "⚽",
            extraWords = listOf("ورق", "وان", "وزن"),
            unlockRewardEmoji = "🐳",
            unlockRewardName = "نهنگ اقیانوس",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ه",
            fullNamePersian = "ه",
            soundExplanation = "صدای ه مثل هندوانه بزرگ و خوشمزه تابستانی",
            mainWordPersian = "هندوانه",
            mainWordEnglish = "Watermelon",
            mainWordEmoji = "🍉",
            extraWords = listOf("هدهد", "هشت", "هدیه"),
            unlockRewardEmoji = "🦔",
            unlockRewardName = "جوجه تیغی چاق",
            drawingPathGuide = "M 30,30"
        ),
        PersianLetterData(
            letter = "ی",
            fullNamePersian = "یا",
            soundExplanation = "صدای ی مثل یوزپلنگ تندروی ایرانی",
            mainWordPersian = "یوزپلنگ",
            mainWordEnglish = "Cheetah",
            mainWordEmoji = "🐆",
            extraWords = listOf("یک", "یخ", "یار"),
            unlockRewardEmoji = "🐆",
            unlockRewardName = "یوز تیزرو",
            drawingPathGuide = "M 30,30"
        )
    )

    fun getByLetter(charStr: String): PersianLetterData {
        return letters.firstOrNull { it.letter == charStr } ?: letters.first()
    }
}
