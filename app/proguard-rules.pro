# Azimuth AI ProGuard Rules

# Keep AI model classes
-keep class com.azimuthai.ai.** { *; }
-keep class com.azimuthai.backend.** { *; }

# Keep security classes
-keep class com.azimuthai.security.** { *; }

# Keep serialization classes
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep for retrofit
-keep class com.azimuthai.backend.api.** { *; }
-keep class com.azimuthai.backend.models.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Keep hilt
-keep class * extends dagger.internal.Binding
-keep class * extends dagger.internal.ModuleAdapter
-keep class * extends dagger.internal.StaticInjection

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep tensorflow lite
-keep class org.tensorflow.lite.** { *; }
-keep class org.tensorflow.lite.gpu.** { *; }
-keep class org.tensorflow.lite.support.** { *; }

# Keep cameraX
-keep class androidx.camera.** { *; }

# Keep media3
-keep class androidx.media3.** { *; }

# Keep security crypto
-keep class androidx.security.crypto.** { *; }

# Keep work manager
-keep class androidx.work.** { *; }

# Keep kotlinx.coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep compose
-keep class androidx.compose.** { *; }

# Keep coil
-keep class coil.** { *; }

# Keep ktor
-keep class io.ktor.** { *; }

# Keep timber
-keep class timber.log.Timber** { *; }

# Keep permissionx
-keep class com.guolindev.permissionx.** { *; }

# Keep llama.cpp
-keep class com.github.woheller69.llama.** { *; }

# Keep rnnoise
-keep class com.github.Rikorose.rnnoise.** { *; }

# Keep ffmpeg
-keep class com.arthenica.ffmpegkit.** { *; }

# Optimization settings
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontskipnonpubliclibraryclassmembers
-dontpreverify
-verbose
-allowaccessmodification
-mergeinterfacesaggressively

# Keep line numbers for debugging
-keepattributes SourceFile,LineNumberTable

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

-assumenosideeffects class timber.log.Timber {
    public static void v(...);
    public static void i(...);
    public static void w(...);
    public static void d(...);
    public static void e(...);
}