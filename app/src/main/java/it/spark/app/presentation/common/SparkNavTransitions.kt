package it.spark.app.presentation.common

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay

/**
 * Determines whether a Navigation 3 scene transition represents switching between distinct
 * top-level navigation bar tabs, even when one or both tab back stacks currently contain nested
 * child destinations or when popping back through the start tab ("exit through home").
 */
internal fun isTopLevelTabSwitch(
    initialContentKeys: List<String>,
    targetContentKeys: List<String>,
    topLevelContentKeys: Set<String>
): Boolean {
    if (topLevelContentKeys.isEmpty()) return false
    val initialTab = initialContentKeys.lastOrNull { it in topLevelContentKeys }
    val targetTab = targetContentKeys.lastOrNull { it in topLevelContentKeys }
    return initialTab != null && targetTab != null && initialTab != targetTab
}

/**
 * Mandatory Material 3 Expressive spring transition specs for every screen in Navigation 3
 * ([NavDisplay]). Every spatial and effects animation is driven exclusively by
 * [MaterialTheme.motionScheme] springs.
 */
@Immutable
class SparkNavTransitions<T : Any>(
    val transitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform,
    val popTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform,
    val predictivePopTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.(Int) -> ContentTransform,
    val tabContentTransform: ContentTransform,
    val sizeTransform: SizeTransform,
    val modalMetadata: Map<String, Any>
)

/**
 * Creates and remembers [SparkNavTransitions] backed exclusively by Material 3 Expressive
 * [MaterialTheme.motionScheme] springs:
 * - Top-level navigation bar section switches (both inside `AnimatedContent` via
 *   [SparkNavTransitions.tabContentTransform] and across `NavDisplay` back stacks including nested
 *   tab stacks and back/predictive-pop): M3 Expressive Spring Fade-Through + Subtle Scale
 *   (`0.95f -> 1f`, Z-index `1f`) so there is zero mid-transition opacity dip or unintended
 *   horizontal slide.
 * - Hierarchical forward navigation: horizontal slide + fade (`targetContentZIndex = 1f`).
 * - Hierarchical backward / predictive back navigation: reverse horizontal slide + fade with
 *   `targetContentZIndex = -1f` so the departing screen always slides cleanly above the parent.
 * - Full-screen modal destinations: vertical sheet slide via [SparkNavTransitions.modalMetadata].
 * - Always pass `sizeTransform = navTransitions.sizeTransform` directly on `NavDisplay`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberSparkNavTransitions(
    topLevelRoutes: Set<NavKey>
): SparkNavTransitions<NavKey> {
    val spatialOffsetSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val spatialFloatSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val defaultEffectsFloatSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastEffectsFloatSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val topLevelContentKeys = remember(topLevelRoutes) {
        topLevelRoutes.map { it.toString() }.toSet()
    }

    return remember(
        spatialOffsetSpec,
        spatialFloatSpec,
        defaultEffectsFloatSpec,
        fastEffectsFloatSpec,
        topLevelContentKeys
    ) {
        val unclippedSizeTransform = SizeTransform(clip = false)

        val sectionTabTransition = ContentTransform(
            targetContentEnter = fadeIn(animationSpec = defaultEffectsFloatSpec) +
                scaleIn(initialScale = 0.95f, animationSpec = spatialFloatSpec),
            initialContentExit = fadeOut(animationSpec = fastEffectsFloatSpec),
            targetContentZIndex = 1f,
            sizeTransform = unclippedSizeTransform
        )

        val forwardTransition = ContentTransform(
            targetContentEnter = slideInHorizontally(
                initialOffsetX = { it / 4 },
                animationSpec = spatialOffsetSpec
            ) + fadeIn(animationSpec = defaultEffectsFloatSpec),
            initialContentExit = slideOutHorizontally(
                targetOffsetX = { -it / 6 },
                animationSpec = spatialOffsetSpec
            ) + fadeOut(animationSpec = fastEffectsFloatSpec),
            targetContentZIndex = 1f,
            sizeTransform = unclippedSizeTransform
        )

        val backwardTransition = ContentTransform(
            targetContentEnter = slideInHorizontally(
                initialOffsetX = { -it / 6 },
                animationSpec = spatialOffsetSpec
            ) + fadeIn(animationSpec = defaultEffectsFloatSpec),
            initialContentExit = slideOutHorizontally(
                targetOffsetX = { it / 4 },
                animationSpec = spatialOffsetSpec
            ) + fadeOut(animationSpec = fastEffectsFloatSpec),
            targetContentZIndex = -1f,
            sizeTransform = unclippedSizeTransform
        )

        fun isTabSwitch(
            initialState: Scene<NavKey>,
            targetState: Scene<NavKey>
        ): Boolean = isTopLevelTabSwitch(
            initialContentKeys = (initialState.previousEntries + initialState.entries)
                .map { it.contentKey.toString() },
            targetContentKeys = (targetState.previousEntries + targetState.entries)
                .map { it.contentKey.toString() },
            topLevelContentKeys = topLevelContentKeys
        )

        val modalMetadata = NavDisplay.transitionSpec {
            ContentTransform(
                targetContentEnter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spatialOffsetSpec
                ) + fadeIn(animationSpec = defaultEffectsFloatSpec),
                initialContentExit = ExitTransition.KeepUntilTransitionsFinished,
                targetContentZIndex = 1f,
                sizeTransform = unclippedSizeTransform
            )
        } + NavDisplay.popTransitionSpec {
            ContentTransform(
                targetContentEnter = EnterTransition.None,
                initialContentExit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spatialOffsetSpec
                ) + fadeOut(animationSpec = fastEffectsFloatSpec),
                targetContentZIndex = -1f,
                sizeTransform = unclippedSizeTransform
            )
        } + NavDisplay.predictivePopTransitionSpec { _ ->
            ContentTransform(
                targetContentEnter = EnterTransition.None,
                initialContentExit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spatialOffsetSpec
                ) + fadeOut(animationSpec = fastEffectsFloatSpec),
                targetContentZIndex = -1f,
                sizeTransform = unclippedSizeTransform
            )
        }

        SparkNavTransitions(
            transitionSpec = {
                if (isTabSwitch(initialState, targetState)) {
                    sectionTabTransition
                } else {
                    forwardTransition
                }
            },
            popTransitionSpec = {
                if (isTabSwitch(initialState, targetState)) {
                    sectionTabTransition
                } else {
                    backwardTransition
                }
            },
            predictivePopTransitionSpec = { _ ->
                if (isTabSwitch(initialState, targetState)) {
                    sectionTabTransition
                } else {
                    backwardTransition
                }
            },
            tabContentTransform = sectionTabTransition,
            sizeTransform = unclippedSizeTransform,
            modalMetadata = modalMetadata
        )
    }
}
