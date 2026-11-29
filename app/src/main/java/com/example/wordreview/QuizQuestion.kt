package com.example.wordreview

data class QuizQuestion(
    val word: String,
    val options: List<String>,
    val correctIndex: Int
) {
    fun isCorrect(selectedIndex: Int): Boolean =
        selectedIndex == correctIndex
}

val practiceQuestions = listOf(
    QuizQuestion(
        "evaluate",
        listOf("To judge the value of something", "To copy exactly", "To hide something"),
        0
    ),
    QuizQuestion(
        "summarise",
        listOf("To disagree with a claim", "To give the main points briefly", "To add more detail"),
        1
    ),
    QuizQuestion(
        "infer",
        listOf("To repeat a sentence", "To check the spelling", "To draw a conclusion from evidence"),
        2
    ),
    QuizQuestion(
        "justify",
        listOf("To give reasons for a decision", "To remove a paragraph", "To memorise a list"),
        0
    ),
    QuizQuestion(
        "compare",
        listOf("To hide the evidence", "To examine similarities and differences", "To guess at random"),
        1
    )
)