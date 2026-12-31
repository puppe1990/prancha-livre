package br.com.pranchalivre.app.domain

data class StoredRoutine(val stepIndex: Int, val epochDay: Long)

data class RoutineProgressState(val stepIndex: Int, val finished: Boolean)

object RoutineProgress {
    fun normalize(stored: StoredRoutine?, today: Long, stepCount: Int): RoutineProgressState {
        if (stepCount <= 0) return RoutineProgressState(stepIndex = 0, finished = true)
        if (stored == null ||
            stored.epochDay != today
        ) {
            return RoutineProgressState(stepIndex = 0, finished = false)
        }
        if (stored.stepIndex !in
            0..stepCount
        ) {
            return RoutineProgressState(stepIndex = 0, finished = false)
        }
        return RoutineProgressState(
            stepIndex = stored.stepIndex,
            finished =
            stored.stepIndex >= stepCount
        )
    }

    fun advance(state: RoutineProgressState, stepCount: Int): RoutineProgressState {
        if (stepCount <= 0) return RoutineProgressState(stepIndex = 0, finished = true)
        val next = (state.stepIndex + 1).coerceAtMost(stepCount)
        return RoutineProgressState(stepIndex = next, finished = next >= stepCount)
    }
}
