# Production R8 / ProGuard rules for Google Play Store release builds

# Preserve source file & line numbers for Google Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database entities, DAOs, and generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.bubbleshooter.data.** { *; }

# Keep Kotlin Metadata & Coroutines runtime classes
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn kotlinx.coroutines.debug.**

