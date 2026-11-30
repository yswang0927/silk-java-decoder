//
// 适配 JVM 的日志实现：
// - Android 构建仍走 logcat，保持原有行为；
// - Linux / macOS / 通用 JVM 构建输出到 stdout。
//

#ifndef SILKDECODER_PUBLIC_H
#define SILKDECODER_PUBLIC_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#ifdef __ANDROID__
#include <android/log.h>
#endif

typedef const char* String;     // 字符串别名

#ifndef DEBUG
#define DEBUG 1                 // 是否输出调试日志，可通过 -DDEBUG=0 关闭
#endif
#define LOG_TAG "silk"

#if DEBUG
    #ifdef __ANDROID__
        #define LOG_I(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
        #define LOG_D(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
        #define LOG_E(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
    #else
        #define LOG_I(...) do { printf("[I/" LOG_TAG "] "); printf(__VA_ARGS__); printf("\n"); } while (0)
        #define LOG_D(...) do { printf("[D/" LOG_TAG "] "); printf(__VA_ARGS__); printf("\n"); } while (0)
        #define LOG_E(...) do { printf("[E/" LOG_TAG "] "); printf(__VA_ARGS__); printf("\n"); } while (0)
    #endif
    #define LOG_PRINTF(...) printf(__VA_ARGS__)
#else
    #define LOG_I(...)
    #define LOG_D(...)
    #define LOG_E(...)
    #define LOG_PRINTF(...)
#endif

#endif //SILKDECODER_PUBLIC_H
