/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <sensor/SensorEventQueue.h>
#include <utils/String16.h>
#include <utils/String8.h>
#include <utils/StrongPointer.h>

namespace android {

class SensorManager {
  public:
    sp<SensorEventQueue> createEventQueue(String8 packageName, int mode);
    sp<SensorEventQueue> createEventQueue(
            String8 packageName, int mode, String16 attributionTag);
};

sp<SensorEventQueue> SensorManager::createEventQueue(String8 packageName, int mode) {
    return createEventQueue(packageName, mode, String16());
}

}  // namespace android
