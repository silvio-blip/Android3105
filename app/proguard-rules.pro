# ProGuard rules for Android3105

# Keep model classes for Room
-keep class com.android3105.data.model.** { *; }

# Keep DAO interfaces
-keep interface com.android3105.data.database.** { *; }

# Keep ViewModels
-keep class com.android3105.features.**.*ViewModel { *; }

# Keep Repository classes
-keep class com.android3105.features.repository.** { *; }

# Keep RootShell
-keep class com.android3105.core.RootShell { *; }

# Keep Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions

# Keep OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep Gson
-keep class com.google.gson.** { *; }

# Keep Kotlin coroutines
-dontwarn kotlinx.coroutines.**
-keep class kotlinx.coroutines.** { *; }

# Keep Room
-dontwarn androidx.room.**
-keep class androidx.room.** { *; }

# Keep Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Keep Accompanist
-dontwarn com.google.accompanist.**
-keep class com.google.accompanist.** { *; }

# Keep Coil
-dontwarn io.coil-kt.**
-keep class io.coil-kt.** { *; }