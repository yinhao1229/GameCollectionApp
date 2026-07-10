# ProGuard rules for 萌萌棋乐园
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# Keep data classes
-keep class com.gamecollection.data.db.entity.** { *; }
-keep class com.gamecollection.domain.model.** { *; }