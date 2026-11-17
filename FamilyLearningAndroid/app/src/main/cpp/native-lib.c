/*
 * 实验4：使用结构化方法进行软件功能模块的开发
 * 模块：PiCore（莱布尼茨级数计算 π）
 *
 *   π/4 = 1 - 1/3 + 1/5 - 1/7 + ...
 *
 * 外部接口（由 Kotlin 层通过 JNI 调用）：
 *   calculatePiNative(eps)       -> π 近似值
 *   calculatePiDetailNative(eps) -> [π 近似值, 迭代次数, 耗时(ms)]
 */

#include <jni.h>
#include <math.h>
#include <time.h>

/* 迭代次数上限，防止 eps 过小导致界面长时间无响应 */
#define LEIBNIZ_MAX_ITERATIONS 300000000LL

static double now_ms(void) {
    struct timespec ts;
    clock_gettime(CLOCK_MONOTONIC, &ts);
    return (double) ts.tv_sec * 1000.0 + (double) ts.tv_nsec / 1000000.0;
}

/*
 * 核心模块：计算 π 的近似值。
 * 停止条件：下一个待累加的项对 π 的贡献 4/(2n+1) 已不超过 epsilon。
 */
static double leibniz_pi(double epsilon, long long *iterations_out) {
    double quarter = 0.0;
    long long n = 0;

    if (iterations_out != NULL) {
        *iterations_out = 0;
    }

    if (!(epsilon > 0.0) || epsilon >= 1.0) {
        return NAN;
    }

    for (;;) {
        double term = 1.0 / (2.0 * (double) n + 1.0);

        if ((n & 1LL) == 0) {
            quarter += term;
        } else {
            quarter -= term;
        }
        n++;

        /* 下一项 4/(2n+1) 已小于精度要求，停止累加 */
        if (4.0 / (2.0 * (double) n + 1.0) <= epsilon) {
            break;
        }

        if (n >= LEIBNIZ_MAX_ITERATIONS) {
            break;
        }
    }

    if (iterations_out != NULL) {
        *iterations_out = n;
    }

    return 4.0 * quarter;
}

JNIEXPORT jdouble JNICALL
Java_com_familylearning_mobile_MainActivity_calculatePiNative(
        JNIEnv *env,
        jobject thiz,
        jdouble epsilon) {
    (void) env;
    (void) thiz;
    return (jdouble) leibniz_pi((double) epsilon, NULL);
}

JNIEXPORT jdoubleArray JNICALL
Java_com_familylearning_mobile_MainActivity_calculatePiDetailNative(
        JNIEnv *env,
        jobject thiz,
        jdouble epsilon) {
    jdouble values[3];
    jdoubleArray result;
    long long iterations = 0;
    double start;
    double pi;

    (void) thiz;

    start = now_ms();
    pi = leibniz_pi((double) epsilon, &iterations);

    values[0] = (jdouble) pi;
    values[1] = (jdouble) iterations;
    values[2] = (jdouble) (now_ms() - start);

    result = (*env)->NewDoubleArray(env, 3);
    if (result == NULL) {
        return NULL;
    }

    (*env)->SetDoubleArrayRegion(env, result, 0, 3, values);
    return result;
}

