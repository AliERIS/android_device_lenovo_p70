namespace android {
class CameraParameters {
public:
    static const char KEY_SNAPSHOT_PICTURE_FLIP[];
};

// Matches MediaTek's historical key string typo in proprietary blobs.
const char CameraParameters::KEY_SNAPSHOT_PICTURE_FLIP[] = "snapshot-picture-filp";
}  // namespace android
