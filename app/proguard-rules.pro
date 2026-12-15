# Proguard rules for AKROO PLAY 2.0

# AndroidX Media3 ExoPlayer preservation for reflection & native codec bindings
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Hardware audio effects and media decoders
-keep class android.media.audiofx.** { *; }
-keep class android.media.MediaCodec** { *; }

# Kotlin Coroutines internal factories
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Preserve data models for JSON parsing
-keepclassmembers class com.akroo.play.data.model.** { *; }
-keep class com.akroo.play.data.model.** { *; }
