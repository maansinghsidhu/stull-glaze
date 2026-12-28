# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.stullglaze.**$$serializer { *; }
-keepclassmembers class com.northfield.stullglaze.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.stullglaze.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities (R8 Full Mode constructor & metadata safety)
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keepclassmembers @androidx.room.Entity class * {
    <init>(...);
}
-keep class com.northfield.stullglaze.data.local.** { <init>(...); }

# Google Play Billing Library v8
-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic, Auth & Firestore
-keepattributes Signature
-keepattributes Exceptions
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.stullglaze.widget.** { *; }
