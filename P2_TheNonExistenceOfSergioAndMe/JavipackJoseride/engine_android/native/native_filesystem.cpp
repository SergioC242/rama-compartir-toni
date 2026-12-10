#include <jni.h>
#include <string>

// Include the header from your imported sha256 library
#include <picosha2.h> 

extern "C" JNIEXPORT jstring JNICALL
Java_com_nihongohomebase_engine_1android_FileSystemEngineAndroid_sha256Impl(
        JNIEnv* env,
        jobject /* this */,
        jstring key) {

    if (key == nullptr) {
        return nullptr;
    }

    // 1. Convert jstring to standard C string
    const char* rawKey = env->GetStringUTFChars(key, nullptr);
    std::string input(rawKey);
    env->ReleaseStringUTFChars(key, rawKey); // Always release to prevent memory leaks

    // 2. Call your imported SHA-256 library (adjust to match your library's actual API)
    std::string hashHex{};
    picosha2::hash256_hex_string(input, hashHex); 

    // 3. Return the result back to Kotlin/Java as a jstring
    return env->NewStringUTF(hashHex.c_str());
}
