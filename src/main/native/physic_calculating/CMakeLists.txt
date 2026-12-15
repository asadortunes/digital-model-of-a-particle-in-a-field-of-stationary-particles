cmake_minimum_required(VERSION 3.18)
cmake_policy(SET CMP0219 NEW)
project(particle_jni CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(JNI REQUIRED)

add_library(particle_jni SHARED particle_jni.cpp)

target_include_directories(particle_jni PRIVATE
    ${JNI_INCLUDE_DIRS}
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# Чтобы Windows не искал библиотеку как particle_jni.dll.lib при линковке JVM
if(WIN32)
    target_compile_options(particle_jni PRIVATE /W3)
else()
    target_compile_options(particle_jni PRIVATE -Wall -Wextra)
endif()

install(TARGETS particle_jni DESTINATION .)