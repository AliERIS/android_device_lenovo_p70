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

# Inherit from AOSP 64-bit support
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit.mk)

# Inherit from AOSP product configuration
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

# Enable early-boot insecure ADB for debugging on userdebug builds
WITH_ADB_INSECURE := true

# Inherit LineageOS mini phone configuration to fit 2048 MB /system partition
$(call inherit-product, vendor/lineage/config/common_mini_phone.mk)

# Call device specific makefile
$(call inherit-product, device/lenovo/p70/device.mk)

# Device identifiers
PRODUCT_NAME := lineage_p70
PRODUCT_DEVICE := p70
PRODUCT_BRAND := Lenovo
PRODUCT_MODEL := Lenovo P70-A
PRODUCT_MANUFACTURER := Lenovo
PRODUCT_RESTRICT_VENDOR_FILES := false

# Boot animation resolution (720p)
TARGET_BOOT_ANIMATION_RES := 720

# Disable APEX compression for Linux 3.10 dm-verity compatibility
PRODUCT_COMPRESSED_APEX := false

# Keep /system within 2048 MB eMMC partition by preopting only the ART boot image
WITH_DEXPREOPT_ART_BOOT_IMG_ONLY := true
