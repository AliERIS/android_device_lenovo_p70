/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <media/AudioSystem.h>
#include <system/audio.h>

extern "C" audio_policy_dev_state_t _ZN7android11AudioSystem24getDeviceConnectionStateEjPKc(
        uint32_t device, const char* device_address) {
    return android::AudioSystem::getDeviceConnectionState(
            static_cast<audio_devices_t>(device), device_address);
}
