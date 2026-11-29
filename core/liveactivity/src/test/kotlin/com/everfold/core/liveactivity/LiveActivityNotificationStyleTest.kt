package com.everfold.core.liveactivity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveActivityNotificationStyleTest {
    @Test
    fun awaitingInputStyleHasThreeSegmentsTwoPointsAndAttentionColor() {
        val style = buildLiveUpdateProgressStyle(LiveActivityEventKind.AWAITING_INPUT)

        assertTrue(style.isStyledByProgress)
        assertEquals(80, style.progress)
        assertEquals(100, style.progressMax)
        assertEquals(3, style.progressSegments.size)
        assertEquals(2, style.progressPoints.size)
        assertEquals(listOf(30, 80), style.progressPoints.map { it.position })
    }

    @Test
    fun failedStyleUsesDistinctColorFromAwaitingInputAndCompleted() {
        val awaiting = buildLiveUpdateProgressStyle(LiveActivityEventKind.AWAITING_INPUT)
        val failed = buildLiveUpdateProgressStyle(LiveActivityEventKind.FAILED)
        val completed = buildLiveUpdateProgressStyle(LiveActivityEventKind.COMPLETED)

        assertEquals(80, failed.progress)
        assertEquals(100, completed.progress)
        assertEquals(100, completed.progressMax)
        assertNotEquals(awaiting.progressPoints.last().color, failed.progressPoints.last().color)
        assertNotEquals(failed.progressSegments[1].color, completed.progressSegments[1].color)
    }
}
