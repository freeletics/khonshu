package com.freeletics.khonshu.navigation

/**
 * Represents the route to a destination. A screen route can start a back stack or be pushed onto one.
 *
 * The instance of this will be put into the navigation arguments as a [kotlinx.serialization.Serializable] and is then
 * available to the target screens.
 */
public interface NavRoute
