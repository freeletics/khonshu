package com.freeletics.khonshu.navigation.internal

import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.Immutable
import com.freeletics.khonshu.navigation.NavRoute
import dev.drewhamilton.poko.Poko

@Poko
@Immutable
@InternalNavigationCodegenApi
public class StackSnapshot internal constructor(
    @get:VisibleForTesting
    internal val entries: List<StackEntry<*>>,
    internal val startRoot: StackEntry<*>,
) {
    private var firstVisibleIndex: Int = -1

    internal val root: StackEntry<*>
        get() = entries.first()

    internal val current: StackEntry<*>
        get() = entries.last()

    internal val size: Int
        get() = if (root.id != startRoot.id) {
            entries.size + 1
        } else {
            entries.size
        }

    internal val previous: StackEntry<*>?
        get() = entries.getOrNull(entries.lastIndex - 1)
            ?: startRoot.takeIf { current.id != it.id }

    internal val canNavigateBack
        get() = size > 1

    internal inline fun forEachVisibleDestination(block: (StackEntry<*>) -> Unit) {
        if (firstVisibleIndex < 0) {
            computeFirstVisibleDestination()
        }

        for (i in firstVisibleIndex..<entries.size) {
            block(entries[i])
        }
    }

    private fun computeFirstVisibleDestination() {
        firstVisibleIndex = entries.indexOfLast {
            !it.isOverlay
        }
    }

    @Suppress("UNCHECKED_CAST")
    @InternalNavigationCodegenApi
    public fun <T : NavRoute> entryFor(destinationId: DestinationId<T>): StackEntry<T> {
        return entries.lastOrNull { it.destinationId == destinationId } as StackEntry<T>?
            ?: startRoot.takeIf { it.destinationId == destinationId } as StackEntry<T>?
            ?: throw IllegalStateException("Route $destinationId not found on back stack")
    }

    internal fun entryFor(id: StackEntry.Id): StackEntry<*> {
        return entries.lastOrNull { it.id == id }
            ?: startRoot.takeIf { it.id == id }
            ?: throw IllegalStateException("Entry $id not found on back stack")
    }
}
