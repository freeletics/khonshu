# Migrating from NavRoot and BaseRoute to NavRoute

`NavRoot` and `BaseRoute` are deprecated and will be removed in a future
release. `NavRoute` replaces both of them:

- Any `NavRoute` can be the first screen of a back stack or be pushed onto one.
  There is no separate interface for the start of a back stack anymore.
- Everything that took a `NavRoot` or `BaseRoute` takes a `NavRoute` now. This
  includes `showRoot`, `switchBackStack`, `replaceAllBackStacks`,
  `navigateBackTo`, `rememberHostNavigator`, `NavHost`, `DeepLink(root = ...)`,
  `@NavDestination(route = ...)` and the destination changed callback of
  `NavHost` and `SimpleNavHost`, which is now `(NavRoute, NavRoute) -> Unit`.
- The start destination that a generated host reads from the dependency graph
  is a `NavRoute`.

To allow migrating step by step, `NavRoot` and `BaseRoute` still exist as
deprecated Kotlin type aliases of `NavRoute`. Existing source code keeps
compiling and every use shows a deprecation warning with a quick fix. Old and
new code can be mixed, for example a `NavRoot` and a `NavRoute` can both start a
back stack and both can be passed to the same navigator.

Follow the migration steps as indicated below:

- [Recompile everything](#recompile-everything)
- [Replace the deprecated types](#replace-the-deprecated-types)
- [Check type checks and when expressions](#check-type-checks-and-when-expressions)
- [Check the behavior changes](#behavior-changes)

## Recompile everything

The aliases only exist in Kotlin source code. The `NavRoot` and `BaseRoute`
classes are not part of the compiled artifacts anymore and the signatures that
used them changed. This makes the release **binary incompatible** with code that
was compiled against an older version:

- The app and all of its modules have to be recompiled.
- Libraries that use Khonshu navigation and were compiled against an older
  version don't work with this one, they fail at runtime, for example with a
  `NoClassDefFoundError` for `NavRoot` or a `NoSuchMethodError`. They need to be
  built again with this version.
- ProGuard and R8 rules in your project that reference `NavRoot` or
  `BaseRoute` don't match anything anymore. Use `NavRoute` instead. The rules
  that are shipped with Khonshu already do.

## Replace the deprecated types

1. Replace each `NavRoot` and `BaseRoute` with `NavRoute`, including the
   imports. The quick fix of the deprecation warning does this, a search and
   replace works as well.
2. Fix the compile errors that this can cause because both names are now the
   same type:
    - A type that has both as supertypes, like `HomeTab : NavRoot, NavRoute`,
      fails with `A supertype appears twice.` Remove one of them.
    - Functions that are overloaded on `NavRoot`, `NavRoute` or `BaseRoute` fail
      with `Conflicting overloads`. Merge them.
3. Check the dependency injection setup. `NavRoot` and `NavRoute` are the same
   type for dependency injection, so an existing binding for the start
   destination, like `@Provides fun provideRoot(): NavRoot = HomeTab`, keeps
   working. Don't bind both of them in the same graph, that would be a
   duplicate binding.

Before:

```kotlin
@Serializable
data object HomeTab : NavRoot

@Serializable
data class SearchTab(
    val initialQuery: String = "",
) : NavRoot

@Serializable
data class DetailRoute(val id: Long) : NavRoute

@ContributesTo(ActivityScope::class)
@BindingContainer
object MainModule {
    @Provides
    fun provideRoot(): NavRoot = HomeTab
}
```

After:

```kotlin
@Serializable
data object HomeTab : NavRoute

@Serializable
data class SearchTab(
    val initialQuery: String = "",
) : NavRoute

@Serializable
data class DetailRoute(val id: Long) : NavRoute

@ContributesTo(ActivityScope::class)
@BindingContainer
object MainModule {
    @Provides
    fun provideRoot(): NavRoute = HomeTab
}
```

Code generation keeps recognizing the deprecated types until they are removed.
This includes route classes that extend `NavRoot` when they are used as
`parentScope` and `navHost` parameters whose lambda is spelled out as
`@Composable (Modifier, ((NavRoot, BaseRoute) -> Unit)?) -> Unit`.

## Check type checks and when expressions

Because `NavRoot` is the same type as `NavRoute` now, `is NavRoot` is true for
every route. **Code that uses it to find the root of a back stack still
compiles, but it stops working.** For example:

```kotlin
val showBottomBar = route is NavRoot

val title = when (route) {
    is NavRoot -> "Root"
    is NavRoute -> "Detail"
}
```

The compiler only reports the warnings `Check for instance is always 'true'`
and `Duplicate branch condition in 'when'`. In the example `showBottomBar` is
always `true` and `title` is always `"Root"`. `BaseRoute` was `sealed` and is
not anymore, but a `when` with the branches above is still exhaustive.

Look for these usages and don't ignore these warnings:

- `is NavRoot`, `!is NavRoot` and `as? NavRoot`
- `filterIsInstance<NavRoot>()`, `NavRoot::class.isInstance(...)` and similar
  reflection based checks
- `when` expressions that use `NavRoot` and `NavRoute` or `BaseRoute` branches

The first parameter of the destination changed callback is the route that
started the current back stack and the second parameter is the visible route.
Use them to find out whether a root is visible:

```kotlin
navHost(Modifier) { root, route ->
    showBottomBar = route == root
}
```

This compares the routes with `==`, so a route that is equal to the root and
was pushed on top of it is handled like the root. Everywhere else compare with
the routes that are used to start back stacks, for example
`route is HomeTab || route is SearchTab`.

## Behavior changes

- What protects an entry from being popped now depends on its position instead
  of its type. The first entry of a back stack can't be removed, no matter which
  route it has, and no other entry is protected. `navigateBackTo` with
  `inclusive = true` throws an `IllegalStateException` if it would remove that
  first entry.
  Previously the protected entries were the ones with a `NavRoot` route, which
  could only be the first entry.
- A route that starts a back stack can also be pushed onto one.
  `navigateTo(HomeTab)` adds a new entry that can be popped, even when
  `HomeTab` is the root of the current or another back stack. `showRoot` and
  `switchBackStack` still find an existing back stack by the class of the root
  route.
- A route that is shown as an overlay can't start a back stack.
  `showRoot`, `switchBackStack`, `replaceAllBackStacks`, the start destination
  and the `root` of a `DeepLink` throw an `IllegalArgumentException` for it.
- `DeepLink(root = ..., routes = ...)` takes a `NavRoute` as `root`. It is
  shown with `showRoot` and the `routes` are pushed on top of it, which is
  unchanged. A `root` that is the start destination of the app is still not
  allowed, this is now checked before any navigation happens. Entries in
  `routes` are always pushed, even if their route also starts a back stack.
- In `navigation-testing`, `TestHostNavigator` and the `awaitSwitchBackStack`,
  `awaitShowRoot` and `awaitReplaceAllBackStacks` events of its test turbine
  use `NavRoute` instead of `NavRoot`.
