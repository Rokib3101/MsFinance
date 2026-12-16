# Gson serialises these classes by field name, so the names must survive shrinking.
-keep class com.rokib3101.msfinance.data.model.** { *; }
-keepclassmembers class com.rokib3101.msfinance.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
