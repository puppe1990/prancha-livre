package br.com.pranchalivre.app.domain

object SeedContent {
    const val BOARD_ID = "board-falar"
    const val BOARD_NAME = "Falar"
    const val ROUTINE_ID = "routine-dia"
    const val ROUTINE_NAME = "Rotina do dia"
    const val routineName = ROUTINE_NAME

    val board = Board(id = BOARD_ID, name = BOARD_NAME, position = 0)
    val routine = Routine(id = ROUTINE_ID, name = ROUTINE_NAME)

    val cards: List<Card> = listOf(
        seedCard(1, "xixi", "🚽"),
        seedCard(2, "água", "💧"),
        seedCard(3, "comer", "🍽️"),
        seedCard(4, "ajuda", "🆘"),
        seedCard(5, "banho", "🛁"),
        seedCard(6, "dormir", "😴"),
        seedCard(7, "youtube", "▶️"),
        seedCard(8, "folha", "📄"),
        seedCard(9, "cachorro", "🐶"),
        seedCard(10, "brincar", "🧩"),
        seedCard(11, "pintar", "🎨"),
        seedCard(12, "parar", "⏹️"),
        seedCard(13, "mcdonalds", "🍟"),
        seedCard(14, "frango", "🍗"),
        seedCard(15, "suco", "🧃"),
        seedCard(16, "banana", "🍌"),
        seedCard(17, "pão", "🍞"),
        seedCard(18, "ovo", "🥚"),
        seedCard(19, "bolacha", "🍪"),
        seedCard(20, "papai", "👨"),
        seedCard(21, "mamãe", "👩"),
        seedCard(22, "sim", "👍"),
        seedCard(23, "não", "👎"),
        seedCard(24, "vestir roupa", "👕"),
        seedCard(25, "fralda", "🧷"),
        seedCard(26, "sapato", "👟"),
        seedCard(27, "escovar o dente", "🪥"),
        seedCard(28, "abraço", "🤗"),
        seedCard(29, "casa", "🏠"),
    )

    val routineSteps: List<RoutineStep> = listOf(
        seedStep(1, "Chegar", "🚪"),
        seedStep(2, "Comer", "🍽️"),
        seedStep(3, "Folhas", "📄"),
        seedStep(4, "Banho", "🛁"),
        seedStep(5, "McDonald's", "🍟"),
        seedStep(6, "Voltar para casa", "🏠"),
    )

    private fun seedCard(position: Int, label: String, emoji: String): Card = Card(
        id = "seed-%02d".format(position),
        boardId = BOARD_ID,
        label = label,
        spokenText = null,
        imageKind = ImageKind.EMOJI,
        emoji = emoji,
        photoFile = null,
        audioFile = null,
        position = position - 1,
    )

    private fun seedStep(position: Int, label: String, emoji: String): RoutineStep = RoutineStep(
        id = "step-%02d".format(position),
        routineId = ROUTINE_ID,
        label = label,
        imageKind = ImageKind.EMOJI,
        emoji = emoji,
        photoFile = null,
        position = position - 1,
    )
}
