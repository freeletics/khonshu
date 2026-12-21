package com.freeletics.khonshu.navigation.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.saveable.Saver as ComposeSaver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.SavedStateHandle
import androidx.savedstate.SavedState
import androidx.savedstate.getKotlinSerializable
import androidx.savedstate.putKotlinSerializable
import androidx.savedstate.read
import androidx.savedstate.savedState
import androidx.savedstate.serialization.SavedStateConfiguration
import com.freeletics.khonshu.navigation.NavDestination
import com.freeletics.khonshu.navigation.NavRoute
import com.freeletics.khonshu.navigation.OverlayDestination
import com.freeletics.khonshu.navigation.ScreenDestination
import com.freeletics.khonshu.navigation.StackEntryState
import dev.drewhamilton.poko.Poko
import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

@Poko
@Immutable
@InternalNavigationCodegenApi
public class StackEntry<T : NavRoute> internal constructor(
    internal val id: Id,
    public val route: T,
    private val destination: NavDestination<T>,
    public val state: StackEntryState,
    public val store: StackEntryStore,
) {
    internal val destinationId
        get() = route.destinationId

    internal val isOverlay
        get() = destination is OverlayDestination<*>

    internal val parentDesintationId: DestinationId<*>?
        get() = destination.parent

    // for now to be compatible with codegen and not expose StackEntryState publicly yet
    @InternalNavigationCodegenApi
    public val savedStateHandle: SavedStateHandle
        get() = state.savedStateHandle()

    @InternalNavigationCodegenApi
    public val extra: Any?
        get() = destination.extra

    internal fun content(snapshot: StackSnapshot): @Composable (Modifier) -> Unit = movableContentOf<Modifier> {
        Box(modifier = it) {
            destination.content(snapshot, this@StackEntry)
        }
    }

    internal fun close() {
        store.close()
    }

    @JvmInline
    @Serializable
    @InternalNavigationTestingApi
    public value class Id(internal val value: String)

    @InternalNavigationTestingApi
    public companion object {
        @InternalNavigationTestingApi
        public fun create(id: Id, route: NavRoute): StackEntry<NavRoute> {
            return StackEntry(
                id = id,
                route = route,
                destination = ScreenDestination<NavRoute> {},
                state = StackEntryState(),
                store = StackEntryStore {},
            )
        }

        private const val KEY_ID = "id"
        private const val KEY_ROUTE = "route"
        private const val KEY_STATE = "state"
    }

    internal class Saver(
        private val createRestoredEntry: (NavRoute, Id, StackEntryState) -> StackEntry<*>,
        private val savedStateConfiguration: SavedStateConfiguration,
    ) : ComposeSaver<StackEntry<*>, SavedState> {
        override fun restore(value: SavedState): StackEntry<*> = value.read {
            createRestoredEntry(
                getKotlinSerializable<NavRoute>(KEY_ROUTE, savedStateConfiguration),
                Id(getString(KEY_ID)),
                StackEntryState(getSavedState(KEY_STATE)),
            )
        }

        override fun SaverScope.save(value: StackEntry<*>): SavedState = savedState {
            putString(KEY_ID, value.id.value)
            putKotlinSerializable(KEY_ROUTE, value.route, savedStateConfiguration)
            putSavedState(KEY_STATE, value.state.saveState())
        }
    }
}
