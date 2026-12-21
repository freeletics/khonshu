# Multiple back stacks

The library provides support for having multiple independent back stacks. This is most
commonly used in apps that use bottom navigation to separate the back stack of each tab. for example
going from tab 1 to tab 2 will save what was shown before and display the start screen of tab 2.
When selecting tab 1 again that previous state will be restored showing the screen the user
previously navigated to instead of showing the start destination of tab 1.

## Root destinations

Use a `NavRoute` for the first screen of each back stack, just like any other screen:

```kotlin
@Serializable
data object HomeTab : NavRoute

@Serializable
data class SearchTab(
    val initialQuery: String = "",
) : NavRoute

@Serializable
data object LibraryTab : NavRoute
```

Register each route with `ScreenDestination`. An overlay cannot start a back stack.
Only the first entry of a stack is its root.
Calling `navigateTo(HomeTab)` pushes a new entry even if `HomeTab` is already the root.

!!!note

    `NavRoot` and `BaseRoute` are deprecated type aliases of `NavRoute`. See the
    [migration guide](migration-nav-route.md) for how to replace them and what to check.

## Navigation

Starting a new back stack is then as simple as calling `HostNavigator.switchBackStack(LibraryTab)`.
This will save the state of the current back stack and remove it and then create a new one for
`LibraryTab`. If `LibraryTab` was shown before it will automatically show the existing back stack instead of
creating a new one. If the back stack was `LibraryTab` -> `Subscreen1` before, calling `switchBackStack(LibraryTab)`
will result in `Subscreen1` being shown.

To reset a back stack or open it at its root without any restoration of previous state there is `showRoot`. In
the example above calling `HostNavigator.showRoot(LibraryTab)` would result in the back stack of `LibraryTab` being
cleared, so that `LibraryTab` is shown instead of `Subscreen1`.

To return to the existing `LibraryTab` entry on the current stack without recreating it, use
`navigateBackTo<LibraryTab>()`. This stops at the most recent matching entry. Passing
`inclusive = true` throws if that entry is the root, since a back stack cannot be empty.

Note that the nav hosts start route/destination will always remain on the back stack. If `HomeTab` was used as
start route, then calling `switchBackStack(LibraryTab)` would always result in a back stack of `HomeTab` ->
`LibraryTab` and pressing the back button would show home again. Back would only exit the app from `HomeTab`.

The last back stack related navigation method is `replaceAllBackStacks(root: NavRoute)`. This will clear all back
stacks including the start back stack and then create a new one with `root`. This method should be used very rarely.
The primary use case is to change the start destination, for example when the user logs in or out.
