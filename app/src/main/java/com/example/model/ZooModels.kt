package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ZooColors

enum class MathOperation(
    val symbol: String,
    val label: String,
    val color: Color,
    val shadowColor: Color,
    val softBg: Color
) {
    ADDITION("+", "Addition", ZooColors.AdditionGreen, ZooColors.AdditionGreenShadow, ZooColors.SoftGreenBg),
    SUBTRACTION("−", "Subtraction", ZooColors.SubtractionCoral, ZooColors.SubtractionCoralShadow, ZooColors.SoftRedBg),
    MULTIPLICATION("×", "Multiply", ZooColors.MultiplicationBlue, ZooColors.MultiplicationBlueShadow, ZooColors.SoftBlueBg),
    DIVISION("÷", "Division", ZooColors.DivisionPurple, ZooColors.DivisionPurpleShadow, ZooColors.SoftPurpleBg),
    MIXED("★", "Mixed Quest", Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFFFEF3C7))
}

enum class AnimalSpecies(
    val id: String,
    val displayName: String,
    val speciesLabel: String,
    val unlockCost: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val cheerMessage: String
) {
    LION("lion", "Leo Lion", "Brave Cub", 0, Color(0xFFF59E0B), Color(0xFFFEF3C7), "Roar-some math power!"),
    BUNNY("bunny", "Barnaby Bunny", "Meadow Hopper", 0, Color(0xFFEC4899), Color(0xFFFCE7F3), "Hop right into numbers!"),
    PANDA("panda", "Pip Panda", "Bamboo Counter", 30, Color(0xFF1E293B), Color(0xFFE2E8F0), "Bamboo-tiful thinking!"),
    FROG("frog", "Freddie Frog", "Lily Leaper", 40, Color(0xFF10B981), Color(0xFFD1FAE5), "Ribbit! You leaped right!"),
    ELEPHANT("elephant", "Ellie Elephant", "River Splasher", 50, Color(0xFF3B82F6), Color(0xFFDBEAFE), "Big brain, big splash!"),
    MONKEY("monkey", "Coco Monkey", "Vine Swinger", 60, Color(0xFFB45309), Color(0xFFFEF3C7), "Ooh-ooh! Banana bonus!"),
    OWL("owl", "Ollie Owl", "Wise Professor", 75, Color(0xFF8B5CF6), Color(0xFFEDE9FE), "Hoo-ray! Super sharp!"),
    ZEBRA("zebra", "Zara Zebra", "Savanna Sprinter", 90, Color(0xFF0D9488), Color(0xFFCCFBF1), "Stripes of speed!");

    companion object {
        fun fromId(id: String): AnimalSpecies =
            entries.firstOrNull { it.id == id } ?: LION
    }
}

data class ClassGradeInfo(
    val grade: Int,
    val title: String,
    val subtitle: String,
    val guideAnimal: AnimalSpecies,
    val accentColor: Color
)

data class LevelNode(
    val levelId: String,
    val classGrade: Int,
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val operation: MathOperation,
    val animal: AnimalSpecies
)

data class MathQuestion(
    val id: String,
    val operation: MathOperation,
    val leftOperand: Int,
    val rightOperand: Int,
    val correctAnswer: Int,
    val options: List<Int>,
    val promptText: String,
    val isMissingOperandPuzzle: Boolean,
    val visualAnimal: AnimalSpecies,
    val storyHint: String,
    val visualGroups: List<Int>,
    val resultValue: Int = correctAnswer
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val color: Color
)

data class UserProfileDto(
    val userId: String = "local_explorer",
    val displayName: String = "Little Explorer",
    val selectedClass: Long = 1L,
    val activeAnimalId: String = "lion",
    val totalStars: Long = 0L,
    val acorns: Long = 25L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val questionsSolved: Long = 0L,
    val questionsCorrect: Long = 0L,
    val additionCorrect: Long = 0L,
    val additionTotal: Long = 0L,
    val subtractionCorrect: Long = 0L,
    val subtractionTotal: Long = 0L,
    val multiplicationCorrect: Long = 0L,
    val multiplicationTotal: Long = 0L,
    val divisionCorrect: Long = 0L,
    val divisionTotal: Long = 0L,
    val unlockedAnimals: List<String> = listOf("lion", "bunny"),
    val unlockedBadges: List<String> = emptyList(),
    val miniGameBestScore: Long = 0L,
    val chestsOpened: Long = 0L,
    val soundEnabled: Boolean = true,
    val languageCode: String = "en"
)

data class LevelProgressDto(
    val id: String = "",
    val classGrade: Long = 1L,
    val levelNumber: Long = 1L,
    val stars: Long = 0L,
    val bestScore: Long = 0L,
    val attempts: Long = 1L
)

data class PracticeSessionDto(
    val id: String = "",
    val mode: String = "quest",
    val operation: String = "ADDITION",
    val classGrade: Long = 1L,
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalCount: Long = 1L,
    val starsEarned: Long = 0L,
    val acornsEarned: Long = 0L
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
