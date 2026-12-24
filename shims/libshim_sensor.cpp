/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <dlfcn.h>

#include <cstring>
#include <mutex>
#include <new>
#include <unordered_map>

#include <sensor/SensorEventQueue.h>
#include <utils/String16.h>
#include <utils/String8.h>
#include <utils/StrongPointer.h>

namespace android {

class Sensor;

class SensorManager {
  public:
    static SensorManager& getInstanceForPackage(const String16& packageName);
    explicit SensorManager(const String16& opPackageName);
    Sensor const* getDefaultSensor(int type);
    sp<SensorEventQueue> createEventQueue(String8 packageName, int mode);
    sp<SensorEventQueue> createEventQueue(
            String8 packageName, int mode, String16 attributionTag);
};

namespace {

std::mutex gShimSensorMutex;
std::unordered_map<const void*, SensorManager*> gShimSensorInstances;
SensorManager* gRealSensorManager = nullptr;

void* resolveSensorSymbol(const char* symbol) {
    static void* libsensorHandle = []() -> void* {
        void* h = dlopen("libsensor.so", RTLD_NOLOAD);
        return h ? h : dlopen("libsensor.so", RTLD_LAZY);
    }();
    if (libsensorHandle) {
        if (void* sym = dlsym(libsensorHandle, symbol)) {
            return sym;
        }
    }
    return dlsym(RTLD_NEXT, symbol);
}

// libcam.utils.sensorlistener.so exports its own SensorManager::sLock and calls
// SensorManager::SensorManager(String16) while holding sLock. Calling
// libsensor's getInstanceForPackage() from here re-acquires the interposed sLock
// and deadlocks. Construct libsensor's SensorManager directly via (String16, int).
SensorManager* createRealSensorManager(const String16& opPackageName) {
    using WaitFn = status_t (*)(void*);
    using CtorFn = void (*)(void*, const String16&, int);
    static WaitFn realWait = reinterpret_cast<WaitFn>(resolveSensorSymbol(
            "_ZN7android13SensorManager20waitForSensorServiceEPNS_2spINS_13ISensorServerEEE"));
    static CtorFn realCtor = reinterpret_cast<CtorFn>(
            resolveSensorSymbol("_ZN7android13SensorManagerC1ERKNS_8String16Ei"));
    if (realWait) {
        realWait(nullptr);
    }
    if (!realCtor) {
        return nullptr;
    }
    constexpr size_t kRealSensorManagerSize = 512;
    void* mem = ::operator new(kRealSensorManagerSize);
    std::memset(mem, 0, kRealSensorManagerSize);
    realCtor(mem, opPackageName, 0);
    return reinterpret_cast<SensorManager*>(mem);
}

SensorManager& resolveRealSensorManager(const void* shimThis) {
    std::lock_guard<std::mutex> lock(gShimSensorMutex);
    auto it = gShimSensorInstances.find(shimThis);
    if (it != gShimSensorInstances.end() && it->second != nullptr) {
        return *it->second;
    }
    if (!gRealSensorManager) {
        gRealSensorManager = createRealSensorManager(String16());
    }
    gShimSensorInstances[shimThis] = gRealSensorManager;
    return *gRealSensorManager;
}

}  // namespace

// Legacy blobs allocate sizeof(Android 5 SensorManager) and invoke C1 directly,
// overflowing Android 14 SensorManager's larger layout. Redirect to a real
// SensorManager instance allocated safely without touching SensorManager::sLock.
SensorManager::SensorManager(const String16& opPackageName) {
    std::lock_guard<std::mutex> lock(gShimSensorMutex);
    if (!gRealSensorManager) {
        gRealSensorManager = createRealSensorManager(opPackageName);
    }
    gShimSensorInstances[this] = gRealSensorManager;
}

Sensor const* SensorManager::getDefaultSensor(int type) {
    using GetDefaultSensorFn = Sensor const* (*)(SensorManager*, int);
    static GetDefaultSensorFn realGetDefaultSensor = reinterpret_cast<GetDefaultSensorFn>(
            resolveSensorSymbol("_ZN7android13SensorManager16getDefaultSensorEi"));
    if (!realGetDefaultSensor) {
        return nullptr;
    }
    return realGetDefaultSensor(&resolveRealSensorManager(this), type);
}

sp<SensorEventQueue> SensorManager::createEventQueue(String8 packageName, int mode) {
    return resolveRealSensorManager(this).createEventQueue(packageName, mode, String16());
}

}  // namespace android
