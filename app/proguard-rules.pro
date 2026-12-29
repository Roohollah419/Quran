# Gson 2.10.1 ships no R8 rules of its own (they were added in 2.11.0).

# Gson reads generic types (e.g. List<QuranVerse>) from the Signature attribute.
-keepattributes Signature

# R8 full mode only retains Signature on classes matched by a keep rule, so the
# anonymous TypeToken subclass in QuranJsonParser needs one.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken

# Classes Gson fills by reflection: field names must match the keys in quran.json.
-keep class com.example.quran.utils.QuranJsonParser$QuranChapter {
    <init>();
    <fields>;
}
-keep class com.example.quran.utils.QuranJsonParser$QuranVerse {
    <init>();
    <fields>;
}
