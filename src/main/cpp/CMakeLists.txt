cmake_minimum_required(VERSION 3.16)

project(silkdecoder-jni LANGUAGES C CXX)

set(CMAKE_C_STANDARD 99)
set(CMAKE_CXX_STANDARD 11)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# 1. 查找 JNI 头文件。优先使用本机 JDK；没有 JDK 时使用随模块附带的 jni-headers。
find_package(JNI QUIET)
if(NOT JNI_INCLUDE_DIRS)
    set(JNI_INCLUDE_DIRS "${CMAKE_CURRENT_SOURCE_DIR}/jni-headers")
    if(APPLE)
        list(APPEND JNI_INCLUDE_DIRS "${CMAKE_CURRENT_SOURCE_DIR}/jni-headers/darwin")
    elseif(UNIX)
        list(APPEND JNI_INCLUDE_DIRS "${CMAKE_CURRENT_SOURCE_DIR}/jni-headers/linux")
    endif()
    message(STATUS "JNI headers: bundled (${JNI_INCLUDE_DIRS})")
else()
    message(STATUS "JNI headers: ${JNI_INCLUDE_DIRS}")
endif()

# 2. 收集源码（与 Android 版保持一致，但排除 ARM 汇编：服务端 x86_64/aarch64 用不到）
aux_source_directory(interface SILK_INTERFACE)
aux_source_directory(src SILK_SRC)
aux_source_directory(include LAME_INCLUDE)
aux_source_directory(libmp3lame LAME_LIB)
aux_source_directory(util UTIL)
aux_source_directory(head HEAD)

list(FILTER SILK_SRC EXCLUDE REGEX "\\.S$")

add_library(silk_decoder SHARED
        ${SILK_INTERFACE}
        ${SILK_SRC}
        ${LAME_INCLUDE}
        ${LAME_LIB}
        ${UTIL}
        ${HEAD}
        decoder.cpp)

set_target_properties(silk_decoder PROPERTIES OUTPUT_NAME "silk_decoder")

target_include_directories(silk_decoder PRIVATE
        ${JNI_INCLUDE_DIRS}
        head
        util
        interface
        src
        include
        libmp3lame)

target_compile_definitions(silk_decoder PRIVATE STDC_HEADERS=1)

# LAME 3.100 在 Android/Bionic 下依赖隐式 stdint.h，glibc 下需要显式注入
target_compile_options(silk_decoder PRIVATE -include stdint.h)

if(UNIX AND NOT APPLE)
    target_link_libraries(silk_decoder PRIVATE m)
endif()

# 3. 安装到模块 resources 下，方便 Spring Boot 直接从 classpath 加载
set(NATIVE_RESOURCE_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../resources/native/${CMAKE_SYSTEM_PROCESSOR}"
    CACHE PATH "目标 native 库输出目录")
install(TARGETS silk_decoder LIBRARY DESTINATION "${NATIVE_RESOURCE_DIR}")
