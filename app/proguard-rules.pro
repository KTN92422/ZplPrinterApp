# This is a configuration file for ProGuard.
# http://proguard.sourceforge.net/index.html#manual/usage.html

-dontusemixedcaseclassnames

# Zebra Link-OS SDK
-keep class com.zebra.sdk.** { *; }
-dontwarn com.zebra.sdk.**

# Room Database
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Retrofit (if used in future)
-keepattributes Signature
-keepattributes InnerClasses
-keep class com.google.gson.** { *; }
-keep class com.google.inject.** { *; }
-keep class org.apache.http.** { *; }
-keep class org.apache.james.mime4j.** { *; }
-keep class javax.inject.** { *; }

# Keep your models and data classes
-keep class com.sirket.zplprintmanager.data.model.** { *; }
-keep class com.sirket.zplprintmanager.data.db.** { *; }
-keep class com.sirket.zplprintmanager.bluetooth.** { *; }

# Keep generic types
-keepclassmembers class * {
    *** *(...);
}

# Keep enum constants
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep parcelable objects
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# GsonFormat rule (for JSON serialization)
-keep class com.sirket.zplprintmanager.data.** { *; }