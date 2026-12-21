@file:Suppress("DEPRECATION")

package com.freeletics.khonshu.navigation

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import org.junit.Test

/**
 * Covers apps that are in the middle of migrating from `NavRoot` to `NavRoute`. This file can be deleted
 * together with the deprecated type aliases.
 */
internal class LegacyRouteAliasesTest {
    @Test
    fun `root navigation with NavRoot and NavRoute routes is recorded`() = runTest {
        val hostNavigator = TestHostNavigator(startRoot = OldTab)
        val startRoot: NavRoot = hostNavigator.startRoot
        assertThat(startRoot).isEqualTo(OldTab)

        hostNavigator.test {
            hostNavigator.switchBackStack(NewTab)
            hostNavigator.showRoot(OldTab)
            hostNavigator.replaceAllBackStacks(NewTab)

            awaitSwitchBackStack(NewTab)
            awaitShowRoot(OldTab)
            awaitReplaceAllBackStacks(NewTab)
        }
        assertThat(hostNavigator.startRoot).isEqualTo(NewTab)
    }

    @Serializable
    private data object OldTab : NavRoot

    @Serializable
    private data object NewTab : NavRoute
}
