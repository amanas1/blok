# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep line numbers for debugging
-keepattributes SourceFile,LineNumberTable

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }

# Keep R8 full mode
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# Keep AccessibilityService
-keep class com.instafocus.app.service.** { *; }

# Keep BroadcastReceivers
-keep class com.instafocus.app.receiver.** { *; }
