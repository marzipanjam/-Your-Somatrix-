# Somatrix ProGuard / R8 Optimization & Obfuscation Rules

# Room Database
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# DataStore Preferences
-keep class androidx.datastore.preferences.** { *; }

# Biometrics
-keep class androidx.biometric.** { *; }

# Moshi / JSON serialization
-keep class com.squareup.moshi.** { *; }
-keep class * implements com.squareup.moshi.JsonAdapter
-keep @com.squareup.moshi.JsonClass class * { *; }

# Retain application models for safe serialization & reflection
-keep class com.example.data.model.** { *; }
-keepclassmembers class com.example.data.model.** { *; }
