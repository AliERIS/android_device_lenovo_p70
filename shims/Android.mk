LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_icu58.c
LOCAL_SHARED_LIBRARIES := libandroidicu libssl
LOCAL_C_INCLUDES := external/icu/libandroidicu/include external/boringssl/include
LOCAL_MODULE := libshim_icu58
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_skia.c
LOCAL_MODULE := libskia
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_sensor.cpp
LOCAL_SHARED_LIBRARIES := libsensor libutils libdl
LOCAL_MODULE := libshim_sensor
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_gui.cpp
LOCAL_SHARED_LIBRARIES := libgui libui libutils libbinder
LOCAL_MODULE := libshim_gui
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_audio.cpp
LOCAL_SHARED_LIBRARIES := libaudioclient libaudiobase
LOCAL_HEADER_LIBRARIES := libaudio_system_headers
LOCAL_MODULE := libshim_audio
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_camera.cpp
LOCAL_SHARED_LIBRARIES := libinput libutils
LOCAL_MODULE := libshim_camera
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_mnl.cpp
LOCAL_SHARED_LIBRARIES := libdl
LOCAL_MODULE := libshim_mnl
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := 32
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_logwrap.cpp
LOCAL_SHARED_LIBRARIES := liblogwrap
LOCAL_MODULE := libshim_logwrap
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
LOCAL_OVERRIDES_MODULES := \
    AvatarPicker \
    Backgrounds \
    BuiltInPrintService \
    Canvas \
    DeviceAsWebcam \
    DeviceDiagnostics \
    EasterEgg \
    EmergencyInfo \
    LiveWallpapersPicker \
    NotoSerifCJK-Regular.ttc \
    PhotoTable \
    PrintSpooler \
    QuickAccessWallet \
    ThemePicker \
    simpleperf \
    vim
include $(BUILD_SHARED_LIBRARY)
