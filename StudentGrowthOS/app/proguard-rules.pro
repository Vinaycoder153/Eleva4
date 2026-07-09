# Keep Room entities & Firestore POJOs (reflection-based (de)serialization)
-keep class com.studentgrowthos.app.data.local.entity.** { *; }
-keepclassmembers class com.studentgrowthos.app.data.local.entity.** { *; }

# Firebase / Firestore
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.firebase.** { *; }

# Gemini SDK
-keep class com.google.ai.client.generativeai.** { *; }
