#
# Copyright (C) 2018-2019 The LineageOS Project
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

-include vendor/lenovo/p70/BoardConfigVendor.mk

LOCAL_PATH := device/lenovo/p70

# Platform
TARGET_BOARD_PLATFORM := mt6752
MTK_BOARD_PLATFORMS := mt6752
TARGET_NO_BOOTLOADER := true
TARGET_NO_FACTORYIMAGE := true
TARGET_BOOTLOADER_BOARD_NAME := mt6752

# Partitions (exact sizes from Lenovo P70 eMMC)
BOARD_BOOTIMAGE_PARTITION_SIZE := 16777216
BOARD_RECOVERYIMAGE_PARTITION_SIZE := 16777216
BOARD_PROTECT1IMAGE_PARTITION_SIZE := 10485760
BOARD_PROTECT2IMAGE_PARTITION_SIZE := 10485760
BOARD_SYSTEMIMAGE_PARTITION_SIZE := 2147483648
BOARD_SYSTEMIMAGE_EXTFS_INODE_COUNT := 16384
BOARD_CACHEIMAGE_PARTITION_SIZE := 444596224
BOARD_CACHEIMAGE_FILE_SYSTEM_TYPE := ext4
BOARD_USERDATAIMAGE_PARTITION_SIZE := 12890669056
BOARD_FLASH_BLOCK_SIZE := 131072
BOARD_ROOT_EXTRA_FOLDERS := protect_f protect_s persist custom metadata

BOARD_HAS_LARGE_FILESYSTEM := true
TARGET_USERIMAGES_USE_EXT4 := true

# Architecture
TARGET_ARCH := arm64
TARGET_ARCH_VARIANT := armv8-a
TARGET_CPU_ABI := arm64-v8a
TARGET_CPU_ABI2 :=
TARGET_CPU_VARIANT := cortex-a53
TARGET_2ND_ARCH := arm
TARGET_2ND_ARCH_VARIANT := armv8-a
TARGET_2ND_CPU_ABI := armeabi-v7a
TARGET_2ND_CPU_ABI2 := armeabi
TARGET_2ND_CPU_VARIANT := cortex-a53
TARGET_IS_64_BIT := true
TARGET_BOARD_SUFFIX := _64
TARGET_CPU_ABI_LIST := arm64-v8a,armeabi-v7a,armeabi
TARGET_CPU_ABI_LIST_32_BIT := armeabi-v7a,armeabi
TARGET_CPU_ABI_LIST_64_BIT := arm64-v8a
TARGET_SUPPORTS_32_BIT_APPS := true
TARGET_SUPPORTS_64_BIT_APPS := true
TARGET_CPU_CORTEX_A53 := true
TARGET_CPU_SMP := true

# Kernel
TARGET_KERNEL_ARCH := arm64
TARGET_KERNEL_HEADER_ARCH := arm64
BOARD_KERNEL_IMAGE_NAME := Image.gz-dtb
TARGET_KERNEL_CONFIG := P70_pie_defconfig
TARGET_KERNEL_SOURCE := kernel/lenovo/p70
TARGET_KERNEL_CLANG_COMPILE := false

BOARD_KERNEL_BASE := 0x40000000
BOARD_KERNEL_OFFSET := 0x00080000
BOARD_RAMDISK_OFFSET := 0x04000000
BOARD_TAGS_OFFSET := 0x0e000000
BOARD_KERNEL_PAGESIZE := 2048
BOARD_KERNEL_CMDLINE := bootopt=64S3,32N2,64N2 androidboot.hardware=mt6752 androidboot.selinux=permissive
BOARD_MKBOOTIMG_ARGS := --kernel_offset $(BOARD_KERNEL_OFFSET) --ramdisk_offset $(BOARD_RAMDISK_OFFSET) --tags_offset $(BOARD_TAGS_OFFSET)
BOARD_RAMDISK_USE_XZ := true
TARGET_HAS_EARLYSUSPEND := true

