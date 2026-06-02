cmake_minimum_required(VERSION 3.22.1)

set(CMAKE_TRY_COMPILE_TARGET_TYPE STATIC_LIBRARY)

project(appledecryptor CXX)

set(ANDROID_RUNTIME_LIB_DIR "${ANDROID_NDK}/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android")
set(CMAKE_CXX_LINK_EXECUTABLE "${CMAKE_C_COMPILER} <FLAGS> <CMAKE_CXX_LINK_FLAGS> <LINK_FLAGS> <OBJECTS> -o <TARGET> <LINK_LIBRARIES>")
add_library(appledecryptor SHARED appledecryptor.cpp)

target_link_options(
    appledecryptor
    PRIVATE
    "-L${ANDROID_RUNTIME_LIB_DIR}/32"
    "-L${ANDROID_RUNTIME_LIB_DIR}"
)

find_library(log-lib log)

target_link_libraries(appledecryptor ${log-lib})
