# Migrating from NavRoot and BaseRoute to NavRoute

`NavRoot` and `BaseRoute` have been removed. `NavRoute` replaces both of them:

- Any `NavRoute` can be the first screen of a back stack or be pushed onto one.
  There is no separate interface for the start of a back stack anymore.
- Everything that took a `NavRoot` or `BaseRoute` takes a `NavRoute` now. This
  includes `showRoot`, `switchBackStack`, `replaceAllBackStacks`,
  `navigateBackTo`, `rememberHostNavigator`, `NavHost`, `DeepLink(root = ...)`,
  `@NavDestination(route = ...)` and the destination changed callback of
  `NavHost` and `SimpleNavHost`, which is now `(NavRoute, NavRoute) -> Unit`.
- The start destination that a generated host reads from the dependency graph
  is a `NavRoute`.

For a while `NavRoot` and `BaseRoute` were kept as deprecated Kotlin type aliases
of `NavRoute` to allow migrating step by step. Those aliases are gone now, so
code that still uses `NavRoot` or `BaseRoute` doesn't compile anymore.

Follow the migration steps as indicated below:

- [Recompile everything](#recompile-everything)
- [Replace the removed types](#replace-the-removed-types)
- [Check type checks and when expressions](#check-type-checks-and-when-expressions)
- [Check the behavior changes](#behavior-changes)

## Recompile everything

The `NavRoot` and `BaseRoute` classes are not part of the compiled artifacts
anymore and the signatures that used them changed. This makes Khonshu **binary
incompatible** with code that was compiled against a version that still had them
as classes:

- The app and all of its modules have to be recompiled.
- Libraries that use Khonshu navigation and were compiled against such a
  version don't work with this one, they fail at runtime, for example with a
  `NoClassDefFoundError` for `NavRoot` or a `NoSuchMethodError`. They need to be
  built again with this version.
- ProGuard and R8 rules in your project that reference `NavRoot` or
  `BaseRoute` don't match anything anymore. Use `NavRoute` instead. The rules
  that are shipped with Khonshu already do.

Code that was compiled while `NavRoot` and `BaseRoute` were deprecated type
aliases is not affected by this, since type aliases don't exist in compiled
code. Its source still has to be changed as described below.

## Replace the removed types

1. Replace each `NavRoot` and `BaseRoute` with `NavRoute`, including the
   imports. A search and replace works. In a version that still has the
   deprecated type aliases the quick fix of the deprecation warning does this as
   well.
2. Fix the compile errors that this can cause because both names become the
   same type:
    - A type that has both as supertypes, like `HomeTab : NavRoot, NavRoute`,
      fails with `A supertype appears twice.` Remove one of them.
    - Functions that are overloaded on `NavRoot`, `NavRoute` or `BaseRoute` fail
      with `Conflicting overloads`. Merge them.
3. Check the dependency injection setup. The start destination that a generated
   host reads from the graph is a `NavRoute`, so a binding like
   `@Provides fun provideRoot(): NavRoot = HomeTab` has to provide a `NavRoute`.
   Don't bind both a `NavRoot` and a `NavRoute` in the same graph, after the
   replacement that would be a duplicate binding.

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

The code generation needs the same replacements. Route classes that are used as
`parentScope` have to extend `NavRoute` and a `navHost` parameter whose lambda
is spelled out as
`@Composable (Modifier, ((NavRoot, BaseRoute) -> Unit)?) -> Unit` has to use
`@Composable (Modifier, ((NavRoute, NavRoute) -> Unit)?) -> Unit`.

## Check type checks and when expressions

`NavRoot` used to be a separate type, so `is NavRoot` could be used to find the
root of a back stack. Every route is a `NavRoute` now, which means that
`is NavRoute` is true for every route. **Code that uses `NavRoot` to find the
root of a back stack still compiles after replacing it with `NavRoute`, but it
stops working.** For example, this code was written for `NavRoot`:

```kotlin
val showBottomBar = route is NavRoot

val title = when (route) {
    is NavRoot -> "Root"
    is NavRoute -> "Detail"
}
```

With `NavRoot` replaced by `NavRoute` the compiler only reports the warnings
`Check for instance is always 'true'` and
`Duplicate branch condition in 'when'`. `showBottomBar` is always `true` and
`title` is always `"Root"`.

Look for these usages before replacing the types and don't ignore these warnings
afterwards:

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
