package com.freeletics.khonshu.navigation.deeplinks

import com.eygraber.uri.toKmpUri
import com.freeletics.khonshu.navigation.HostNavigator
import com.freeletics.khonshu.navigation.internal.MultiStack
import com.freeletics.khonshu.navigation.internal.MultiStackHostNavigator
import com.freeletics.khonshu.navigation.internal.StackEntry
import com.freeletics.khonshu.navigation.test.OtherRoot
import com.freeletics.khonshu.navigation.test.OtherRoute
import com.freeletics.khonshu.navigation.test.SimpleRoot
import com.freeletics.khonshu.navigation.test.SimpleRoute
import com.freeletics.khonshu.navigation.test.TestStackEntryFactory
import com.freeletics.khonshu.navigation.test.ThirdRoute
import com.freeletics.khonshu.navigation.test.visibleEntries
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

internal class HandleDeepLinkTest {
    private val factory = TestStackEntryFactory()
    private val removed get() = factory.closedEntries

    private fun underTest(): MultiStackHostNavigator {
        return MultiStackHostNavigator(MultiStack.createWith(SimpleRoot(1), factory::create))
    }

    private fun HostNavigator.testHandleDeepLink(link: DeepLink): Boolean {
        return handleDeepLink(
            launchInfo = LaunchInfo("https://example.com/test".toKmpUri()),
            deepLinkHandlers = setOf(
                object : DeepLinkHandler {
                    override val prefixes: Set<DeepLinkHandler.Prefix>
                        get() = setOf(DeepLinkHandler.Prefix("https://example.com"))
                    override val patterns: Set<DeepLinkHandler.Pattern>
                        get() = setOf(DeepLinkHandler.Pattern("test"))

                    override fun deepLink(
                        pathParameters: Map<String, String>,
                        queryParameters: Map<String, String>,
                    ): DeepLink {
                        return link
                    }
                },
            ),
            deepLinkPrefixes = setOf(),
        )
    }

    @Test
    fun `deep link with start root`() {
        val hostNavigator = underTest()
        val exception = assertThrows(IllegalArgumentException::class.java) {
            hostNavigator.testHandleDeepLink(DeepLink(root = SimpleRoot(3)))
        }

        assertThat(exception).hasMessageThat().isEqualTo(
            "SimpleRoot(number=3) is the start root" +
                " which is not allowed to be part of a deep link because it will always be on the" +
                " back stack",
        )
    }

    @Test
    fun `a route in the list is pushed even when it has the same type as the start root`() {
        val hostNavigator = underTest()
        hostNavigator.testHandleDeepLink(DeepLink(listOf(SimpleRoute(1), SimpleRoot(3))))

        assertThat(hostNavigator.snapshot.value.entries.map { it.route })
            .containsExactly(SimpleRoot(1), SimpleRoute(1), SimpleRoot(3))
            .inOrder()
    }

    @Test
    fun `deep links passed with a NavRoute`() {
        val hostNavigator = underTest()
        hostNavigator.testHandleDeepLink(DeepLink(listOf(SimpleRoute(2))))

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("102"), SimpleRoute(2)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("101"), SimpleRoot(1)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isFalse()
    }

    @Test
    fun `deep links passed with a NavRoute when not at root`() {
        val hostNavigator = underTest()
        hostNavigator.navigateTo(OtherRoute(3))
        hostNavigator.testHandleDeepLink(DeepLink(listOf(SimpleRoute(2))))

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("103"), SimpleRoute(2)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        // original entries removed
        assertThat(removed).containsExactly(StackEntry.Id("100"), StackEntry.Id("101"))

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("102"), SimpleRoot(1)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isFalse()
    }

    @Test
    fun `deep link with an explicit root creates a separate stack`() {
        val hostNavigator = underTest()
        hostNavigator.testHandleDeepLink(DeepLink(root = SimpleRoute(2)))

        assertThat(hostNavigator.snapshot.value.root.route).isEqualTo(SimpleRoute(2))
        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("102"), SimpleRoute(2)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("101"), SimpleRoot(1)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isFalse()
    }

    @Test
    fun `deep link with an explicit root when not at start root`() {
        val hostNavigator = underTest()
        hostNavigator.switchBackStack(OtherRoot(1))
        hostNavigator.testHandleDeepLink(DeepLink(root = OtherRoot(2)))

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("103"), OtherRoot(2)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        // original entries removed
        assertThat(removed).containsExactly(StackEntry.Id("100"), StackEntry.Id("101"))

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("102"), SimpleRoot(1)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isFalse()
    }

    @Test
    fun `deep link with an explicit root and a route`() {
        val hostNavigator = underTest()
        hostNavigator.testHandleDeepLink(DeepLink(root = OtherRoot(2), routes = listOf(SimpleRoute(3))))

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("103"), SimpleRoute(3)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("102"), OtherRoot(2)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()

        hostNavigator.navigateBack()

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("101"), SimpleRoot(1)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isFalse()
    }

    @Test
    fun `deep links passed with multiple NavRoutes`() {
        val hostNavigator = underTest()
        hostNavigator.testHandleDeepLink(DeepLink(listOf(SimpleRoute(2), SimpleRoute(3), OtherRoute(4), ThirdRoute(5))))

        assertThat(hostNavigator.snapshot.value.visibleEntries)
            .containsExactly(
                factory.create(StackEntry.Id("103"), SimpleRoute(3)),
                factory.create(StackEntry.Id("104"), OtherRoute(4)),
                factory.create(StackEntry.Id("105"), ThirdRoute(5)),
            )
            .inOrder()
        assertThat(hostNavigator.snapshot.value.canNavigateBack).isTrue()
    }
}
