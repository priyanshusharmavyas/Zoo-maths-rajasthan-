package com.example.curriculum

import androidx.compose.ui.graphics.Color
import com.example.model.AnimalSpecies
import com.example.model.BadgeDefinition
import com.example.model.ClassGradeInfo
import com.example.model.LevelNode
import com.example.model.MathOperation
import com.example.model.MathQuestion
import com.example.ui.theme.ZooColors
import kotlin.math.max
import kotlin.random.Random

object MathCurriculumEngine {

    val classGrades: List<ClassGradeInfo> = listOf(
        ClassGradeInfo(1, "Class 1", "Bunny Meadow (1–20)", AnimalSpecies.BUNNY, ZooColors.AdditionGreen),
        ClassGradeInfo(2, "Class 2", "Panda Bamboo (Up to 99)", AnimalSpecies.PANDA, ZooColors.SkyBlue),
        ClassGradeInfo(3, "Class 3", "Lion Savanna (Tables & 3-Digit)", AnimalSpecies.LION, Color(0xFFF59E0B)),
        ClassGradeInfo(4, "Class 4", "Elephant River (Big Numbers)", AnimalSpecies.ELEPHANT, ZooColors.MultiplicationBlue),
        ClassGradeInfo(5, "Class 5", "Owl Treehouse (Master Puzzles)", AnimalSpecies.OWL, ZooColors.DivisionPurple)
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition("first_star", "First Gold Star", "Complete your very first math level!", ZooColors.StarYellow),
        BadgeDefinition("streak_5", "5-in-a-Row Flame", "Get 5 right answers in a row!", ZooColors.SubtractionCoral),
        BadgeDefinition("streak_10", "Unstoppable 10x", "Hit an awesome 10-question streak!", ZooColors.DivisionPurple),
        BadgeDefinition("class_1_hero", "Meadow Hero", "Earn 10+ stars or master Class 1!", ZooColors.AdditionGreen),
        BadgeDefinition("class_3_explorer", "Savanna Explorer", "Reach 25 total stars across levels!", Color(0xFFF59E0B)),
        BadgeDefinition("class_5_wizard", "Math Wizard", "Solve 50 math puzzles correctly!", ZooColors.MultiplicationBlue),
        BadgeDefinition("chest_hunter", "Treasure Hunter", "Open your first mystery jungle chest!", ZooColors.AcornBrown),
        BadgeDefinition("zoo_keeper", "Zoo Keeper", "Unlock 4 cute animal friends!", ZooColors.PondTeal)
    )

    fun levelsForClass(grade: Int): List<LevelNode> {
        val g = grade.coerceIn(1, 5)
        val animal1 = when (g) {
            1 -> AnimalSpecies.BUNNY
            2 -> AnimalSpecies.PANDA
            3 -> AnimalSpecies.LION
            4 -> AnimalSpecies.ELEPHANT
            else -> AnimalSpecies.OWL
        }
        return listOf(
            LevelNode("c${g}_l1", g, 1, "Sunny Addition", additionLevelSubtitle(g), MathOperation.ADDITION, animal1),
            LevelNode("c${g}_l2", g, 2, "Safari Subtraction", subtractionLevelSubtitle(g), MathOperation.SUBTRACTION, AnimalSpecies.MONKEY),
            LevelNode("c${g}_l3", g, 3, "Multiply Meadow", multiplicationLevelSubtitle(g), MathOperation.MULTIPLICATION, AnimalSpecies.FROG),
            LevelNode("c${g}_l4", g, 4, "Sharing River", divisionLevelSubtitle(g), MathOperation.DIVISION, AnimalSpecies.ELEPHANT),
            LevelNode("c${g}_l5", g, 5, "Crown Boss Puzzle", "Mixed puzzles & mystery numbers!", MathOperation.MIXED, AnimalSpecies.ZEBRA)
        )
    }

    private fun additionLevelSubtitle(grade: Int): String = when (grade) {
        1 -> "Add cute groups up to 20"
        2 -> "2-digit sums up to 99"
        3 -> "2 & 3-digit safari sums"
        4 -> "Big river sums up to 999"
        else -> "Rapid sums & missing parts"
    }

