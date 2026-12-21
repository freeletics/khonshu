package com.freeletics.sample.main

import com.freeletics.flowredux2.FlowReduxStateMachineFactory
import com.freeletics.flowredux2.initializeWith
import com.freeletics.khonshu.navigation.HostNavigator
import com.freeletics.khonshu.navigation.deeplinks.DeepLinkHandler
import com.freeletics.khonshu.navigation.deeplinks.LaunchInfo
import com.freeletics.khonshu.navigation.deeplinks.handleDeepLink
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi

sealed interface MainState

data object Init : MainState

sealed interface MainAction

@Inject
@OptIn(ExperimentalCoroutinesApi::class)
class MainStateMachine(
    hostNavigator: HostNavigator,
    deepLinkHandlers: Set<DeepLinkHandler>,
    deepLinkPrefixes: Set<DeepLinkHandler.Prefix>,
    launchInfo: LaunchInfo,
) : FlowReduxStateMachineFactory<MainState, MainAction>() {
    init {
        initializeWith { Init }

        spec {}

        hostNavigator.handleDeepLink(
            launchInfo = launchInfo,
            deepLinkHandlers = deepLinkHandlers,
            deepLinkPrefixes = deepLinkPrefixes,
        )
    }
}
