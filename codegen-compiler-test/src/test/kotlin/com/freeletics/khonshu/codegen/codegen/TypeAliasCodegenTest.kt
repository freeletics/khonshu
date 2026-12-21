@file:OptIn(ExperimentalCompilerApi::class)

package com.freeletics.khonshu.codegen.codegen

import androidx.compose.compiler.plugins.kotlin.ComposePluginRegistrar
import com.freeletics.khonshu.codegen.KhonshuCompilation.Companion.kspCompilation
import com.freeletics.khonshu.codegen.KhonshuSymbolProcessor.KhonshuSymbolProcessorProvider
import com.google.common.truth.Truth.assertThat
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.junit.Test

internal class TypeAliasCodegenTest {
    @Test
    fun `a parent route that uses a type alias of NavRoute generates the same destination code`() {
        val withAlias = generate(destinationSource(parentRouteType = "ParentAlias"))
        val withoutAlias = generate(destinationSource(parentRouteType = "NavRoute"))

        assertThat(withAlias).contains("ScreenDestination<TestRoute, ParentRoute>(KhonshuTestGraphProvider)")
        assertThat(withAlias).isEqualTo(withoutAlias)
    }

    @Test
    fun `a navHost parameter with type aliases of NavRoute generates the same code`() {
        val withAliases = generate(hostSource(callbackTypes = "StartAlias, VisibleAlias"))
        val withoutAliases = generate(hostSource(callbackTypes = "NavRoute, NavRoute"))

        assertThat(withAliases).contains("createHostNavigator(startRoot, destinations, savedStateHandle)")
        assertThat(withAliases).isEqualTo(withoutAliases)
    }

    private fun generate(source: String): String {
        var generated = ""
        kspCompilation(
            source = source,
            fileName = FILE_NAME,
            compilerPlugins = listOf(ComposePluginRegistrar()),
            symbolProcessors = listOf(KhonshuSymbolProcessorProvider()),
        ).compile {
            assertThat(it.exitCode).isEqualTo(ExitCode.OK)
            generated = generatedFileFor(FILE_NAME)
        }
        return generated
    }

    private fun destinationSource(parentRouteType: String) =
        """
        package com.test

        import androidx.compose.runtime.Composable
        import com.freeletics.khonshu.codegen.NavDestination
        import com.freeletics.khonshu.navigation.NavRoute
        import com.test.destination.TestDestinationScope

        typealias ParentAlias = NavRoute

        class ParentRoute : $parentRouteType

        @NavDestination(
          route = TestRoute::class,
          parentScope = ParentRoute::class,
          stateMachine = TestStateMachine::class,
          destinationScope = TestDestinationScope::class,
        )
        @Composable
        @Suppress("unused_parameter")
        public fun Test(
          state: TestState,
          sendAction: (TestAction) -> Unit
        ) {}
        """.trimIndent()

    private fun hostSource(callbackTypes: String) =
        """
        package com.test

        import androidx.activity.ComponentActivity
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import com.freeletics.khonshu.codegen.NavHostActivity
        import com.freeletics.khonshu.navigation.NavRoute
        import com.test.parent.TestParentScope

        typealias StartAlias = NavRoute
        typealias VisibleAlias = NavRoute

        @NavHostActivity(
          scope = TestScreen::class,
          parentScope = TestParentScope::class,
          stateMachine = TestStateMachine::class,
          activityBaseClass = ComponentActivity::class,
        )
        @Composable
        @Suppress("unused_parameter")
        public fun Test(
          state: TestState,
          sendAction: (TestAction) -> Unit,
          navHost: @Composable (Modifier, (($callbackTypes) -> Unit)?) -> Unit,
        ) {
            navHost(Modifier)  { _, _ -> }
        }
        """.trimIndent()

    private companion object {
        const val FILE_NAME = "com/test/Test.kt"
    }
}
