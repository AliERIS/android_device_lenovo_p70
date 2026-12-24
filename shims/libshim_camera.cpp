#include <cstdint>
#include <cstring>
#include <string>
#include <input/PropertyMap.h>
#include <utils/String8.h>

namespace {
const char* findExtension(const char* str) {
    if (!str) {
        return nullptr;
    }
    const char* lastSlash = std::strrchr(str, '/');
    const char* start = lastSlash ? (lastSlash + 1) : str;
    return std::strrchr(start, '.');
}
}  // namespace

android::String8 shimString8GetBasePath(const android::String8* self)
        __asm__("_ZNK7android7String811getBasePathEv");

android::String8 shimString8GetBasePath(const android::String8* self) {
    const char* str = self->c_str();
    const char* ext = findExtension(str);
    if (ext == nullptr) {
        return *self;
    }
    return android::String8(str, ext - str);
}

namespace android {
class CameraParameters {
public:
    static const char KEY_SNAPSHOT_PICTURE_FLIP[];
};

// Matches MediaTek's historical key string typo in proprietary blobs.
const char CameraParameters::KEY_SNAPSHOT_PICTURE_FLIP[] = "snapshot-picture-filp";
}  // namespace android

extern "C" void _ZN7android11PropertyMap11addPropertyERKNS_7String8ES3_(
        android::PropertyMap* self,
        const android::String8& key,
        const android::String8& value) {
    self->addProperty(std::string(key.c_str()), std::string(value.c_str()));
}

extern "C" bool _ZNK7android11PropertyMap11hasPropertyERKNS_7String8E(
        const android::PropertyMap* self,
        const android::String8& key) {
    return self->getString(std::string(key.c_str())).has_value();
}

extern "C" bool _ZNK7android11PropertyMap14tryGetPropertyERKNS_7String8ERS1_(
        const android::PropertyMap* self,
        const android::String8& key,
        android::String8& outValue) {
    auto val = self->getString(std::string(key.c_str()));
    if (!val.has_value()) {
        return false;
    }
    outValue = val->c_str();
    return true;
}

extern "C" bool _ZNK7android11PropertyMap14tryGetPropertyERKNS_7String8ERb(
        const android::PropertyMap* self,
        const android::String8& key,
        bool& outValue) {
    auto val = self->getBool(std::string(key.c_str()));
    if (!val.has_value()) {
        return false;
    }
    outValue = *val;
    return true;
}

extern "C" bool _ZNK7android11PropertyMap14tryGetPropertyERKNS_7String8ERi(
        const android::PropertyMap* self,
        const android::String8& key,
        int32_t& outValue) {
    auto val = self->getInt(std::string(key.c_str()));
    if (!val.has_value()) {
        return false;
    }
    outValue = *val;
    return true;
}

extern "C" bool _ZNK7android11PropertyMap14tryGetPropertyERKNS_7String8ERf(
        const android::PropertyMap* self,
        const android::String8& key,
        float& outValue) {
    auto val = self->getFloat(std::string(key.c_str()));
    if (!val.has_value()) {
        return false;
    }
    outValue = *val;
    return true;
}
