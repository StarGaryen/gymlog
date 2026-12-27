# Keep Room entities & Kotlin serialization models
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keep class com.gymlog.app.data.local.** { *; }
-keep class com.gymlog.app.data.repository.Backup* { *; }
