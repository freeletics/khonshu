@file:Suppress("DEPRECATION")

package com.freeletics.khonshu.navigation.internal

import androidx.compose.runtime.saveable.SaverScope
import com.freeletics.khonshu.navigation.BaseRoute
import com.freeletics.khonshu.navigation.NavDestination
import com.freeletics.khonshu.navigation.NavRoot
import com.freeletics.khonshu.navigation.NavRoute
import com.freeletics.khonshu.navigation.Navigator
import com.freeletics.khonshu.navigation.Navigator.Companion.navigateBackTo
import com.freeletics.khonshu.navigation.ScreenDestination
import com.google.common.truth.Truth.assertThat
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable
import org.junit.Test

/**
 * Covers apps that are in the middle of migrating from `NavRoot` and `BaseRoute` to `NavRoute`. This file can
 * be deleted together with the deprecated type aliases.
 */
class LegacyRouteAliasesTest {
    private val destinations: Set<NavDestination<*>> = setOf(
        ScreenDestination<OldTab> {},
        ScreenDestination<NewTab> {},
        ScreenDestination<Detail> {},
    )
    private val factory = StackEntryFactory(destinations, StackEntryStoreHolder())

    private fun navigator(startRoot: NavRoot): MultiStackHostNavigator {
        return MultiStackHostNavigator(MultiStack.createWith(startRoot, factory::create))
    }

    private fun MultiStackHostNavigator.routes() = snapshot.value.entries.map { it.route }

    @Test
    fun `back stacks started by NavRoot and NavRoute routes are independent`() {
        val navigator = navigator(OldTab(1))

        navigator.push(Detail(1))
        navigator.openTab(NewTab(2))
        navigator.push(Detail(2))
        assertThat(navigator.routes()).containsExactly(NewTab(2), Detail(2)).inOrder()

        navigator.openTab(OldTab(1))
        assertThat(navigator.routes()).containsExactly(OldTab(1), Detail(1)).inOrder()
        assertThat(navigator.startRoot).isEqualTo(OldTab(1))
    }

    @Test
    fun `showRoot clears the back stack of a NavRoot and of a NavRoute`() {
        val navigator = navigator(OldTab(1))
        navigator.push(Detail(1))
        navigator.openTab(NewTab(2))
        navigator.push(Detail(2))

        navigator.showRoot(NewTab(2))
        assertThat(navigator.routes()).containsExactly(NewTab(2))

        navigator.showRoot(OldTab(1))
        assertThat(navigator.routes()).containsExactly(OldTab(1))
    }

    @Test
    fun `navigateBackTo accepts a BaseRoute class for either route style`() {
        val navigator = navigator(OldTab(1))
        navigator.openTab(NewTab(2))
        navigator.push(Detail(1))
        navigator.push(Detail(2))

        navigator.popTo(NewTab::class)
        assertThat(navigator.routes()).containsExactly(NewTab(2))

        navigator.push(Detail(3))
        navigator.navigateBackTo<NewTab>()
        assertThat(navigator.routes()).containsExactly(NewTab(2))
    }

    @Test
    fun `NavRoot and BaseRoute match every route`() {
        val routes = listOf<NavRoute>(OldTab(1), NewTab(2), Detail(3))

        assertThat(routes.filterIsInstance<NavRoot>()).containsExactlyElementsIn(routes)
        assertThat(routes.filterIsInstance<BaseRoute>()).containsExactlyElementsIn(routes)
    }

    @Test
    fun `back stacks started by NavRoot and NavRoute routes are restored from saved state`() {
        val saver = MultiStack.Saver(factory::create, factory::create, SavedStateConfiguration(destinations))
        val multiStack = MultiStack.createWith(OldTab(1), factory::create)
        val navigator = MultiStackHostNavigator(multiStack)
        navigator.push(Detail(1))
        navigator.openTab(NewTab(2))
        navigator.push(Detail(2))

        val saved = with(saver) { SaverScope { true }.save(multiStack) }
        val restored = MultiStackHostNavigator(saver.restore(saved))

        assertThat(restored.routes()).containsExactly(NewTab(2), Detail(2)).inOrder()
        restored.openTab(OldTab(1))
        assertThat(restored.routes()).containsExactly(OldTab(1), Detail(1)).inOrder()
        assertThat(restored.startRoot).isEqualTo(OldTab(1))
    }
}

// code like this was written against NavRoot and BaseRoute before they were merged into NavRoute
private fun Navigator.openTab(root: NavRoot) = switchBackStack(root)

private fun Navigator.push(route: BaseRoute) = navigateTo(route)

private fun Navigator.popTo(route: KClass<out BaseRoute>) = navigateBackTo(route)

@Serializable
private data class OldTab(val number: Int) : NavRoot

@Serializable
private data class NewTab(val number: Int) : NavRoute

@Serializable
private data class Detail(val number: Int) : NavRoute
