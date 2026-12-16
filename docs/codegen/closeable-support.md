# Support for Closeables

Khonshu's codegen graphs implement Metro's `CloseableGraph`. Use `@OnGraphClose` lifecycle callbacks to release resources
when a destination is cleared from the back stack.

Examples:

=== "Kotlin CoroutineScope"

    ```kotlin
    sealed interface ExampleScope

    @OptIn(ExperimentalMetroApi::class)
    @ContributesTo(ExampleScope::class)
    interface ExampleLifecycle {
        @OnGraphClose
        fun close(scope: CoroutineScope) {
            scope.cancel()
        }
    }
    ```

=== "RxJava CompositeDisposable"

    ```kotlin
    sealed interface ExampleScope

    @OptIn(ExperimentalMetroApi::class)
    @ContributesTo(ExampleScope::class)
    interface ExampleLifecycle {
        @OnGraphClose
        fun close(disposable: CompositeDisposable) {
            disposable.clear()
        }
    }
    ```
