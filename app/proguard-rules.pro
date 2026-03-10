# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ================= ADS =================

-keep class com.google.android.gms.ads.** { *; }
-keep interface com.google.android.gms.ads.** { *; }

-dontwarn com.google.android.gms.ads.**
# ================= BILLING =================

-keep class com.android.billingclient.** { *; }
-dontwarn com.android.billingclient.**
# ================= KOTLIN =================

-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
# ================= COMPOSE =================

-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
# ================= ROOM =================

-keep class androidx.room.** { *; }
-dontwarn androidx.room.**
# ================= NAVIGATION =================

-keep class androidx.navigation.** { *; }
# ================= DATASTORE =================
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**
# ================= FIREBASE =================
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Firestore
-keep class com.google.firebase.firestore.** { *; }
-dontwarn com.google.firebase.firestore.**
-keepattributes *Annotation*

# Firestore models
-keep class com.happyappstudio.vntax.data.** { *; }

#Unity Ads
-keep class com.unity3d.** { *; }