    private fun subtractionLevelSubtitle(grade: Int): String = when (grade) {
        1 -> "Take away within 20"
        2 -> "2-digit take away"
        3 -> "3-digit jungle differences"
        4 -> "Multi-digit river subtraction"
        else -> "Missing number differences"
    }

    private fun multiplicationLevelSubtitle(grade: Int): String = when (grade) {
        1 -> "Fun ×2 and ×5 animal groups"
        2 -> "Times tables ×2 to ×5 & ×10"
        3 -> "Full tables ×2 to ×12"
        4 -> "2-digit × 1-digit adventures"
        else -> "2-digit × 2-digit & factor puzzles"
    }

    private fun divisionLevelSubtitle(grade: Int): String = when (grade) {
        1 -> "Share treats equally by 2"
        2 -> "Equal groups ÷2, ÷3, ÷5"
        3 -> "Division facts up to 100"
        4 -> "Larger river sharing ÷2 to ÷12"
        else -> "Missing divisor & multi-step ÷"
    }

    fun generateQuestions(
        classGrade: Int,
        operation: MathOperation,
        count: Int = 6,
        allowPuzzles: Boolean = true
    ): List<MathQuestion> {
        val grade = classGrade.coerceIn(1, 5)
        val ops = if (operation == MathOperation.MIXED) {
            listOf(
                MathOperation.ADDITION,
                MathOperation.SUBTRACTION,
                MathOperation.MULTIPLICATION,
                MathOperation.DIVISION
            )
        } else {
            listOf(operation)
        }

        return List(count) { index ->
            val op = ops[index % ops.size]
            val makePuzzle = allowPuzzles && (index == count - 1 || (grade >= 3 && index % 3 == 2))
            generateSingleQuestion(grade, op, makePuzzle, index)
        }
    }

