package com.freeletics.khonshu.navigation.deeplinks

import com.freeletics.khonshu.navigation.HostNavigator
import com.freeletics.khonshu.navigation.internal.destinationId

/**
 * If the given [launchInfo] can be handled using [deepLinkHandlers] and [deepLinkPrefixes]
 * then the navigator will clear the current back stack and navigate to the required
 * destinations.
 *
 * Returns `true` if the `launchInfo` contained a deeplink that was handled.
 */
public fun HostNavigator.handleDeepLink(
    launchInfo: LaunchInfo,
    deepLinkHandlers: Set<DeepLinkHandler>,
    deepLinkPrefixes: Set<DeepLinkHandler.Prefix>,
): Boolean {
    if (launchInfo.uri != null) {
        val deepLink = deepLinkHandlers.createDeepLinkIfMatching(launchInfo.uri, deepLinkPrefixes)
        if (deepLink != null) {
            return handleDeepLink(deepLink)
        }
    }

    return false
}

private fun HostNavigator.handleDeepLink(deepLink: DeepLink): Boolean {
    val root = startRoot
    val linkRoot = deepLink.root
    require(linkRoot?.destinationId != root.destinationId) {
        "$linkRoot is the start root which is not allowed to be part of a deep link because it will always be " +
            "on the back stack"
    }
    navigate {
        showRoot(root)
        if (linkRoot != null) {
            showRoot(linkRoot)
        }
        deepLink.routes.forEach { navigateTo(it) }
    }

    return true
}
