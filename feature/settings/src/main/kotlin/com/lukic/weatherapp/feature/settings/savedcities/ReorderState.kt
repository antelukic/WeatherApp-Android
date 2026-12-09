package com.lukic.weatherapp.feature.settings.savedcities

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import java.util.Collections
import kotlinx.coroutines.flow.collectLatest

/**
 * Drag to reorder for a short list. The dragged item follows the finger and swaps places with a neighbour once
 * it covers half of it; on release, [onMove] gets the item and its new index when it moved.
 *
 * While dragging, and after the drop until a new list arrives, the list shows its own order, so rows don't
 * jump back while the new order is stored. A dropped item stays lifted while [settleDrops] eases it into its place.
 */
@Stable
internal class ReorderState<T>(private val onMove: (item: T, toIndex: Int) -> Unit) {
    /** The item being dragged, or `null`. */
    var dragged: T? by mutableStateOf(null)
        private set

    /** The item just dropped and settling into its place, or `null`. */
    var dropped: T? by mutableStateOf(null)
        private set

    /** How far the [dragged] or [dropped] item is drawn from its place in the list, in pixels. */
    var dragOffset by mutableFloatStateOf(0f)
        private set

    /** The latest list from storage; only read by gestures, so it isn't snapshot state. */
    var items: List<T> = emptyList()
        set(value) {
            field = value
            // Forget the rows that left the list.
            heights.keys.retainAll(value.toSet())
        }

    private var local: LocalOrder<T>? by mutableStateOf(null)
    private val heights = mutableMapOf<T, Int>()
    private var startIndex = -1

    /** The order to show: the list's own while it differs from [items], otherwise [items]. */
    fun order(items: List<T>): List<T> = local?.takeIf { it.base === items }?.order ?: items

    /** Whether [item] is drawn above the others: while it is dragged and while it settles after the drop. */
    fun isLifted(item: T): Boolean = item == dragged || item == dropped

    fun onItemSized(item: T, height: Int) {
        heights[item] = height
    }

    fun start(item: T) {
        val order = order(items)
        startIndex = order.indexOf(item)
        if (startIndex == -1) return
        local = LocalOrder(base = items, order = order)
        dropped = null
        dragged = item
        dragOffset = 0f
    }

    fun dragBy(delta: Float) {
        val item = dragged ?: return
        val order = local?.order?.toMutableList() ?: return
        var index = order.indexOf(item)
        var offset = dragOffset + delta
        var next = order.heightAt(index + 1)
        while (next != null && offset >= next / 2) {
            Collections.swap(order, index, ++index)
            offset -= next
            next = order.heightAt(index + 1)
        }
        var previous = order.heightAt(index - 1)
        while (previous != null && offset <= -previous / 2) {
            Collections.swap(order, index, --index)
            offset += previous
            previous = order.heightAt(index - 1)
        }
        // The first and last items stop at the list's ends.
        if (index == 0) offset = offset.coerceAtLeast(0f)
        if (index == order.lastIndex) offset = offset.coerceAtMost(0f)
        dragOffset = offset
        local = local?.copy(order = order)
    }

    fun end() {
        val item = dragged ?: return
        val local = local
        dragged = null
        dropped = item
        // When the stored list changed during the drag (e.g. an undo landed), the dragged order is out of date.
        if (local == null || local.base !== items) return
        val toIndex = local.order.indexOf(item)
        if (toIndex != startIndex) onMove(item, toIndex)
    }

    /** Eases each dropped item from where it was let go into its place; runs until cancelled. */
    suspend fun settleDrops() {
        snapshotFlow { dropped }.collectLatest { item ->
            if (item == null) return@collectLatest
            animate(initialValue = dragOffset, targetValue = 0f, animationSpec = spring()) { value, _ ->
                // A new drag may start before this one is cancelled; it owns the offset then.
                if (dropped == item) dragOffset = value
            }
            dropped = null
        }
    }

    /** The measured height of the item at [index], or `null` when there is none. */
    private fun List<T>.heightAt(index: Int): Float? = getOrNull(index)?.let(heights::get)?.toFloat()

    /** The list's own [order], shown until the list it started from, [base], is replaced. */
    private data class LocalOrder<T>(val base: List<T>, val order: List<T>)
}

/** A [ReorderState] for [items], reporting moves to the latest [onMove]. */
@Composable
internal fun <T> rememberReorderState(items: List<T>, onMove: (item: T, toIndex: Int) -> Unit): ReorderState<T> {
    val currentOnMove by rememberUpdatedState(onMove)
    val state = remember { ReorderState<T> { item, toIndex -> currentOnMove(item, toIndex) } }
    SideEffect { state.items = items }
    LaunchedEffect(state) { state.settleDrops() }
    return state
}

/**
 * Drags [item] in [state]: right away when [afterLongPress] is false (a drag handle), or after a long press (the
 * whole row). The phone vibrates the moment dragging starts, so the user feels the row lift.
 */
internal fun <T> Modifier.dragToReorder(
    state: ReorderState<T>,
    item: T,
    haptics: HapticFeedback,
    afterLongPress: Boolean = false,
): Modifier = pointerInput(state, item, afterLongPress) {
    if (afterLongPress) {
        detectDragGesturesAfterLongPress(
            onDragStart = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                state.start(item)
            },
            onDragEnd = state::end,
            onDragCancel = state::end,
            onDrag = { change, amount ->
                change.consume()
                state.dragBy(amount.y)
            },
        )
    } else {
        detectVerticalDragGestures(
            onDragStart = {
                haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                state.start(item)
            },
            onDragEnd = state::end,
            onDragCancel = state::end,
            onVerticalDrag = { change, delta ->
                change.consume()
                state.dragBy(delta)
            },
        )
    }
}
