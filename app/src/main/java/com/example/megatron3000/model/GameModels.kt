package com.example.megatron3000.model

enum class Difficulty(
    val title: String,
    val secondsPerWord: Int
) {
    HARD("СЛОЖНАЯ", 3),
    MEDIUM("СРЕДНЯЯ", 5),
    EASY("ЛЁГКАЯ", 9)
}

enum class DiceType(
    val sides: Int,
    val label: String
) {
    D6(6, "D6"),
    D10(10, "D10"),
    D12(12, "D12"),
    D20(20, "D20"),
    D100(100, "D100")
}

/**
 * Типы игральных костей из ТЗ «Генератор игральных костей».
 */
enum class DiceKind(
    val sides: Int,
    val title: String,
    val shapeName: String
) {
    D4(4, "d4", "четырёхгранник"),
    D6(6, "d6", "шестигранник"),
    D8(8, "d8", "восьмигранник"),
    D10(10, "d10", "десятигранник"),
    D12(12, "d12", "двенадцатигранник"),
    D20(20, "d20", "двадцатигранник")
}

sealed class Screen {
    data object MainMenu : Screen()
    data object DiceSelection : Screen()
    data class Gameplay(val wordCount: Int) : Screen()
    data class Victory(
        val timeSpentSeconds: Int,
        val totalTimeSeconds: Int,
        val mistakes: Int
    ) : Screen()
    data class Defeat(
        val wordsCompleted: Int,
        val totalWords: Int,
        val mistakes: Int
    ) : Screen()
}
