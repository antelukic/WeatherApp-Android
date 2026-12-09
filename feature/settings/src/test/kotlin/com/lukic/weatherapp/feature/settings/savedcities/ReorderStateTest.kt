package com.lukic.weatherapp.feature.settings.savedcities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReorderStateTest {

    private val moves = mutableListOf<Pair<String, Int>>()
    private val items = listOf("a", "b", "c")
    private val state = ReorderState<String> { item, toIndex -> moves += item to toIndex }.apply {
        items = this@ReorderStateTest.items
        this@ReorderStateTest.items.forEach { onItemSized(it, ROW_HEIGHT) }
    }

    @Test
    fun `dragging past half a neighbour swaps with it and reports the move on release`() {
        state.start("a")
        state.dragBy(ROW_HEIGHT / 2f + 1)

        assertEquals(listOf("b", "a", "c"), state.order(items))
        assertEquals(-ROW_HEIGHT / 2f + 1, state.dragOffset)

        state.dragBy(ROW_HEIGHT.toFloat())
        state.end()

        assertEquals(listOf("b", "c", "a"), state.order(items))
        assertEquals(listOf("a" to 2), moves)
        assertNull(state.dragged)
        assertEquals("a", state.dropped)
        assertTrue(state.isLifted("a"))
    }

    @Test
    fun `a drag over a list that changed meanwhile moves nothing`() {
        state.start("a")
        state.dragBy(ROW_HEIGHT * 2f)
        state.items = listOf("a", "c")

        state.end()

        assertEquals(emptyList<Pair<String, Int>>(), moves)
    }

    @Test
    fun `dragging less than half a neighbour moves nothing`() {
        state.start("b")
        state.dragBy(-ROW_HEIGHT / 2f + 1)
        state.end()

        assertEquals(items, state.order(items))
        assertEquals(emptyList<Pair<String, Int>>(), moves)
    }

    @Test
    fun `the first and last rows stop at the list's ends`() {
        state.start("a")
        state.dragBy(-ROW_HEIGHT.toFloat())
        assertEquals(0f, state.dragOffset)

        state.dragBy(ROW_HEIGHT * 10f)
        assertEquals(listOf("b", "c", "a"), state.order(items))
        assertEquals(0f, state.dragOffset)
    }

    @Test
    fun `the dropped order shows until a new list arrives`() {
        state.start("c")
        state.dragBy(-ROW_HEIGHT * 2f)
        state.end()

        assertEquals(listOf("c", "a", "b"), state.order(items))
        val stored = listOf("c", "a", "b")
        assertEquals(stored, state.order(stored))
        assertEquals(listOf("x"), state.order(listOf("x")))
    }

    private companion object {
        const val ROW_HEIGHT = 100
    }
}
