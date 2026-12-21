package com.freeletics.sample.main

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.freeletics.khonshu.codegen.ActivityScope
import com.freeletics.khonshu.codegen.NavHostActivity
import com.freeletics.khonshu.codegen.SimpleNavHost
import com.freeletics.khonshu.navigation.NavRoute
import com.freeletics.sample.root.nav.RootRoute
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

sealed class MainScreen

@NavHostActivity(
    scope = MainScreen::class,
    stateMachine = MainStateMachine::class,
    activityBaseClass = ComponentActivity::class,
)
@Composable
internal fun MainScreen(
    navHost: SimpleNavHost,
) {
    navHost(Modifier.fillMaxSize()) { _, _ -> }
}

@ContributesTo(ActivityScope::class)
@BindingContainer
object MainModule {
    @Provides
    fun provideRoot(): NavRoute = RootRoute
}
