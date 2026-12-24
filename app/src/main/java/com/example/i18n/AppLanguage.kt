package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.AnimalSpecies
import com.example.model.MathOperation

enum class AppLanguage(
    val code: String,
    val shortLabel: String,
    val displayName: String,
    val nativeLabel: String
) {
    ENGLISH("en", "EN", "English", "English"),
    HINDI("hi", "हिं", "Hindi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

object AppStrings {
    // Helper
    fun pick(lang: AppLanguage, en: String, hi: String): String =
        if (lang == AppLanguage.HINDI) hi else en

    // Navigation Tabs
    fun navHome(lang: AppLanguage) = pick(lang, "Home", "होम")
    fun navLearn(lang: AppLanguage) = pick(lang, "Learn", "सीखो")
    fun navGames(lang: AppLanguage) = pick(lang, "Games", "खेल")
    fun navZoo(lang: AppLanguage) = pick(lang, "Zoo", "ज़ू")
    fun navProgress(lang: AppLanguage) = pick(lang, "Progress", "प्रगति")

    // Language toggle
    fun languageTitle(lang: AppLanguage) = pick(lang, "Language / भाषा", "भाषा / Language")
    fun languageSubtitle(lang: AppLanguage) = pick(
        lang,
        "Switch anytime between English and Hindi medium",
        "कभी भी हिन्दी और अंग्रेज़ी के बीच बदलें"
    )
    fun switchLangContentDesc(lang: AppLanguage) = pick(
        lang,
        "Switch to Hindi",
        "अंग्रेज़ी में बदलें"
    )

    // Sound
    fun soundMute(lang: AppLanguage) = pick(lang, "Mute sound", "आवाज़ बंद करें")
    fun soundUnmute(lang: AppLanguage) = pick(lang, "Unmute sound", "आवाज़ चालू करें")

    // Default explorer name
    fun defaultExplorerName(lang: AppLanguage) = pick(lang, "Little Explorer", "छोटा दोस्त")

    // Math Operations
    fun opLabel(lang: AppLanguage, op: MathOperation): String = when (op) {
        MathOperation.ADDITION -> pick(lang, "Addition", "जोड़")
        MathOperation.SUBTRACTION -> pick(lang, "Subtraction", "घटाव")
        MathOperation.MULTIPLICATION -> pick(lang, "Multiply", "गुणा")
        MathOperation.DIVISION -> pick(lang, "Division", "भाग")
        MathOperation.MIXED -> pick(lang, "Mixed Quiz", "मिक्स सवाल")
    }

    fun opShortLabel(lang: AppLanguage, op: MathOperation): String = when (op) {
        MathOperation.ADDITION -> pick(lang, "Add", "जोड़")
        MathOperation.SUBTRACTION -> pick(lang, "Sub", "घटाव")
        MathOperation.MULTIPLICATION -> pick(lang, "Mul", "गुणा")
        MathOperation.DIVISION -> pick(lang, "Div", "भाग")
        MathOperation.MIXED -> pick(lang, "Mix", "मिक्स")
    }

    fun opSubtitle(lang: AppLanguage, op: MathOperation, grade: Int): String = when (op) {
        MathOperation.ADDITION -> when (grade) {
            1 -> pick(lang, "Easy sums up to 20", "20 तक आसान जोड़")
            2 -> pick(lang, "2-digit sums", "2-अंकों का जोड़")
            3 -> pick(lang, "2 & 3-digit sums", "2 और 3 अंकों का जोड़")
            4 -> pick(lang, "Sums up to 999", "999 तक बड़ा जोड़")
            else -> pick(lang, "Fast big sums", "तेज़ बड़े जोड़")
        }
        MathOperation.SUBTRACTION -> when (grade) {
            1 -> pick(lang, "Take away within 20", "20 तक घटाव")
            2 -> pick(lang, "2-digit take away", "2-अंकों का घटाव")
            3 -> pick(lang, "3-digit differences", "3-अंकों का घटाव")
            4 -> pick(lang, "Big differences", "बड़ा घटाव")
            else -> pick(lang, "Tricky take away", "चुनौती भरा घटाव")
        }
        MathOperation.MULTIPLICATION -> when (grade) {
            1 -> pick(lang, "Fun ×2 and ×5", "आसान ×2 और ×5")
            2 -> pick(lang, "Tables ×2 to ×10", "2 से 10 के पहाड़े")
            3 -> pick(lang, "Tables ×2 to ×12", "2 से 12 के पहाड़े")
            4 -> pick(lang, "2-digit × 1-digit", "2-अंक × 1-अंक गुणा")
            else -> pick(lang, "Big times puzzles", "बड़े गुणा सवाल")
        }
        MathOperation.DIVISION -> when (grade) {
            1 -> pick(lang, "Share equally by 2", "2 में बराबर बाँटना")
            2 -> pick(lang, "Share ÷2, ÷3, ÷5", "÷2, ÷3, ÷5 बाँटना")
            3 -> pick(lang, "Facts up to 100", "100 तक भाग")
            4 -> pick(lang, "Share ÷2 to ÷12", "÷2 से ÷12 तक भाग")
            else -> pick(lang, "Smart division", "मज़ेदार भाग")
        }
        MathOperation.MIXED -> pick(lang, "All + − × ÷ together!", "सारे + − × ÷ एक साथ!")
    }

    // Class Grade labels
    fun classTitle(lang: AppLanguage, grade: Int) = pick(lang, "Class $grade", "कक्षा $grade")
    fun classMathTitle(lang: AppLanguage, grade: Int) = pick(lang, "Class $grade Math", "कक्षा $grade गणित")

    // Animal names & cheers
    fun animalName(lang: AppLanguage, species: AnimalSpecies): String = when (species) {
        AnimalSpecies.LION -> pick(lang, "Leo Lion", "लियो शेर")
        AnimalSpecies.BUNNY -> pick(lang, "Barnaby Bunny", "बार्नबी खरगोश")
        AnimalSpecies.PANDA -> pick(lang, "Pip Panda", "पिप पांडा")
        AnimalSpecies.FROG -> pick(lang, "Freddie Frog", "फ्रेडी मेंढक")
        AnimalSpecies.ELEPHANT -> pick(lang, "Ellie Elephant", "एली हाथी")
        AnimalSpecies.MONKEY -> pick(lang, "Coco Monkey", "कोको बंदर")
        AnimalSpecies.OWL -> pick(lang, "Ollie Owl", "ऑली उल्लू")
        AnimalSpecies.ZEBRA -> pick(lang, "Zara Zebra", "ज़ारा ज़ेबरा")
    }

    fun animalSpeciesLabel(lang: AppLanguage, species: AnimalSpecies): String = when (species) {
        AnimalSpecies.LION -> pick(lang, "Brave Cub", "बहादुर दोस्त")
        AnimalSpecies.BUNNY -> pick(lang, "Meadow Hopper", "फुदकने वाला")
        AnimalSpecies.PANDA -> pick(lang, "Bamboo Counter", "गिनती उस्ताद")
        AnimalSpecies.FROG -> pick(lang, "Lily Leaper", "ऊँची छलांग")
        AnimalSpecies.ELEPHANT -> pick(lang, "River Splasher", "ताक़तवर दोस्त")
        AnimalSpecies.MONKEY -> pick(lang, "Vine Swinger", "नटखट उस्ताद")
        AnimalSpecies.OWL -> pick(lang, "Wise Professor", "समझदार गुरु")
        AnimalSpecies.ZEBRA -> pick(lang, "Savanna Sprinter", "तेज़ धावक")
    }

    fun animalCheer(lang: AppLanguage, species: AnimalSpecies): String = when (species) {
        AnimalSpecies.LION -> pick(lang, "Roar-some math power!", "वाह! शेर जैसी ताक़त!")
        AnimalSpecies.BUNNY -> pick(lang, "Hop right into numbers!", "आओ गिनती में कूदें!")
        AnimalSpecies.PANDA -> pick(lang, "Bamboo-tiful thinking!", "शाबाश! बढ़िया सोच!")
        AnimalSpecies.FROG -> pick(lang, "Ribbit! You leaped right!", "टर््र! बिल्कुल सही छलांग!")
        AnimalSpecies.ELEPHANT -> pick(lang, "Big brain, big splash!", "बड़ा दिमाग, शानदार काम!")
        AnimalSpecies.MONKEY -> pick(lang, "Ooh-ooh! Banana bonus!", "बहुत बढ़िया! केला इनाम!")
        AnimalSpecies.OWL -> pick(lang, "Hoo-ray! Super sharp!", "वाह! बहुत तेज़ दिमाग!")
        AnimalSpecies.ZEBRA -> pick(lang, "Stripes of speed!", "सुपर तेज़ रफ़्तार!")
    }

    // Home screen
    fun hiGreeting(lang: AppLanguage, name: String): String {
        val display = if (lang == AppLanguage.HINDI && name == "Little Explorer") {
            "दोस्त"
        } else {
            name.substringBefore(' ')
        }
        return pick(lang, "Hi, $display!", "नमस्ते, $display!")
    }
    fun tapTopicSubtitle(lang: AppLanguage) = pick(
        lang,
        "Tap any topic below to start!",
        "शुरू करने के लिए नीचे कोई भी विषय चुनें!"
    )
    fun mixedChallengeTitle(lang: AppLanguage) = pick(lang, "Mixed Animal Challenge", "मिक्स गणित चुनौती")
    fun learnWithAnimalsBtn(lang: AppLanguage) = pick(
        lang,
        "Learn + − × ÷ & Tables With Animals",
        "जानवरों के साथ + − × ÷ और पहाड़े सीखें"
    )
    fun dailyGoalLabel(lang: AppLanguage, solved: Int, goal: Int = 12) = pick(
        lang,
        "Stars Earned: $solved • Keep playing for a surprise chest!",
        "मिले सितारे: $solved • इनाम बक्से के लिए खेलते रहो!"
    )

    // Quiz screen
    fun questionOf(lang: AppLanguage, current: Int, total: Int) = pick(
        lang,
        "Question $current of $total",
        "सवाल $current / $total"
    )
    fun missingNumberBadge(lang: AppLanguage) = pick(lang, "Find the Missing Number!", "छुपा हुआ नंबर ढूँढो!")
    fun operationQuestionBadge(lang: AppLanguage, op: MathOperation) = pick(
        lang,
        "${opLabel(lang, op)} Question",
        "${opLabel(lang, op)} का सवाल"
    )
    fun hint(lang: AppLanguage) = pick(lang, "Hint", "संकेत")
    fun hideHint(lang: AppLanguage) = pick(lang, "Hide Hint", "छुपाओ")
    fun rightFeedback(lang: AppLanguage, ans: Int) = pick(
        lang,
        "Awesome! $ans is right!",
        "बहुत बढ़िया! $ans बिल्कुल सही है!"
    )
    fun wrongFeedback(lang: AppLanguage, ans: Int) = pick(
        lang,
        "Good try! The answer is $ans",
        "अच्छी कोशिश! सही जवाब $ans है"
    )
    fun quizFinishTitle(lang: AppLanguage, good: Boolean) = if (good) {
        pick(lang, "Roar-some Job!", "शाबाश! कमाल कर दिया!")
    } else {
        pick(lang, "Nice Try, Explorer!", "अच्छी कोशिश! फिर खेलो!")
    }
    fun questionsRight(lang: AppLanguage) = pick(lang, "Questions Right", "सही जवाब")
    fun scoreEarned(lang: AppLanguage) = pick(lang, "Score Earned", "मिले अंक")
    fun bestStreak(lang: AppLanguage) = pick(lang, "Best Streak", "लगातार सही")
    fun inARow(lang: AppLanguage, count: Int) = pick(lang, "$count in a row", "लगातार $count बार")
    fun acornsEarnedLabel(lang: AppLanguage) = pick(lang, "Acorns Earned", "मिले अखरोट")
    fun acornsPlus(lang: AppLanguage, count: Int) = pick(lang, "+$count Acorns", "+$count अखरोट")
    fun playAgain(lang: AppLanguage) = pick(lang, "Play Again", "फिर से खेलो")
    fun backToHome(lang: AppLanguage) = pick(lang, "Back to Home", "होम पर जाओ")
    fun backToMiniGames(lang: AppLanguage) = pick(lang, "Back to Mini-Games", "खेलों पर जाओ")
    fun backContentDesc(lang: AppLanguage) = pick(lang, "Back", "वापस")

    // Hints
    fun questionHint(
        lang: AppLanguage,
        op: MathOperation,
        left: Int,
        right: Int,
        result: Int,
        isMissing: Boolean
    ): String = if (isMissing) {
        when (op) {
            MathOperation.ADDITION -> pick(
                lang,
                "What number added to $left makes $result?",
                "$left में क्या जोड़ें कि $result बन जाए?"
            )
            MathOperation.SUBTRACTION -> pick(
                lang,
                "Start at $left and take away how many to leave $result?",
                "$left में से कितना घटाएँ कि $result बचे?"
            )
            MathOperation.MULTIPLICATION -> pick(
                lang,
                "$left times what number equals $result?",
                "$left को किससे गुणा करें कि $result आए?"
            )
            else -> pick(
                lang,
                "$left shared into how many equal groups gives $result?",
                "$left को कितने बराबर समूहों में बाँटें कि $result आए?"
            )
        }
    } else {
        when (op) {
            MathOperation.ADDITION -> pick(
                lang,
                "Put $left and $right together!",
                "$left और $right को एक साथ गिनो!"
            )
            MathOperation.SUBTRACTION -> pick(
                lang,
                "Start with $left and count back $right!",
                "$left में से $right कम कर दो!"
            )
            MathOperation.MULTIPLICATION -> pick(
                lang,
                "Make $left groups of $right each!",
                "$right-$right के $left समूह बनाओ!"
            )
            else -> pick(
                lang,
                "Share $left treats equally into $right groups!",
                "$left चीज़ों को $right दोस्तों में बराबर बाँटो!"
            )
        }
    }

    // Learn screen
    fun learnTitle(lang: AppLanguage) = pick(lang, "Learn Basic Math", "आसान गणित सीखो")
    fun learnSubtitle(lang: AppLanguage) = pick(
        lang,
        "Pick +, −, ×, ÷ or Tables to learn with animals!",
        "+, −, ×, ÷ या पहाड़ा चुनकर मज़े से सीखो!"
    )
    fun tablesShort(lang: AppLanguage) = pick(lang, "Table", "पहाड़ा")
    fun tablesHeader(lang: AppLanguage, n: Int) = pick(
        lang,
        "Times Table of $n",
        "$n का पहाड़ा"
    )
    fun tablesTip(lang: AppLanguage) = pick(
        lang,
        "Tap any row to hear a chime and practice!",
        "किसी भी लाइन पर टैप करके याद करो!"
    )
    fun opExplainBanner(lang: AppLanguage, op: MathOperation): String = when (op) {
        MathOperation.ADDITION -> pick(
            lang,
            "Addition means putting animal groups TOGETHER!",
            "जोड़ मतलब सबको एक साथ मिलाना!"
        )
        MathOperation.SUBTRACTION -> pick(
            lang,
            "Subtraction means some animals HOP AWAY!",
            "घटाव मतलब कुछ कम हो जाना या चले जाना!"
        )
        MathOperation.MULTIPLICATION -> pick(
            lang,
            "Multiplication means EQUAL GROUPS of animals!",
            "गुणा मतलब बराबर-बराबर समूह बनाना!"
        )
        MathOperation.DIVISION, MathOperation.MIXED -> pick(
            lang,
            "Division means SHARING treats EQUALLY!",
            "भाग मतलब चीज़ों को बराबर बाँटना!"
        )
    }
    fun additionStory(lang: AppLanguage, l: Int, r: Int, res: Int) = pick(
        lang,
        "$l bunnies + $r frogs = $res friends together!",
        "$l खरगोश + $r मेंढक = कुल $res दोस्त!"
    )
    fun subtractionStory(lang: AppLanguage, l: Int, r: Int, res: Int) = pick(
        lang,
        "$l monkeys, $r swung away = $res monkeys left!",
        "$l बंदर थे, $r चले गए = $res बंदर बचे!"
    )
    fun multiplicationStory(lang: AppLanguage, l: Int, r: Int, res: Int) = pick(
        lang,
        "$l nests with $r owls each = $res owls total!",
        "$l घोंसलों में $r-$r उल्लू = कुल $res उल्लू!"
    )
    fun divisionStory(lang: AppLanguage, l: Int, r: Int, res: Int) = pick(
        lang,
        "$l stars shared among $r pandas = $res stars each!",
        "$l सितारे $r पांडा में बराबर बाँटे = हर एक को $res!"
    )
    fun stepperFirst(lang: AppLanguage, op: MathOperation) =
        if (op == MathOperation.DIVISION) pick(lang, "Total", "कुल")
        else pick(lang, "First", "पहला")
    fun stepperSecond(lang: AppLanguage, op: MathOperation) = when (op) {
        MathOperation.MULTIPLICATION -> pick(lang, "In Each", "हर समूह में")
        MathOperation.DIVISION -> pick(lang, "Friends", "दोस्त")
        else -> pick(lang, "Second", "दूसरा")
    }
    fun animateStoryBtn(lang: AppLanguage) = pick(lang, "Animate!", "एनीमेशन देखो!")
    fun playQuizBtn(lang: AppLanguage) = pick(lang, "Play Quiz!", "क्विज़ खेलो!")

    // Mini-games hub & games
    fun miniGamesTitle(lang: AppLanguage) = pick(lang, "Animal Mini-Games", "मज़ेदार गणित खेल")
    fun miniGamesSubtitle(lang: AppLanguage, grade: Int) = pick(
        lang,
        "Class $grade games! Earn bonus acorns & unlock surprise chests.",
        "कक्षा $grade के खेल! ज़्यादा अखरोट और इनाम जीतो।"
    )
    fun highScoreBadge(lang: AppLanguage, score: Long) = pick(
        lang,
        "High Score: $score pts",
        "सबसे अच्छा स्कोर: $score अंक"
    )
    fun playNow(lang: AppLanguage) = pick(lang, "Play Now", "अभी खेलो")

    fun lionGameTitle(lang: AppLanguage) = pick(lang, "Feed the Hungry Lion", "भूखे शेर को खिलाओ")
    fun lionGameDesc(lang: AppLanguage) = pick(
        lang,
        "45-second fast quiz! Answer quickly to feed Leo and build a combo.",
        "45 सेकंड का तेज़ खेल! सही जवाब देकर लियो को खाना खिलाओ।"
    )
    fun lionGameBadge(lang: AppLanguage) = pick(lang, "SPEED QUIZ", "तेज़ खेल")
    fun lionGameHint(lang: AppLanguage, streak: Int) = if (streak >= 3) {
        pick(lang, "Combo ${streak}x! Keep feeding Leo!", "${streak}x कॉम्बो! वाह, लगे रहो!")
    } else {
        pick(lang, "Tap the yummy answer!", "सही जवाब पर टैप करो!")
    }
    fun blitzDoneTitle(lang: AppLanguage) = pick(lang, "Snack Blitz Complete!", "समय समाप्त! बढ़िया खेला!")
    fun blitzDoneSubtitle(lang: AppLanguage, treats: Int, best: Int) = pick(
        lang,
        "$treats treats fed • Best Streak ${best}x",
        "$treats सही जवाब • लगातार ${best}x"
    )

    fun frogGameTitle(lang: AppLanguage) = pick(lang, "Frog Pond Hop", "मेंढक तालाब कूद")
    fun frogGameDesc(lang: AppLanguage) = pick(
        lang,
        "Help Freddie Frog jump across 7 lily pads by picking the right answer!",
        "सही जवाब चुनकर फ्रेडी मेंढक को 7 पत्तों के पार पहुँचाओ!"
    )
    fun frogGameBadge(lang: AppLanguage) = pick(lang, "JUMP PUZZLE", "छलांग पहेली")
    fun frogGamePrompt(lang: AppLanguage) = pick(
        lang,
        "Solve to jump to the next pad!",
        "अगले पत्ते पर कूदने के लिए हल करो!"
    )
    fun frogDoneTitle(lang: AppLanguage) = pick(lang, "Across the Pond!", "तालाब पार कर लिया!")
    fun frogDoneSubtitle(lang: AppLanguage, pads: Int) = pick(
        lang,
        "Hopped all $pads lily pads!",
        "सभी $pads पत्तों पर सफल छलांग!"
    )

    fun pairGameTitle(lang: AppLanguage) = pick(lang, "Animal Pair Match", "जोड़ी मिलाओ खेल")
    fun pairGameDesc(lang: AppLanguage) = pick(
        lang,
        "Flip cards to match equations like 3 × 4 with the answer 12!",
        "कार्ड पलटकर सवाल (जैसे 3 × 4) को सही जवाब (12) से मिलाओ!"
    )
    fun pairGameBadge(lang: AppLanguage) = pick(lang, "MEMORY MATCH", "याददाश्त खेल")
    fun pairGameTip(lang: AppLanguage) = pick(
        lang,
        "Tap two cards to match a question with its answer!",
        "दो कार्ड खोलकर सवाल और जवाब की जोड़ी बनाओ!"
    )
    fun pairDoneTitle(lang: AppLanguage) = pick(lang, "All Pairs Matched!", "सारी जोड़ियाँ मिल गईं!")
    fun pairDoneSubtitle(lang: AppLanguage, moves: Int) = pick(
        lang,
        "Matched 6 pairs in $moves tries!",
        "$moves चालों में 6 जोड़ियाँ मिलाईं!"
    )

    fun pointsLabel(lang: AppLanguage, pts: Int) = pick(lang, "$pts Points", "$pts अंक")
    fun ptsShort(lang: AppLanguage, pts: Int) = pick(lang, "$pts pts", "$pts अंक")
    fun bonusAcornsEarned(lang: AppLanguage, count: Int) = pick(
        lang,
        "+$count Golden Acorns Earned!",
        "+$count सुनहरे अखरोट मिले!"
    )

    // Rewards / Zoo screen
    fun sanctuaryTitle(lang: AppLanguage) = pick(lang, "Animal Sanctuary", "पशु चिड़ियाघर")
    fun sanctuarySubtitle(lang: AppLanguage) = pick(
        lang,
        "Adopt friends with Acorns & pick your study buddy!",
        "अखरोट से नए दोस्त अपनाओ और साथी चुनो!"
    )
    fun zooCompanionsTitle(lang: AppLanguage, unlocked: Int, total: Int) = pick(
        lang,
        "Zoo Companions ($unlocked/$total)",
        "चिड़ियाघर के दोस्त ($unlocked/$total)"
    )
    fun activeBuddy(lang: AppLanguage) = pick(lang, "Active Buddy", "चुना गया दोस्त")
    fun selectBuddy(lang: AppLanguage) = pick(lang, "Select Buddy", "दोस्त चुनो")
    fun adoptCost(lang: AppLanguage, cost: Int) = pick(lang, "Adopt • $cost", "अपनाओ • $cost")
    fun milestoneBadgesTitle(lang: AppLanguage, unlocked: Int, total: Int) = pick(
        lang,
        "Milestone Badges ($unlocked/$total)",
        "इनाम बैज ($unlocked/$total)"
    )

    fun badgeTitle(lang: AppLanguage, id: String, fallback: String): String = when (id) {
        "first_star" -> pick(lang, "First Gold Star", "पहला सुनहरा सितारा")
        "streak_5" -> pick(lang, "5-in-a-Row Flame", "लगातार 5 सही")
        "streak_10" -> pick(lang, "Unstoppable 10x", "सुपरस्टार 10x")
        "class_1_hero" -> pick(lang, "Meadow Hero", "गणित हीरो")
        "class_3_explorer" -> pick(lang, "Savanna Explorer", "जंगल विजेता")
        "class_5_wizard" -> pick(lang, "Math Wizard", "गणित जादूगर")
        "chest_hunter" -> pick(lang, "Treasure Hunter", "ख़ज़ाना खोजी")
        "zoo_keeper" -> pick(lang, "Zoo Keeper", "ज़ू रक्षक")
        else -> fallback
    }

    fun badgeDesc(lang: AppLanguage, id: String, fallback: String): String = when (id) {
        "first_star" -> pick(lang, "Complete your very first math quiz!", "अपना पहला गणित क्विज़ पूरा करो!")
        "streak_5" -> pick(lang, "Get 5 right answers in a row!", "लगातार 5 सही जवाब दो!")
        "streak_10" -> pick(lang, "Hit an awesome 10-question streak!", "लगातार 10 सही जवाब दो!")
        "class_1_hero" -> pick(lang, "Earn 10+ total stars!", "कुल 10 या ज़्यादा सितारे कमाओ!")
        "class_3_explorer" -> pick(lang, "Reach 25 total stars!", "कुल 25 सितारे कमाओ!")
        "class_5_wizard" -> pick(lang, "Solve 50 math questions correctly!", "50 सवाल सही हल करो!")
        "chest_hunter" -> pick(lang, "Open your first mystery chest!", "पहला इनाम बक्सा खोलो!")
        "zoo_keeper" -> pick(lang, "Unlock 4 cute animal friends!", "4 प्यारे जानवर दोस्त अपनाओ!")
        else -> fallback
    }

    // Treasure Chest
    fun chestDefaultTitle(lang: AppLanguage) = pick(lang, "Surprise Jungle Chest!", "चमकीला इनाम बक्सा!")
    fun chestStreakTitle(lang: AppLanguage) = pick(lang, "Amazing Streak Chest!", "शानदार स्ट्रीक बक्सा!")
    fun chestRecordTitle(lang: AppLanguage) = pick(lang, "Mini-Game Record Chest!", "नया रिकॉर्ड बक्सा!")
    fun chestBonusAcorns(lang: AppLanguage, bonus: Int) = pick(
        lang,
        "+$bonus Bonus Golden Acorns!",
        "+$bonus बोनस सुनहरे अखरोट!"
    )
    fun chestBody(lang: AppLanguage) = pick(
        lang,
        "Great effort unlocked a surprise jungle reward!",
        "बढ़िया मेहनत से तुम्हें एक सरप्राइज़ इनाम मिला!"
    )
    fun collectAcorns(lang: AppLanguage) = pick(lang, "Collect Acorns!", "अखरोट लो!")

    // Progress screen
    fun progressTitle(lang: AppLanguage) = pick(lang, "Progress Tracker", "मेरी प्रगति")
    fun progressSubtitle(lang: AppLanguage, name: String): String {
        val display = if (lang == AppLanguage.HINDI && name == "Little Explorer") "छोटा दोस्त" else name
        return pick(lang, "Offline progress for $display", "$display की ऑफ़लाइन प्रगति")
    }
    fun editNameBtn(lang: AppLanguage) = pick(lang, "Name", "नाम")
    fun statStars(lang: AppLanguage) = pick(lang, "Stars", "सितारे")
    fun statAccuracy(lang: AppLanguage) = pick(lang, "Accuracy", "सही %")
    fun statSolved(lang: AppLanguage) = pick(lang, "Solved", "हल सवाल")
    fun statBestStreak(lang: AppLanguage) = pick(lang, "Best Streak", "सर्वश्रेष्ठ")
    fun operationMasteryTitle(lang: AppLanguage) = pick(lang, "Operation Mastery", "विषय की तैयारी")
    fun notPracticedYet(lang: AppLanguage) = pick(lang, "Not practiced yet", "अभी अभ्यास नहीं किया")
    fun classStarsTitle(lang: AppLanguage) = pick(lang, "Class 1 to 5 Stars", "कक्षा 1 से 5 के सितारे")
    fun recentAdventuresTitle(lang: AppLanguage) = pick(lang, "Recent Activity", "हाल की गतिविधि")
    fun recentEmptyText(lang: AppLanguage) = pick(
        lang,
        "Complete a math quiz or mini-game to see your activity log here!",
        "अपनी प्रगति देखने के लिए कोई क्विज़ या खेल पूरा करो!"
    )
    fun sessionModeLabel(lang: AppLanguage, mode: String, grade: Int): String = when (mode) {
        "hippo_blitz" -> pick(lang, "Lion Snack Blitz", "शेर तेज़ खेल")
        "frog_hop" -> pick(lang, "Frog Pond Hop", "मेंढक तालाब कूद")
        "pair_match" -> pick(lang, "Pair Match", "जोड़ी मिलाओ")
        else -> pick(lang, "Class $grade Quiz", "कक्षा $grade क्विज़")
    }
    fun sessionDetail(lang: AppLanguage, correct: Int, total: Int, score: Int) = pick(
        lang,
        "$correct/$total correct • $score pts",
        "$correct/$total सही • $score अंक"
    )
    fun resetProgressBtn(lang: AppLanguage) = pick(lang, "Reset Progress", "प्रगति रीसेट करें")
    fun explorerNameDialogTitle(lang: AppLanguage) = pick(lang, "Explorer Name", "बच्चे का नाम")
    fun childNameLabel(lang: AppLanguage) = pick(lang, "Child's Name", "नाम लिखें")
    fun saveBtn(lang: AppLanguage) = pick(lang, "Save", "सेव करें")
    fun cancelBtn(lang: AppLanguage) = pick(lang, "Cancel", "रद्द करें")
    fun resetDialogTitle(lang: AppLanguage) = pick(lang, "Reset All Progress?", "सारी प्रगति हटाएँ?")
    fun resetDialogBody(lang: AppLanguage) = pick(
        lang,
        "This clears earned stars, acorns, badges, and saved quiz scores on this device.",
        "इससे इस फ़ोन के सभी सितारे, अखरोट, बैज और स्कोर हट जाएँगे।"
    )
    fun resetConfirmBtn(lang: AppLanguage) = pick(lang, "Reset", "रीसेट करें")
    fun keepProgressBtn(lang: AppLanguage) = pick(lang, "Keep Progress", "रहने दें")

    // Snackbar messages
    fun msgNameUpdated(lang: AppLanguage) = pick(lang, "Explorer name updated!", "नाम बदल दिया गया!")
    fun msgProgressReset(lang: AppLanguage) = pick(
        lang,
        "Progress reset. Ready for a fresh start!",
        "प्रगति रीसेट हो गई। नई शुरुआत के लिए तैयार!"
    )
    fun msgBuddySelected(lang: AppLanguage, animal: AnimalSpecies) = pick(
        lang,
        "${animalName(lang, animal)} is now your study buddy!",
        "${animalName(lang, animal)} अब तुम्हारा साथी है!"
    )
    fun msgAnimalAdopted(lang: AppLanguage, animal: AnimalSpecies) = pick(
        lang,
        "Hooray! You adopted ${animalName(lang, animal)}!",
        "वाह! तुमने ${animalName(lang, animal)} को अपना लिया!"
    )
    fun msgNeedMoreAcorns(lang: AppLanguage, needed: Long, animal: AnimalSpecies) = pick(
        lang,
        "Earn $needed more acorns to adopt ${animalName(lang, animal)}!",
        "${animalName(lang, animal)} के लिए $needed और अखरोट कमाओ!"
    )
    fun msgBonusAcornsClaimed(lang: AppLanguage, bonus: Int) = pick(
        lang,
        "+$bonus Bonus Acorns from the Jungle Chest!",
        "इनाम बक्से से +$bonus बोनस अखरोट मिले!"
    )
}
