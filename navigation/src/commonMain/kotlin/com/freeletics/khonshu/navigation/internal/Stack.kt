package com.freeletics.khonshu.navigation.internal

import androidx.compose.runtime.saveable.Saver as ComposeSaver
import androidx.compose.runtime.saveable.SaverScope
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.savedState
import androidx.savedstate.serialization.SavedStateConfiguration
import com.freeletics.khonshu.navigation.NavRoute
import com.freeletics.khonshu.navigation.StackEntryState

internal class Stack private constructor(
    initialStack: List<StackEntry<*>>,
    private val createEntry: (NavRoute) -> StackEntry<*>,
) {
    private val stack = ArrayDeque<StackEntry<*>>(20).also {
        it.addAll(initialStack)
    }

    val id: DestinationId<*> get() = rootEntry.destinationId

    val rootEntry: StackEntry<*> get() = stack.first()

    val isAtRoot: Boolean get() = stack.size == 1

    val currentEntry: StackEntry<*> get() = stack.last()

    fun snapshot(startStackRootEntry: StackEntry<*>): StackSnapshot {
        return StackSnapshot(stack.toList(), startStackRootEntry)
    }

    fun push(route: NavRoute) {
        val entry = createEntry(route)
        stack.add(entry)
        if (entry.parentDesintationId != null) {
            check(stack.any { it.destinationId == entry.parentDesintationId }) {
                "Navigated to $route with parent ${entry.parentDesintationId} but did not find the parent on " +
                    "the current stack: ${stack.joinToString(separator = ", ") { it.route.toString() }}"
            }
        }
    }

    fun pop() {
        check(!isAtRoot) { "Can't pop the root of the back stack" }
        val entry = stack.removeLast()
        entry.close()
    }

    fun popUpTo(destinationId: DestinationId<*>, isInclusive: Boolean) {
        while (stack.last().destinationId != destinationId) {
            check(!isAtRoot) { "Route ${destinationId.route} not found on back stack" }
            pop()
        }

        if (isInclusive) {
            pop()
        }
    }

    fun clear() {
        while (!isAtRoot) {
            pop()
        }
    }

    companion object {
        fun createWith(
            root: NavRoute,
            createEntry: (NavRoute) -> StackEntry<*>,
        ): Stack {
            val rootEntry = createEntry(root)
            if (rootEntry.isOverlay) {
                rootEntry.close()
                throw IllegalArgumentException("An overlay cannot be the root of a back stack: $root")
            }
            return Stack(listOf(rootEntry), createEntry)
        }

        private const val KEY_ENTRIES = "entries"
    }

    class Saver(
        private val createEntry: (NavRoute) -> StackEntry<*>,
        createRestoredEntry: (NavRoute, StackEntry.Id, StackEntryState) -> StackEntry<*>,
        savedStateConfiguration: SavedStateConfiguration,
    ) : ComposeSaver<Stack, SavedState> {
        private val entrySaver = StackEntry.Saver(createRestoredEntry, savedStateConfiguration)

        override fun restore(value: SavedState): Stack {
            return value.read {
                val entries = getSavedStateList(KEY_ENTRIES).map { state -> entrySaver.restore(state) }
                Stack(
                    entries,
                    createEntry,
                )
            }
        }

        override fun SaverScope.save(value: Stack): SavedState {
            return savedState {
                with(entrySaver) {
                    putSavedStateList(KEY_ENTRIES, value.stack.map { entry -> save(entry) })
                }
            }
        }
    }
}
