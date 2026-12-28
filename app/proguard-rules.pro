# Kotlinx Serialization (including nested @Serializable & enums under R8 Full Mode)
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature, Exceptions
-dontnote kotlinx.serialization.AnnotationsKt
-keep @kotlinx.serialization.Serializable class ** { *; }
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
-keepclassmembers enum com.northfield.stullglaze.domain.model.** { *; }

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

# Firebase AI Logic, Ktor, Auth, Firestore & Credential Manager
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-dontwarn io.ktor.**
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.stullglaze.widget.** { *; }
