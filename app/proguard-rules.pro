# Board2Code R8 Full-Mode Keep Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# Kotlinx Serialization
-keepclassmembers class kotlinx.serialization.json.** { *; }
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static final <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keep class <1>$$serializer { *; }
-if @kotlinx.serialization.Serializable class **
-keep class <1>$Companion {
    *** serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.northfield.board2code.** { *; }

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.northfield.board2code.data.cloud.** { *; }
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Play Services ML Kit Text Recognition
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Jetpack Glance Widgets
-keep class androidx.glance.** { *; }
-keep class com.northfield.board2code.widget.** { *; }
