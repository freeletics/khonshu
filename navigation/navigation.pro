# don't obfuscate route classes because the destination id is derived from its name, the short
# obfuscated names lead to collisions
-keepnames class * extends com.freeletics.khonshu.navigation.NavRoute
-keepnames class * extends com.freeletics.khonshu.navigation.activity.ActivityRoute
