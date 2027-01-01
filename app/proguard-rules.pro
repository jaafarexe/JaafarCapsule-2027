# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class com.jaafar.capsule2027.data.local.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.jaafar.capsule2027.**$$serializer { *; }
-keepclassmembers class com.jaafar.capsule2027.** { *** Companion; }
-keepclasseswithmembers class com.jaafar.capsule2027.** { kotlinx.serialization.KSerializer serializer(...); }

# Domain & Navigation models
-keep class com.jaafar.capsule2027.domain.model.** { *; }
-keep class com.jaafar.capsule2027.core.navigation.** { *; }

# Hilt & WorkManager
-keep class com.jaafar.capsule2027.notifications.DailyCheckWorker { *; }
-keep class com.jaafar.capsule2027.notifications.DailyReminderReceiver { *; }
-keep class com.jaafar.capsule2027.notifications.RescheduleReceiver { *; }

# Media3 / CameraX full-mode safe keeps
-dontwarn androidx.media3.**
-dontwarn androidx.camera.**
-keepclassmembers class androidx.media3.effect.** { *; }
-keep class androidx.camera.camera2.** { *; }
-keep class androidx.camera.core.** { *; }
-keep class androidx.camera.video.** { *; }
-keep class androidx.camera.view.** { *; }
-keep class androidx.camera.lifecycle.** { *; }
-keep class * implements androidx.camera.core.CameraXConfig$Provider { *; }
-keep class com.google.common.util.concurrent.ListenableFuture { *; }

# Preserve line numbers for clean local crash traces (zero crash SDKs)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
