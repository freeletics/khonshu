package com.freeletics.khonshu.navigation.internal

import com.freeletics.khonshu.navigation.NavRoute
import kotlin.jvm.JvmInline
import kotlin.reflect.KClass

@InternalNavigationCodegenApi
@JvmInline
public value class DestinationId<T : NavRoute>(public val route: KClass<T>)

@InternalNavigationCodegenApi
public val <T : NavRoute> T.destinationId: DestinationId<out T>
    get() = DestinationId(this::class)
