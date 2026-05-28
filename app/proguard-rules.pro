# Proguard rules for App
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Room compiler generated classes
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
