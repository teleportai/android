# Preserve line numbers for readable crash reports and log correlation.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Timber logging (release tree strips verbose/debug; keep for warn/error stacks).
-keep class timber.log.** { *; }
-keep class com.example.app.logging.** { *; }
