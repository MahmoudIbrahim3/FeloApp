# Feelo R8 rules (compliance F1). AndroidX/Room, Compose and Compose resources, Coil 3, Ktor,
# kotlinx.serialization and RevenueCat ship their own consumer rules; these are only what we add.
# If a release build reports missing classes, add the lines from
# androidApp/build/outputs/mapping/release/missing_rules.txt here.

# Player bridge: page → app messages. The class is private, so keep the annotated methods.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# kotlinx.serialization: navigation routes, Supabase rows and the player bridge are @Serializable.
# The library's embedded rules cover @Serializable classes; this keeps their companions when they
# are only reached through generic code (Navigation's typed routes).
-keepclassmembers @kotlinx.serialization.Serializable class com.mahmoud.feelo.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# Ktor / supabase-kt: optional JVM-only classes that are never present on Android.
-dontwarn org.slf4j.impl.StaticLoggerBinder
-dontwarn java.lang.management.**

# Keep line numbers for Play Console crash reports (no third-party crash SDK), hide source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
