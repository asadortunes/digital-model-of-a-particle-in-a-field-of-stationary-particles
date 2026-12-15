#define NOMINMAX
#include <jni.h>
#include <cmath>
#include <algorithm>
#include "sources_GUI_Controller_NativePhysics.h"

extern "C" JNIEXPORT jdoubleArray JNICALL
Java_sources_GUI_Controller_NativePhysics_calculateForces(
    JNIEnv* env,
    jobject,
    jdouble movingX,
    jdouble movingY,
    jdoubleArray staticXArr,
    jdoubleArray staticYArr,
    jdouble R0,
    jdouble k,
    jdouble alpha,
    jint lawType
) {
    if (staticXArr == nullptr || staticYArr == nullptr) {
        return env->NewDoubleArray(0);
    }

    const jsize nX = env->GetArrayLength(staticXArr);
    const jsize nY = env->GetArrayLength(staticYArr);
    const jsize n = (nX < nY) ? nX : nY;

    jdouble* sx = env->GetDoubleArrayElements(staticXArr, nullptr);
    jdouble* sy = env->GetDoubleArrayElements(staticYArr, nullptr);
    if (sx == nullptr || sy == nullptr) {
        if (sx != nullptr) env->ReleaseDoubleArrayElements(staticXArr, sx, JNI_ABORT);
        if (sy != nullptr) env->ReleaseDoubleArrayElements(staticYArr, sy, JNI_ABORT);
        return env->NewDoubleArray(0);
    }

    double fx = 0.0;
    double fy = 0.0;

    const double safeR0 = (R0 > 1e-6) ? R0 : 50.0;
    const double alphaNorm = std::max(0.2, alpha / 35.0);

    for (jsize i = 0; i < n; ++i) {
        const double dx = movingX - sx[i];
        const double dy = movingY - sy[i];
        const double r = std::sqrt(dx * dx + dy * dy);

        if (r < 1e-9) continue;

        double F = 0.0;

        if (lawType == 0) {
            // линейный закон
            // p = R0/r; F = k * p * (1 - p)
            const double p = safeR0 / r;
            F = k * p * (1.0 - p);
        } else if (lawType == 1) {
            // квадратичный закон
            // F = k * p^2 * (1 - p)
            const double p = safeR0 / r;
            F = k * p * p * (1.0 - p);
        } else {
            // экспоненциальный закон
            // F = 2k * exp(-alpha*u) * (1 - exp(-alpha*u)), u = (r - R0)/R0
            const double u = (r - R0) / safeR0;
            const double e = std::exp(-alphaNorm * u);
            F = 2.0 * k * e * (1.0 - e);
        }

        fx -= F * (dx / r);
        fy -= F * (dy / r);
    }

    env->ReleaseDoubleArrayElements(staticXArr, sx, 0);
    env->ReleaseDoubleArrayElements(staticYArr, sy, 0);

    jdoubleArray result = env->NewDoubleArray(2);
    if (result == nullptr) {
        return nullptr;
    }

    const jdouble res[2] = { fx, fy };
    env->SetDoubleArrayRegion(result, 0, 2, res);
    return result;
}