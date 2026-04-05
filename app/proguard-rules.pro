# proguard-rules.pro
# Smart Study Manager – ProGuard rules (kept minimal as no obfuscation needed for this project)

# Keep all model classes
-keep class com.example.smartstudymanager.Topic { *; }
-keep class com.example.smartstudymanager.TopicManager { *; }

# Keep Activity names for AndroidManifest references
-keep public class * extends android.app.Activity