    fun generateSingleQuestion(
        classGrade: Int,
        operation: MathOperation,
        missingOperandPuzzle: Boolean = false,
        seedIndex: Int = 0
    ): MathQuestion {
        val actualOp = if (operation == MathOperation.MIXED) {
            listOf(
                MathOperation.ADDITION,
                MathOperation.SUBTRACTION,
                MathOperation.MULTIPLICATION,
                MathOperation.DIVISION
            ).random()
        } else {
            operation
        }

        var left = 1
        var right = 1
        var result = 2
        val animal = AnimalSpecies.entries[seedIndex % AnimalSpecies.entries.size]

        when (actualOp) {
            MathOperation.ADDITION -> {
                when (classGrade) {
                    1 -> { left = Random.nextInt(1, 11); right = Random.nextInt(1, 10) }
                    2 -> { left = Random.nextInt(10, 55); right = Random.nextInt(5, 45) }
                    3 -> { left = Random.nextInt(25, 250); right = Random.nextInt(15, 190) }
                    4 -> { left = Random.nextInt(120, 650); right = Random.nextInt(80, 450) }
                    else -> { left = Random.nextInt(250, 1500); right = Random.nextInt(150, 950) }
                }
                result = left + right
            }

            MathOperation.SUBTRACTION -> {
                when (classGrade) {
                    1 -> { right = Random.nextInt(1, 9); left = right + Random.nextInt(1, 11) }
                    2 -> { right = Random.nextInt(6, 38); left = right + Random.nextInt(8, 55) }
                    3 -> { right = Random.nextInt(20, 160); left = right + Random.nextInt(25, 240) }
                    4 -> { right = Random.nextInt(75, 420); left = right + Random.nextInt(90, 580) }
                    else -> { right = Random.nextInt(150, 850); left = right + Random.nextInt(180, 1200) }
                }
                result = left - right
            }

            MathOperation.MULTIPLICATION -> {
                when (classGrade) {
                    1 -> { left = Random.nextInt(1, 6); right = if (Random.nextBoolean()) 2 else 5 }
                    2 -> { left = Random.nextInt(2, 10); right = listOf(2, 3, 4, 5, 10).random() }
                    3 -> { left = Random.nextInt(2, 13); right = Random.nextInt(2, 13) }
                    4 -> { left = Random.nextInt(11, 35); right = Random.nextInt(3, 10) }
                    else -> { left = Random.nextInt(12, 45); right = Random.nextInt(6, 16) }
                }
                result = left * right
            }

            MathOperation.DIVISION, MathOperation.MIXED -> {
                val divisor = when (classGrade) {
                    1 -> 2
                    2 -> listOf(2, 3, 5).random()
                    3 -> Random.nextInt(2, 11)
                    4 -> Random.nextInt(3, 13)
                    else -> Random.nextInt(4, 16)
                }
                val quotient = when (classGrade) {
                    1 -> Random.nextInt(1, 7)
                    2 -> Random.nextInt(2, 10)
                    3 -> Random.nextInt(2, 13)
                    4 -> Random.nextInt(4, 18)
                    else -> Random.nextInt(6, 28)
                }
                right = divisor
                result = quotient
                left = divisor * quotient
            }
        }

        val answerValue: Int
        val prompt: String
        val hint: String
        if (missingOperandPuzzle) {
            answerValue = right
            prompt = "$left ${actualOp.symbol} ? = $result"
            hint = when (actualOp) {
                MathOperation.ADDITION -> "What number added to $left makes $result?"
                MathOperation.SUBTRACTION -> "Start at $left and take away how many to leave $result?"
                MathOperation.MULTIPLICATION -> "$left times what number equals $result?"
                else -> "$left shared into how many equal groups gives $result?"
            }
        } else {
            answerValue = result
            prompt = "$left ${actualOp.symbol} $right = ?"
            hint = when (actualOp) {
                MathOperation.ADDITION -> "Put $left and $right together!"
                MathOperation.SUBTRACTION -> "Start with $left and count back $right!"
                MathOperation.MULTIPLICATION -> "Make $left groups of $right each!"
                else -> "Share $left treats equally into $right groups!"
            }
        }

        val visualGroups = buildVisualGroups(actualOp, left, right, result)
        val options = buildOptions(answerValue)

        return MathQuestion(
            id = "q_${System.nanoTime()}_$seedIndex",
            operation = actualOp,
            leftOperand = left,
            rightOperand = right,
            correctAnswer = answerValue,
            options = options,
            promptText = prompt,
            isMissingOperandPuzzle = missingOperandPuzzle,
            visualAnimal = animal,
            storyHint = hint,
            visualGroups = visualGroups,
            resultValue = result
        )
    }

    private fun buildVisualGroups(
        op: MathOperation,
        left: Int,
        right: Int,
        result: Int
    ): List<Int> = when (op) {
        MathOperation.ADDITION -> listOf(left.coerceAtMost(10), right.coerceAtMost(10))
        MathOperation.SUBTRACTION -> listOf(left.coerceAtMost(12), right.coerceAtMost(left.coerceAtMost(12)))
        MathOperation.MULTIPLICATION -> List(left.coerceIn(1, 5)) { right.coerceIn(1, 6) }
        MathOperation.DIVISION, MathOperation.MIXED -> List(right.coerceIn(1, 5)) { result.coerceIn(1, 6) }
    }

    private fun buildOptions(correct: Int): List<Int> {
        val set = linkedSetOf(correct)
        val spread = max(3, (correct * 0.25f).toInt().coerceAtMost(24))
        var guard = 0
        while (set.size < 4 && guard < 80) {
            guard++
            val delta = when (guard % 4) {
                0 -> Random.nextInt(1, 4)
                1 -> -Random.nextInt(1, 4)
                2 -> Random.nextInt(2, spread + 2)
                else -> -Random.nextInt(2, spread + 2)
            }
            val candidate = correct + delta
            if (candidate >= 0 && candidate != correct) {
                set.add(candidate)
            }
        }
        var fallback = 1
        while (set.size < 4) {
            if (correct + fallback !in set) set.add(correct + fallback)
            fallback++
        }
        return set.toList().shuffled()
    }
}
