package com.everfold.android.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.everfold.android.R
import com.everfold.core.designsystem.component.EverfoldEmptyState
import com.everfold.core.designsystem.icon.EverfoldIcons
import com.everfold.core.designsystem.theme.LocalAnimationSpeed
import com.everfold.core.designsystem.theme.effectsSpecFor
import com.everfold.core.designsystem.theme.spatialSpecFor
import com.everfold.core.model.AgentSessionSummary
import com.everfold.core.model.AnimationSpeed
import com.everfold.feature.nodes.NodeEditorScreen
import com.everfold.feature.nodes.NodesScreen
import com.everfold.feature.sessions.SessionDetailScreen
import com.everfold.feature.sessions.archived.ArchivedSessionsScreen
import com.everfold.feature.sessions.search.SessionSearchScreen
import com.everfold.feature.settings.SettingsScreen
import com.everfold.feature.settings.screen.AboutSettingsScreen
import com.everfold.feature.settings.screen.AppearanceSettingsScreen
import com.everfold.feature.settings.screen.LanguageSettingsScreen
import com.everfold.feature.settings.screen.PermissionsSettingsScreen
import com.everfold.feature.settings.screen.SessionSettingsScreen

private const val FADE_THROUGH_INITIAL_SCALE = 0.92f
private const val SLIDE_DIVISOR = 12
private const val NODES_SCENE_KEY = "nodes"
private const val SETTINGS_SCENE_KEY = "settings"

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun AppNavDisplay(
    backStack: NavBackStack<NavKey>,
    activeSessionId: String?,
    onSessionCreate: (String) -> Unit,
    onNewSession: () -> Unit,
    onSelectSessionFromSubPage: (String) -> Unit,
    onOpenSessionMenu: (AgentSessionSummary) -> Unit,
    onOpenNodes: () -> Unit,
    onDismissIme: () -> Unit,
    onOpenDrawer: (() -> Unit)?,
) {
    val animationSpeed = LocalAnimationSpeed.current
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    val popBack: () -> Unit = {
        onDismissIme()
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    NavDisplay(
        backStack = backStack,
        onBack = popBack,
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        sceneStrategies = listOf(listDetailStrategy),
        transitionSpec = {
            if (backStack.size > 1) forwardSlideTransition(animationSpeed) else peerFadeThroughTransition(animationSpeed)
        },
        popTransitionSpec = { popSlideTransition(animationSpeed) },
        predictivePopTransitionSpec = { _ -> popSlideTransition(animationSpeed) },
        entryProvider =
            entryProvider {
                entry<AppDestination.Session> {
                    SessionDetailScreen(
                        sessionId = activeSessionId,
                        onOpenDrawer = onOpenDrawer,
                        onSessionCreate = onSessionCreate,
                        onNewSession = onNewSession,
                        onOpenSessionMenu = onOpenSessionMenu,
                        onOpenNodes = onOpenNodes,
                    )
                }
                entry<AppDestination.SessionSearch> {
                    SessionSearchScreen(onBack = popBack, onSelectSession = onSelectSessionFromSubPage)
                }
                entry<AppDestination.ArchivedSessions> {
                    ArchivedSessionsScreen(onBack = popBack, onSelectSession = onSelectSessionFromSubPage)
                }
                nodesEntries(backStack = backStack, onOpenDrawer = onOpenDrawer, onDismissIme = onDismissIme, onBack = popBack)
                settingsEntries(backStack = backStack, onOpenDrawer = onOpenDrawer, onDismissIme = onDismissIme, onBack = popBack)
            },
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun EntryProviderScope<NavKey>.nodesEntries(
    backStack: NavBackStack<NavKey>,
    onOpenDrawer: (() -> Unit)?,
    onDismissIme: () -> Unit,
    onBack: () -> Unit,
) {
    entry<AppDestination.Nodes>(
        metadata =
            ListDetailSceneStrategy.listPane(
                sceneKey = NODES_SCENE_KEY,
                detailPlaceholder = {
                    AdaptiveDetailPlaceholder(
                        iconRes = EverfoldIcons.Hub,
                        titleRes = R.string.adaptive_nodes_placeholder_title,
                        subtitleRes = R.string.adaptive_nodes_placeholder_subtitle,
                    )
                },
            ),
    ) {
        NodesScreen(
            onOpenDrawer = onOpenDrawer,
            onCreateNode = {
                onDismissIme()
                backStack.openDetail(AppDestination.NodeEditor(profileId = null)) { it is AppDestination.NodeEditor }
            },
            onEditNode = { profileId ->
                onDismissIme()
                backStack.openDetail(AppDestination.NodeEditor(profileId = profileId)) { it is AppDestination.NodeEditor }
            },
        )
    }
    entry<AppDestination.NodeEditor>(
        metadata = ListDetailSceneStrategy.detailPane(sceneKey = NODES_SCENE_KEY),
    ) { key ->
        NodeEditorScreen(
            profileId = key.profileId,
            onBack = onBack,
        )
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun EntryProviderScope<NavKey>.settingsEntries(
    backStack: NavBackStack<NavKey>,
    onOpenDrawer: (() -> Unit)?,
    onDismissIme: () -> Unit,
    onBack: () -> Unit,
) {
    val detailMetadata = ListDetailSceneStrategy.detailPane(sceneKey = SETTINGS_SCENE_KEY)
    entry<AppDestination.Settings>(
        metadata =
            ListDetailSceneStrategy.listPane(
                sceneKey = SETTINGS_SCENE_KEY,
                detailPlaceholder = {
                    AdaptiveDetailPlaceholder(
                        iconRes = EverfoldIcons.Tune,
                        titleRes = R.string.adaptive_settings_placeholder_title,
                        subtitleRes = R.string.adaptive_settings_placeholder_subtitle,
                    )
                },
            ),
    ) {
        SettingsScreen(
            onOpenDrawer = onOpenDrawer,
            onOpenSection = { section ->
                onDismissIme()
                backStack.openDetail(section.toDestination(), NavKey::isSettingsDetail)
            },
        )
    }
    entry<AppDestination.SettingsAppearance>(metadata = detailMetadata) { AppearanceSettingsScreen(onBack = onBack) }
    entry<AppDestination.SettingsLanguage>(metadata = detailMetadata) { LanguageSettingsScreen(onBack = onBack) }
    entry<AppDestination.SettingsSessions>(metadata = detailMetadata) {
        SessionSettingsScreen(
            onBack = onBack,
            onOpenArchivedSessions = {
                onDismissIme()
                backStack.add(AppDestination.ArchivedSessions)
            },
        )
    }
    entry<AppDestination.SettingsPermissions>(metadata = detailMetadata) { PermissionsSettingsScreen(onBack = onBack) }
    entry<AppDestination.SettingsAbout>(metadata = detailMetadata) { AboutSettingsScreen(onBack = onBack) }
}

@Composable
private fun AdaptiveDetailPlaceholder(
    @DrawableRes iconRes: Int,
    @StringRes titleRes: Int,
    @StringRes subtitleRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        EverfoldEmptyState(
            iconRes = iconRes,
            title = stringResource(titleRes),
            subtitle = stringResource(subtitleRes),
        )
    }
}

private fun NavBackStack<NavKey>.openDetail(
    target: AppDestination,
    isDetailInGroup: (NavKey) -> Boolean,
) {
    if (lastOrNull() == target) return
    while (lastOrNull()?.let(isDetailInGroup) == true) {
        removeAt(lastIndex)
    }
    add(target)
}

private fun NavKey.isSettingsDetail(): Boolean =
    this is AppDestination.SettingsAppearance ||
        this is AppDestination.SettingsLanguage ||
        this is AppDestination.SettingsSessions ||
        this is AppDestination.SettingsPermissions ||
        this is AppDestination.SettingsAbout

private fun peerFadeThroughTransition(speed: AnimationSpeed): ContentTransform =
    if (speed == AnimationSpeed.OFF) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        val spatialFloatSpec = speed.spatialSpecFor<Float>()
        val effectsFloatSpec = speed.effectsSpecFor<Float>()
        (fadeIn(effectsFloatSpec) + scaleIn(spatialFloatSpec, initialScale = FADE_THROUGH_INITIAL_SCALE)) togetherWith
            fadeOut(effectsFloatSpec)
    }

private fun forwardSlideTransition(speed: AnimationSpeed): ContentTransform =
    if (speed == AnimationSpeed.OFF) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        val spatialOffsetSpec = speed.spatialSpecFor<IntOffset>()
        val effectsFloatSpec = speed.effectsSpecFor<Float>()
        (fadeIn(effectsFloatSpec) + slideInHorizontally(spatialOffsetSpec) { it / SLIDE_DIVISOR }) togetherWith
            (fadeOut(effectsFloatSpec) + slideOutHorizontally(spatialOffsetSpec) { -it / SLIDE_DIVISOR })
    }

private fun popSlideTransition(speed: AnimationSpeed): ContentTransform =
    if (speed == AnimationSpeed.OFF) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        val spatialOffsetSpec = speed.spatialSpecFor<IntOffset>()
        val effectsFloatSpec = speed.effectsSpecFor<Float>()
        (fadeIn(effectsFloatSpec) + slideInHorizontally(spatialOffsetSpec) { -it / SLIDE_DIVISOR }) togetherWith
            (fadeOut(effectsFloatSpec) + slideOutHorizontally(spatialOffsetSpec) { it / SLIDE_DIVISOR })
    }
