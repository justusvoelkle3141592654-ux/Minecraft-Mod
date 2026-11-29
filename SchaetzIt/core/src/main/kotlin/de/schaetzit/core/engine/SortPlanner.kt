package de.schaetzit.core.engine

import de.schaetzit.core.model.GameAction
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Question

/**
 * Comfort sorting (setting "Automatische Sortierung").
 *
 * Rule safety: automatic sorting is only offered where the correct order is already decided and
 * visible to everybody, i.e. it never takes over a decision of the player:
 * - [Phase.CORRECT_BLOCKS]: after a justified doubt the control window is open and the player has
 *   to copy the order shown there – a purely mechanical task.
 * Not allowed: the player's own estimate ([Phase.PLACE]) and the secret final re-sort
 * ([Phase.FINAL_RESORT]), both are decisions.
 */
object SortPlanner {

    fun autoSortAllowed(state: GameState): Boolean =
        state.phase == Phase.CORRECT_BLOCKS && state.windowOpen && state.arrangement.isNotEmpty()

    /**
     * Minimal sequence of moves (item, target index) that turns [current] into [target], each move
     * expressed like a drag & drop: take the item out and insert it at the index of the list
     * without it. Items already in a correct relative position (longest increasing subsequence)
     * stay where they are, so the animation only moves what really has to move.
     */
    fun plan(current: List<Int>, target: List<Int>): List<Pair<Int, Int>> {
        require(current.toSet() == target.toSet() && current.size == target.size) { "same items expected" }
        val rank = target.withIndex().associate { it.value to it.index }
        val keep = longestIncreasing(current.map { rank.getValue(it) }).map { current[it] }.toSet()
        val work = current.toMutableList()
        val moves = mutableListOf<Pair<Int, Int>>()
        // insert the remaining items one after another, in target order
        for (item in target) {
            if (item in keep) continue
            work.remove(item)
            // position: right after the closest preceding item (in target order) that is already placed correctly
            val placed = target.takeWhile { it != item }.filter { it in keep || moves.any { m -> m.first == it } }
            val idx = if (placed.isEmpty()) 0 else work.indexOf(placed.last()) + 1
            work.add(idx, item)
            moves += item to idx
        }
        check(work == target) { "plan failed: $work != $target" }
        return moves
    }

    /** The moves as game actions for [playerId]; empty when sorting is not allowed or not needed. */
    fun actions(state: GameState, question: Question, playerId: String): List<GameAction.PlaceBlock> {
        if (!autoSortAllowed(state)) return emptyList()
        val target = question.correctOrder(state.arrangement)
        return plan(state.arrangement, target).map { (item, idx) -> GameAction.PlaceBlock(playerId, item, idx) }
    }

    /** Indices (into [values]) of one longest strictly increasing subsequence. */
    private fun longestIncreasing(values: List<Int>): List<Int> {
        if (values.isEmpty()) return emptyList()
        val n = values.size
        val len = IntArray(n) { 1 }
        val prev = IntArray(n) { -1 }
        for (i in 0 until n) for (j in 0 until i) if (values[j] < values[i] && len[j] + 1 > len[i]) { len[i] = len[j] + 1; prev[i] = j }
        var best = len.indices.maxBy { len[it] }
        val out = ArrayDeque<Int>()
        while (best >= 0) { out.addFirst(best); best = prev[best] }
        return out.toList()
    }
}
