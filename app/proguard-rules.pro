# Omni Path release keep rules.
#
# The app is plain Kotlin + AndroidX + kotlinx-coroutines and builds its UI programmatically
# (no reflection, no JNI, no serialization library), so the default R8 rules shipped inside the
# AndroidX/coroutines artifacts are sufficient. Nothing extra needs to be kept.
#
# If a dependency that reflects over class names is added later, add its keep rules here and
# re-test the release build before shipping.
#
# IMPORTANT: ViewModels are instantiated reflectively by the AndroidX ViewModelProvider
# (SavedStateViewModelFactory looks up the (Application) / () constructor at runtime).
# Without these rules R8 strips the constructor as "unused" and the release build crashes at
# startup with "Cannot create an instance of class v1.a". Keep all ViewModel constructors.
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}

# Belt and braces: never strip or rename the ViewModel the app constructs itself.
-keep class com.pathogenguide.app.AppDataViewModel { <init>(android.app.Application); }
