cmake_minimum_required(VERSION 3.22.1)
project("native_filesystem")

# 1. Include the imported SHA-256 library directory
add_subdirectory("../vendor/PicoSHA2-1.0.1" "./build/vendor/PicoSHA2-1.0.1")

# 2. Define your JNI bridge library ("implementation" file)
add_library(${PROJECT_NAME} SHARED native_filesystem.cpp)

# 3. Link your JNI library against the SHA-256 target (replace 'sha256' with its actual target name)
target_link_libraries(${PROJECT_NAME}
        picosha2
        android
        log)