# Recovery / OTA assert
TARGET_OTA_ASSERT_DEVICE := p70,P70,P70-A,p70-a,pisety,aio_otfp
TARGET_USE_CUSTOM_LUN_FILE_PATH := "/sys/class/android_usb/android0/f_mass_storage/lun/file"
BOARD_HAS_NO_SELECT_BUTTON := true
BOARD_RECOVERY_SWIPE := true
BOARD_SUPPRESS_EMMC_WIPE := true
TARGET_RECOVERY_FSTAB := $(LOCAL_PATH)/rootdir/recovery.fstab

# Disable memcpy opt (for MTK audio blobs)
TARGET_CPU_MEMCPY_OPT_DISABLE := true

# MTK Hardware
USE_XML_AUDIO_POLICY_CONF := 1
BOARD_USES_MTK_HARDWARE := true
BOARD_USES_LEGACY_MTK_AV_BLOB := true
USE_CAMERA_STUB := true
BOARD_PROVIDES_LIBRIL := true
$(call soong_config_set_bool,ril,provides_libril,true)
ENABLE_VENDOR_RIL_SERVICE := true
BOARD_USE_SOFT_GATEKEEPER := true
TARGET_SPECIFIC_CAMERA_PARAMETER_LIBRARY := libcamera_parameters_mtk
BOARD_DISABLE_HW_ID_MATCH_CHECK := true
SUPPRESS_MTK_AUDIO_BLOB_ERR_MSG := true

# Display & Graphics
TARGET_SCREEN_WIDTH := 720
TARGET_SCREEN_HEIGHT := 1280
USE_OPENGL_RENDERER := true
TARGET_RUNNING_WITHOUT_SYNC_FRAMEWORK := true
NUM_FRAMEBUFFER_SURFACE_BUFFERS := 3
BOARD_CHARGER_SHOW_PERCENTAGE := true
BOARD_CHARGER_ENABLE_SUSPEND := true

# Fonts
EXTENDED_FONT_FOOTPRINT := true

# Bluetooth
BOARD_HAVE_BLUETOOTH := true
BOARD_BLUETOOTH_DOES_NOT_USE_RFKILL := true
BOARD_BLUETOOTH_BDROID_BUILDCFG_INCLUDE_DIR := $(LOCAL_PATH)/bluetooth

# GPS
BOARD_GPS_LIBRARIES := true
BOARD_CONNECTIVITY_MODULE := conn_soc
BOARD_MEDIATEK_USES_GPS := true

# WiFi
BOARD_WLAN_DEVICE := MediaTek
BOARD_CONNECTIVITY_VENDOR := MediaTek
WPA_SUPPLICANT_VERSION := VER_0_8_X
BOARD_HOSTAPD_DRIVER := NL80211
BOARD_HOSTAPD_PRIVATE_LIB := lib_driver_cmd_mt66xx
BOARD_WPA_SUPPLICANT_DRIVER := NL80211
BOARD_WPA_SUPPLICANT_PRIVATE_LIB := lib_driver_cmd_mt66xx
WIFI_DRIVER_FW_PATH_PARAM := "/dev/wmtWifi"
WIFI_DRIVER_FW_PATH_STA := "STA"
WIFI_DRIVER_FW_PATH_AP := "AP"
WIFI_DRIVER_FW_PATH_P2P := "P2P"
WIFI_DRIVER_STATE_CTRL_PARAM := "/dev/wmtWifi"
WIFI_DRIVER_STATE_ON := "1"
WIFI_DRIVER_STATE_OFF := "0"

# Headers & SEPolicy
TARGET_SPECIFIC_HEADER_PATH := $(LOCAL_PATH)/include
TARGET_NEEDS_PLATFORM_TEXT_RELOCATIONS := true
BOARD_SEPOLICY_DIRS += \
    device/lenovo/p70/sepolicy

