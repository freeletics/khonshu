@file:OptIn(ExperimentalCompilerApi::class)

package com.freeletics.khonshu.codegen.codegen

import androidx.compose.compiler.plugins.kotlin.ComposePluginRegistrar
import com.freeletics.khonshu.codegen.KhonshuCompilation.Companion.kspCompilation
import com.freeletics.khonshu.codegen.KhonshuSymbolProcessor.KhonshuSymbolProcessorProvider
import com.google.common.truth.Truth.assertThat
import com.tschuchort.compiletesting.KotlinCompilation.ExitCode
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.junit.Test

/**
 * Covers apps that are in the middle of migrating from `NavRoot` and `BaseRoute` to `NavRoute`. This file can
 * be deleted together with the deprecated type aliases.
 */
internal class LegacyRouteAliasesCodegenTest {
    @Test
    fun `a NavRoot parent route generates the same destination code as a NavRoute parent route`() {
        val legacy = generate(destinationSource(parentRouteType = "NavRoot"))
        val current = generate(destinationSource(parentRouteType = "NavRoute"))

        assertThat(legacy).contains("ScreenDestination<TestRoute, ParentRoute>(KhonshuTestGraphProvider)")
        assertThat(legacy).isEqualTo(current)
    }

    @Test
    fun `a navHost parameter with NavRoot and BaseRoute generates the same code as with NavRoute`() {
        val legacy = generate(hostSource(callbackTypes = "NavRoot, BaseRoute"))
        val current = generate(hostSource(callbackTypes = "NavRoute, NavRoute"))

        assertThat(legacy).contains("createHostNavigator(startRoot, destinations, savedStateHandle)")
        assertThat(legacy).isEqualTo(current)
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
        @file:Suppress("DEPRECATION")

        package com.test

        import androidx.compose.runtime.Composable
        import com.freeletics.khonshu.codegen.NavDestination
        import com.freeletics.khonshu.navigation.$parentRouteType
        import com.test.destination.TestDestinationScope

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
        @file:Suppress("DEPRECATION")

        package com.test

        import androidx.activity.ComponentActivity
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.Modifier
        import com.freeletics.khonshu.codegen.NavHostActivity
        import com.freeletics.khonshu.navigation.BaseRoute
        import com.freeletics.khonshu.navigation.NavRoot
        import com.freeletics.khonshu.navigation.NavRoute
        import com.test.parent.TestParentScope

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
