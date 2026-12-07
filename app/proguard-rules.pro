# Keep Room entities and database classes
-keep class com.rokib3101.msfinance.data.local.** { *; }

# Keep Gson models and serialization targets
-keep class com.rokib3101.msfinance.core.services.BackupSummary { *; }
-keepclassmembers class com.rokib3101.msfinance.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
