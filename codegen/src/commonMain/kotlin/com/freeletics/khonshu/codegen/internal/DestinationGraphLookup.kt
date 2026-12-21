package com.freeletics.khonshu.codegen.internal

import com.freeletics.khonshu.navigation.BaseRoute
import com.freeletics.khonshu.navigation.internal.DestinationId
import com.freeletics.khonshu.navigation.internal.StackEntry
import com.freeletics.khonshu.navigation.internal.StackSnapshot
import kotlin.reflect.KClass

@InternalCodegenApi
public interface DestinationGraphProvider<R : BaseRoute, T> {
    public fun provide(entry: StackEntry<R>, snapshot: StackSnapshot, provider: HostGraphProvider): T
}

/**
 * Returns the graph stored for [entry], or creates it by passing the host graph for [parentScope]
 * to [factory].
 *
 * To be used in generated code.
 */
@InternalCodegenApi
public inline fun <reified C : Any, PC : Any, R : BaseRoute> getGraph(
    entry: StackEntry<R>,
    hostGraphProvider: HostGraphProvider,
    parentScope: KClass<*>,
    crossinline factory: (PC) -> C,
): C {
    return entry.store.getOrCreate(C::class) {
        val parentGraph = hostGraphProvider.provide<PC>(parentScope)
        factory(parentGraph)
    }
}

/**
 * Returns the graph stored for [entry], or creates it by passing the destination graph for the
 * parent route [parentScope] to [factory].
 *
 * To be used in generated code.
 */
@InternalCodegenApi
public inline fun <reified C : Any, PC : Any, R : BaseRoute, PR : BaseRoute> getGraphFromParentRoute(
    entry: StackEntry<R>,
    snapshot: StackSnapshot,
    hostGraphProvider: HostGraphProvider,
    parentScope: KClass<PR>,
    crossinline factory: (PC) -> C,
): C {
    return entry.store.getOrCreate(C::class) {
        val parentEntry = snapshot.entryFor(DestinationId(parentScope))

        @Suppress("UNCHECKED_CAST")
        val parentDestinationGraphProvider = parentEntry.extra as DestinationGraphProvider<PR, PC>
        val parentGraph = parentDestinationGraphProvider.provide(parentEntry, snapshot, hostGraphProvider)
        factory(parentGraph)
    }
}
