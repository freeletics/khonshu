package com.freeletics.khonshu.navigation

/**
 * `NavRoot` has been merged into [NavRoute] and is only kept as a source compatibility bridge that will be
 * removed in a future release.
 *
 * Any [NavRoute] can now be the root of a back stack. This means that `is NavRoot` is the same as
 * `is NavRoute` and no longer distinguishes the root of a back stack from other routes. What protects an
 * entry from being popped is its position as the first entry of a back stack.
 *
 * A type alias doesn't exist in compiled code, so everything that was compiled against `NavRoot` has to be
 * recompiled against this version.
 */
@Deprecated(
    message = "NavRoot has been merged into NavRoute, use NavRoute instead.",
    replaceWith = ReplaceWith("NavRoute", "com.freeletics.khonshu.navigation.NavRoute"),
)
public typealias NavRoot = NavRoute

/**
 * `BaseRoute` has been merged into [NavRoute] and is only kept as a source compatibility bridge that will be
 * removed in a future release.
 *
 * `BaseRoute` was a `sealed` parent of `NavRoute` and `NavRoot`. It is now the same type as [NavRoute], so a
 * `when` over a `BaseRoute` with branches for both `is NavRoot` and `is NavRoute` always takes the first one.
 *
 * A type alias doesn't exist in compiled code, so everything that was compiled against `BaseRoute` has to be
 * recompiled against this version.
 */
@Deprecated(
    message = "BaseRoute has been merged into NavRoute, use NavRoute instead.",
    replaceWith = ReplaceWith("NavRoute", "com.freeletics.khonshu.navigation.NavRoute"),
)
public typealias BaseRoute = NavRoute
