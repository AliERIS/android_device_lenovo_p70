/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <dlfcn.h>

#include <mutex>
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

SensorManager& resolveRealSensorManager(const void* shimThis) {
    std::lock_guard<std::mutex> lock(gShimSensorMutex);
    auto it = gShimSensorInstances.find(shimThis);
    if (it != gShimSensorInstances.end()) {
        return *it->second;
    }
    SensorManager& mgr = SensorManager::getInstanceForPackage(String16());
    gShimSensorInstances[shimThis] = &mgr;
    return mgr;
}

}  // namespace

// Legacy blobs allocate sizeof(Android 5 SensorManager) and invoke C1 directly,
// overflowing Android 13 SensorManager's larger layout. Redirect to a real
// SensorManager instance allocated by libsensor.so without touching `this`.
SensorManager::SensorManager(const String16& opPackageName) {
    SensorManager& mgr = SensorManager::getInstanceForPackage(opPackageName);
    std::lock_guard<std::mutex> lock(gShimSensorMutex);
    gShimSensorInstances[this] = &mgr;
}

Sensor const* SensorManager::getDefaultSensor(int type) {
    using GetDefaultSensorFn = Sensor const* (*)(SensorManager*, int);
    static GetDefaultSensorFn realGetDefaultSensor = reinterpret_cast<GetDefaultSensorFn>(
            dlsym(RTLD_NEXT, "_ZN7android13SensorManager16getDefaultSensorEi"));
    if (!realGetDefaultSensor) {
        return nullptr;
    }
    return realGetDefaultSensor(&resolveRealSensorManager(this), type);
}

sp<SensorEventQueue> SensorManager::createEventQueue(String8 packageName, int mode) {
    return resolveRealSensorManager(this).createEventQueue(packageName, mode, String16());
}

}  // namespace android
