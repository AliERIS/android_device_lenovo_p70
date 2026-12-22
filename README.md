# LineageOS 20.0 (Android 13) Device Tree for Lenovo P70-A (`p70` / `pisety`)

MediaTek MT6752 (64-bit) cihaz ağacı.

## Özellikler ve Durum

- **Temel Sistem:** Android 13 (`TQ3A.230901.001` / LineageOS 20.0 `lineage_p70-userdebug`)
- **Çekirdek:** Linux 3.10.108 (`P70_pie_defconfig`, `HOSTLDFLAGS` düzeltmeli)
- **Çalışanlar:** Ekran/HWUI (Mali-T760, `FB_NO_YWRAP` + passthrough HWC2), Ses, Wi-Fi (AIDL `wpa_supplicant` + Android 13 netlink/BPF uyumluluğu), Bluetooth, Kamera (fotoğraf ve MPEG4/AAC video kaydı — `Camera2` + `libshim_sensor` + `libutils::Thread` düzeltmesi), Sensörler, ADB/MTP USB.
- **Notlar:**
  - `nvram`/`proinfo` bölümleri sağlam olan cihazlarda IMEI otomatik olarak okunur.
  - Linux 3.10 çekirdeği eBPF / `IFA_FLAGS` netlink özniteliği içermediğinden `frameworks/libs/net`, `packages/modules/Connectivity` ve `system/netd` için gereken geriye dönük uyumluluk yamaları [`patches/`](patches/) içinde yer alır.

## Derleme İçin Gereken Platform Yamaları

Kaynak ağacı yamaları [`patches/`](patches/) dizinindedir. `repo sync` sonrasında LineageOS kök dizininden şu komutla uygulanır:

```bash
./device/lenovo/p70/patches/apply.sh .
```

Yamaları geri almak için:

```bash
./device/lenovo/p70/patches/apply.sh . --revert
```

## Derleme Komutu

```bash
source build/envsetup.sh
breakfast p70
m bacon
```

## Credits

- **LineageOS Project** (Android 13 / `lineage-20.0` platformu)
- **ccsysadmin** (`android_kernel_lenovo_pisety` çekirdek kaynağı)
- MediaTek `MT6752` ve Lenovo P70 / K3-Note (`aio_otfp`) açık kaynak topluluğu katkıcıları