# Non-Treble legacy vendor layout
MALLOC_LOW_MEMORY := true
PRODUCT_FULL_TREBLE_OVERRIDE := false
TARGET_USES_LEGACY_ADB_INTERFACE := true
OVERRIDE_TARGET_FLATTEN_APEX := true
DEVICE_MANIFEST_FILE := vendor/lenovo/p70/proprietary/vendor/manifest.xml
BUILD_BROKEN_ELF_PREBUILT_PRODUCT_COPY_FILES := true
BUILD_BROKEN_ENFORCE_SYSPROP_OWNER := true
BUILD_BROKEN_TREBLE_SYSPROP_NEVERALLOW := true

# Android 17 legacy HAL support (ION kernel driver + Gralloc 2.0 mapper)
$(call soong_config_set_bool,libion,legacy_impl,true)
$(call soong_config_set_bool,libui,legacy_gralloc,true)

# Keep /system within 2048 MB eMMC partition with uncompressed APEXes
DEXPREOPT_DISABLED_MODULES += \
    Settings \
    SystemUI \
    TrebuchetQuickStep \
    Camera2
WITH_DEXPREOPT_DEBUG_INFO := false
DONT_UNCOMPRESS_PRIV_APPS_DEXS := true

# Legacy non-A/B partition layout
AB_OTA_UPDATER := false

# Shims for Oreo/Pie blobs on Android 10
TARGET_LD_SHIM_LIBS := \
    /system/lib/libcam.utils.sensorlistener.so|libshim_sensor.so:\
    /system/lib64/libcam.utils.sensorlistener.so|libshim_sensor.so:\
    /system/lib/libcam_utils.so|libutilscallstack.so:\
    /system/lib/libcam_utils.so|libinput.so:\
    /system/lib/libcam_utils.so|libshim_camera.so:\
    /system/lib64/libcam_utils.so|libutilscallstack.so:\
    /system/lib64/libcam_utils.so|libinput.so:\
    /system/lib64/libcam_utils.so|libshim_camera.so:\
    /system/lib/libui_ext.so|libshim_gui.so:\
    /system/lib64/libui_ext.so|libshim_gui.so:\
    /system/lib/hw/hwcomposer.mt6752.so|libshim_gui.so:\
    /system/lib64/hw/hwcomposer.mt6752.so|libshim_gui.so:\
    /system/lib/libmmsdkservice.feature.so|libshim_gui.so:\
    /system/lib64/libmmsdkservice.feature.so|libshim_gui.so:\
    /system/lib/libcam.device1.so|libcam.client.so:\
    /system/lib/libcam.camadapter.so|libshim_camera.so:\
    /system/lib64/libcam.camadapter.so|libshim_camera.so:\
    /system/xbin/mnld|libshim_mnl.so:\
    /system/lib/hw/gralloc.mt6752.so|libutilscallstack.so:\
    /system/lib64/hw/gralloc.mt6752.so|libutilscallstack.so:\
    /system/vendor/lib/egl/libGLES_mali.so|libutilscallstack.so:\
    /system/vendor/lib64/egl/libGLES_mali.so|libutilscallstack.so:\
    /vendor/lib/egl/libGLES_mali.so|libutilscallstack.so:\
    /vendor/lib64/egl/libGLES_mali.so|libutilscallstack.so:\
    /system/bin/md_ctrl|libshim_logwrap.so:\
    /system/lib/libaudiocomponentengine.so|libutilscallstack.so:\
    /system/lib64/libaudiocomponentengine.so|libutilscallstack.so:\
    /system/lib/hw/audio.primary.mt6752.so|libaudioclient.so:\
    /system/lib/hw/audio.primary.mt6752.so|libshim_audio.so:\
    /system/lib64/hw/audio.primary.mt6752.so|libaudioclient.so:\
    /system/lib64/hw/audio.primary.mt6752.so|libshim_audio.so:\
    /system/lib/libmtkplayer.so|libaudioclient.so:\
    /system/lib64/libmtkplayer.so|libaudioclient.so:\
    /system/bin/mtk_agpsd|libshim_icu58.so
