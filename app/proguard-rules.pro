# Keep Kotlin metadata and Compose/ViewModel classes
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ML Kit Text Recognition & CameraX (bundled consumer rules also apply)
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-keep class com.glutenbynumbers.app.model.** { *; }
