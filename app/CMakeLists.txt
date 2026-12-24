# Modified by the Argabor Hacker's Keyboard fork for Android 16.

cmake_minimum_required(VERSION 3.22.1)
project(hackerskeyboard LANGUAGES CXX)

add_library(jni_pckeyboard SHARED
    src/main/cpp/org_pocketworkstation_pckeyboard_BinaryDictionary.cpp
    src/main/cpp/dictionary.cpp
    src/main/cpp/char_utils.cpp
)

find_library(log-lib log REQUIRED)
target_link_libraries(jni_pckeyboard PRIVATE ${log-lib})
