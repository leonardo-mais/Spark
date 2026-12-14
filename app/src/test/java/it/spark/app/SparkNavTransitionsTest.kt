package it.spark.app

import it.spark.app.presentation.common.isTopLevelTabSwitch
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SparkNavTransitionsTest {

    private val topLevelKeys = setOf("TabA", "TabB", "TabC")

    @Test
    fun directSwitchBetweenTopLevelTabs_returnsTrue() {
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA"),
                targetContentKeys = listOf("TabA", "TabB"),
                topLevelContentKeys = topLevelKeys
            )
        )
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "TabB"),
                targetContentKeys = listOf("TabA", "TabC"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun switchFromNestedTabStackToAnotherTab_returnsTrue() {
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "DetailA"),
                targetContentKeys = listOf("TabA", "DetailA", "TabB"),
                topLevelContentKeys = topLevelKeys
            )
        )
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "DetailA"),
                targetContentKeys = listOf("TabA", "TabB"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun switchToAnotherTabThatAlreadyHasNestedDetail_returnsTrue() {
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA"),
                targetContentKeys = listOf("TabA", "TabB", "DetailB"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun backOrPredictivePopFromSecondaryTabToStartTab_returnsTrue() {
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "TabB"),
                targetContentKeys = listOf("TabA"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun hierarchicalPushWithinSameTab_returnsFalse() {
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA"),
                targetContentKeys = listOf("TabA", "Settings"),
                topLevelContentKeys = topLevelKeys
            )
        )
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "TabB"),
                targetContentKeys = listOf("TabA", "TabB", "DetailB"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun hierarchicalPopWithinSameTab_returnsFalse() {
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "TabB", "DetailB"),
                targetContentKeys = listOf("TabA", "TabB"),
                topLevelContentKeys = topLevelKeys
            )
        )
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA", "Settings"),
                targetContentKeys = listOf("TabA"),
                topLevelContentKeys = topLevelKeys
            )
        )
    }

    @Test
    fun emptyTopLevelKeys_returnsFalse() {
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = listOf("TabA"),
                targetContentKeys = listOf("TabB"),
                topLevelContentKeys = emptySet()
            )
        )
    }

    @Test
    fun singlePaneSceneWithPreviousEntries_resolvesTabAncestorCorrectly() {
        // Simulates SinglePaneScene where `previousEntries + entries` reconstructs the full stack
        val initialFullStack = listOf("TabA") + listOf("DetailA")
        val targetFullStack = listOf("TabA", "TabB") + listOf("DetailB")
        assertTrue(
            isTopLevelTabSwitch(
                initialContentKeys = initialFullStack,
                targetContentKeys = targetFullStack,
                topLevelContentKeys = topLevelKeys
            )
        )

        val sameTabPopInitial = listOf("TabA", "TabB") + listOf("DetailB")
        val sameTabPopTarget = listOf("TabA") + listOf("TabB")
        assertFalse(
            isTopLevelTabSwitch(
                initialContentKeys = sameTabPopInitial,
                targetContentKeys = sameTabPopTarget,
                topLevelContentKeys = topLevelKeys
            )
        )
    }
}
