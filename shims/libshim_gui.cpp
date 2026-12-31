/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#include <new>
#include <optional>
#include <binder/IBinder.h>
#include <gui/BufferItem.h>
#include <gui/BufferItemConsumer.h>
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

#if defined(__LP64__)
extern "C" android::status_t
_ZN7android18BufferItemConsumer13acquireBufferEPNS_10BufferItemElb(
        android::BufferItemConsumer* self, android::BufferItem* item,
        nsecs_t presentWhen, bool waitForFence) {
    return self->acquireBuffer(item, presentWhen, waitForFence, std::nullopt);
}
#else
extern "C" android::status_t
_ZN7android18BufferItemConsumer13acquireBufferEPNS_10BufferItemExb(
        android::BufferItemConsumer* self, android::BufferItem* item,
        nsecs_t presentWhen, bool waitForFence) {
    return self->acquireBuffer(item, presentWhen, waitForFence, std::nullopt);
}
#endif

extern "C" android::status_t
_ZN7android18BufferItemConsumer13releaseBufferERKNS_10BufferItemERKNS_2spINS_5FenceEEE(
        android::BufferItemConsumer* self, const android::BufferItem& item,
        const android::sp<android::Fence>& releaseFence) {
    return self->releaseBuffer(item, releaseFence, std::nullopt);
}
