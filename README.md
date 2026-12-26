# LineageOS 22.2 (Android 15) Device Tree for Lenovo P70-A (`p70` / `pisety`)

MediaTek MT6752 (64-bit) cihaz ağacı.

## Özellikler ve Durum

- **Temel Sistem:** Android 15 QPR2 (`BP1A.250505.005` / LineageOS 22.2 `lineage_p70-bp1a-userdebug`, `ro.adb.secure=1`)
- **Çekirdek:** Linux 3.10.108 (`P70_pie_defconfig`)
- **Çalışanlar:** Ekran/HWUI (Mali-T760, `FB_NO_YWRAP` + passthrough HWC2), Ses (`48000 Hz` mixer/record), Wi-Fi (AIDL `wpa_supplicant` + Linux 3.10 netlink/BPF/DnsResolver uyumluluğu), Bluetooth, Kamera (2 cihaz, fotoğraf ve video — `Camera2`/`Aperture`, `libshim_camera`, `libshim_sensor`), Sensörler (6 donanım + AOSP sanal sensörler), Konum (GNSS), Modem/RIL (`ccci_mdinit`/`ccci_fsd`/`gsm0710muxd`/`rild`, `IRadio 1.0..1.3` + `UiccSlot`), Pil/ZRAM (`512 MB`), ADB/MTP USB.
- **Notlar:**
  - `nvram` servisi hazır olmadan (`service.nvram_init=Ready`) `ccci_fsd`/`ccci_mdinit` başlatılmaması için `init.modem.rc` ve `init.mt6752.rc` sıralaması düzenlenmiştir; `/system/bin/md_ctrl` için `libshim_logwrap.so` eklenmiştir.
  - Android 15 platformunun Linux 3.10.108 çekirdeği ve legacy MTK RIL/HWC/Audio/Camera1 ikilileriyle çalışabilmesi için gereken tüm kaynak yamaları [`patches/`](patches/) içindedir.

## Derleme İçin Gereken Platform Yamaları

Kaynak ağacı yamaları [`patches/`](patches/) dizinindedir. `repo sync` sonrasında LineageOS kök dizininden şu komutla uygulanır:

```bash
./device/lenovo/p70/patches/apply.sh .
```

Yamaları geri almak için:

```bash
./device/lenovo/p70/patches/apply.sh . --reverse
```

## Derleme Komutu

```bash
source build/envsetup.sh
breakfast p70
m bacon
```

## Credits

- **LineageOS Project** (Android 15 QPR2 / `lineage-22.2` platformu)
- **ccsysadmin** (`android_kernel_lenovo_pisety` çekirdek kaynağı)
- MediaTek `MT6752` ve Lenovo P70 / K3-Note (`aio_otfp`) açık kaynak topluluğu katkıcıları
