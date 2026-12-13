# LineageOS 16.0 (Android 9) Device Tree for Lenovo P70-A (`p70` / `pisety`)

MediaTek MT6752 (64-bit) cihaz ağacı.

## Özellikler ve Durum

- **Temel Sistem:** Android 9 (`PQ3A.190801.002` / LineageOS 16.0 `lineage_p70-userdebug`)
- **Çekirdek:** Linux 3.10.108 (`P70_pie_defconfig`)
- **Çalışanlar:** Ekran/HWUI (Mali-T760), Ses, Wi-Fi, Bluetooth, Kamera (ön/arka önizleme ve çekim), GPS (`mtk_agpsd`), Sensörler (6/6), Mobil Şebeke / RIL (2G/3G), ADB/MTP USB.
- **Notlar:**
  - `nvram`/`proinfo` bölümleri sağlam olan cihazlarda IMEI otomatik olarak okunur.
  - Android 9, `/system/priv-app/` altındaki uygulamalar için `privapp-permissions` beyaz listesi zorunlu tuttuğundan TWRP çıkışında **TWRP App** sistem uygulaması olarak kurulmamalıdır.

## Derleme İçin Gereken Platform Yamaları

Kaynak ağacı yamaları [`patches/`](patches/) dizinindedir. `repo sync` sonrasında LineageOS kök dizininden şu komutla uygulanır:

```bash
./device/lenovo/p70/patches/apply.sh
```

Yamaları geri almak için:

```bash
./device/lenovo/p70/patches/apply.sh --revert
```

## Derleme Komutu

```bash
source build/envsetup.sh
breakfast p70
brunch p70
```

## Credits

- **LineageOS Project** (Android 9 / `lineage-16.0` platformu)
- **ccsysadmin** (`android_kernel_lenovo_pisety` çekirdek kaynağı)
- MediaTek `MT6752` ve Lenovo P70 / K3-Note (`aio_otfp`) açık kaynak topluluğu katkıcıları
