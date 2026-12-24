/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <new>
#include <binder/IBinder.h>
#include <gui/IGraphicBufferProducer.h>
#include <gui/Surface.h>
#include <ui/GraphicBufferMapper.h>
#include <utils/StrongPointer.h>

extern "C" void* _ZN7android7SurfaceC1ERKNS_2spINS_22IGraphicBufferProducerEEEb(
        void* thisptr,
        const android::sp<android::IGraphicBufferProducer>& bufferProducer,
        bool controlledByApp) {
    return new (thisptr) android::Surface(
            bufferProducer, controlledByApp, android::sp<android::IBinder>());
}

extern "C" android::status_t _ZN7android19GraphicBufferMapper6unlockEPK13native_handle(
        android::GraphicBufferMapper* self, buffer_handle_t handle) {
    return self->unlock(handle, nullptr);
}
