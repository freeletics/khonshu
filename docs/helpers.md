# Helpers

Small libraries that provide utility functionality or a base for other libraries to build upon.

## TextResource

`TextResource` is a domain specific model to represent text. It abstracts text
whether it is a localized `String` sent by the backend, a simple Android `string`
resource (with or without formatting args) or an Android `plurals` resource.
This way business logic with text can be easily tested without requiring
`Context` and running on a device.

For more information about the motivation for this abstraction check out this
[blog post][1].

```groovy
implementation("com.freeletics.khonshu:text-resource:<latest-version>")
```
