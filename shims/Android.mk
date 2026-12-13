LOCAL_PATH := $(call my-dir)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_icu58.c
LOCAL_SHARED_LIBRARIES := libicuuc
LOCAL_C_INCLUDES := external/icu/icu4c/source/common
LOCAL_MODULE := libshim_icu58
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := both
include $(BUILD_SHARED_LIBRARY)

include $(CLEAR_VARS)
LOCAL_SRC_FILES := libshim_skia.c
LOCAL_MODULE := libskia
LOCAL_MODULE_TAGS := optional
LOCAL_MULTILIB := 32
include $(BUILD_SHARED_LIBRARY)
