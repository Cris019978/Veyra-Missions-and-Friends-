# Reglas R8 / ProGuard para Veyra: Missions and Friends (V1.1 Release)

# Conservar BuildConfig para validación segura en tiempo de ejecución (DEBUG = false en release)
-keep class com.example.BuildConfig { *; }

# Modelos locales, Room, BLE, Ruleta y Sistema Táctico Veyra 2
-keep class com.example.data.model.** { *; }
-keep class com.example.ble.** { *; }
-keep class com.example.veyra2.** { *; }
-keep class com.example.roulette.** { *; }
-keep class com.example.data.local.** { *; }

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Conservar clases y metadatos necesarios de Compose / Lifecycle
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# osmdroid & Mapas offline/tile cache
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# Play Services / Firebase opcionales
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn org.apache.http.**

# Eliminar trazas verbosas de depuración en compilación release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
