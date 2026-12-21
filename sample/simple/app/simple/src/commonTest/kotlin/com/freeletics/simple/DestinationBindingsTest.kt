package com.freeletics.simple

import com.freeletics.khonshu.navigation.NavDestination
import com.freeletics.sample.screen.KhonshuScreenScreenNavDestinationGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals

@DependencyGraph(scope = AppScope::class)
public interface AllDestinationsGraph {
    public val destinations: Set<NavDestination<*>>

    @DependencyGraph.Factory
    public interface Factory {
        public fun create(): AllDestinationsGraph
    }
}

@DependencyGraph(
    scope = AppScope::class,
    excludes = [KhonshuScreenScreenNavDestinationGraph::class],
)
public interface DestinationsWithoutScreenGraph {
    public val destinations: Set<NavDestination<*>>

    @DependencyGraph.Factory
    public interface Factory {
        public fun create(): DestinationsWithoutScreenGraph
    }
}

internal class DestinationBindingsTest {
    @Test
    fun `excluding a destination container removes only its destination`() {
        val allDestinations = createGraphFactory<AllDestinationsGraph.Factory>()
            .create()
            .destinations
        val destinationsWithoutScreen = createGraphFactory<DestinationsWithoutScreenGraph.Factory>()
            .create()
            .destinations

        assertEquals(6, allDestinations.size)
        assertEquals(5, destinationsWithoutScreen.size)
    }
}
