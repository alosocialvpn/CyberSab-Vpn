# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Preserve line numbers, annotations, source file attributes, and exceptions for crash reporting & reflection
-keepattributes SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod,*Annotation*,Exceptions

-dontoptimize
-ignorewarnings
-allowaccessmodification

# --- 1. NATIVE & JNI ---
-keepclasseswithmembernames class * {
    native <methods>;
}

# --- 2. ANDROID MANIFEST COMPONENTS & APP SERVICES ---
-keep public class com.cybersabvpn.sabdevz.MainApplication { *; }
-keep public class * extends android.app.Service { *; }
-keep public class * extends android.app.Activity { *; }
-keep public class * extends android.content.BroadcastReceiver { *; }
-keep public class * extends android.content.ContentProvider { *; }
-keep public class * extends android.net.VpnService { *; }

# --- 3. CUSTOM VIEWS (Inflated via XML layouts) ---
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# --- 4. PARANOID STRING DEOBFUSCATOR ---
-keep class io.michaelrocks.paranoid.** { *; }
-keepclassmembers class io.michaelrocks.paranoid.** { *; }

# --- 5. ED25519 CRYPTO SECURITY PROVIDER ---
-keep class net.i2p.crypto.eddsa.** { *; }
-keepclassmembers class net.i2p.crypto.eddsa.** { *; }
-dontwarn net.i2p.crypto.eddsa.**

# --- 6. TRILEAD SSH CORE & CRYPTO ---
-keep class com.trilead.ssh2.** { *; }
-keepclassmembers class com.trilead.ssh2.** { *; }
-dontwarn com.trilead.ssh2.**

# --- 7. CyberSab Vpn APP & THREADS ---
-keep class com.cybersabvpn.sabdevz.** { *; }
-keepclassmembers class com.cybersabvpn.sabdevz.** { *; }

# --- 8. V2RAY & GO / CMAKE / OPENVPN LIBRARIES ---
-keep class go.** { *; }
-keep class libv2ray.** { *; }
-keep class com.v2ray.ang.** { *; }
-keepclassmembers class com.v2ray.ang.** { *; }
-keep class v2ray.ang.** { *; }
-keep class net.openvpn.openvpn.** { *; }
-keepclassmembers class net.openvpn.openvpn.** { *; }

# --- 9. GSON & SERIALIZATION DTOs ---
-keep class com.google.gson.** { *; }
-keep class com.v2ray.ang.dto.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}

# --- 10. MMKV & THIRD-PARTY STORAGE ---
-keep class com.tencent.mmkv.** { *; }
-keepclassmembers class * {
    public void set*(***);
    public *** get*();
}

# --- 11. STRINGFOG ---
-keep class com.github.megatronking.stringfog.** { *; }
-keep class com.cybersabvpn.sabdevz.StringFog { *; }
-keep class **.StringFog { *; }

# Suppress harmless warnings
-dontwarn java.nio.file.Files
-dontwarn java.nio.file.Path
-dontwarn java.nio.file.OpenOption
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.lang.model.element.Modifier
-dontwarn com.google.errorprone.annotations.**
