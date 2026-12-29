# Hidden Block

Mod **client-side** untuk **Minecraft Java Edition 26.3 (Fabric)** dengan pemeriksaan frustum section dan pembatasan view cone opsional. Tidak menjamin kenaikan FPS: vanilla sudah melakukan frustum culling, dan mod ini menambahkan pemeriksaan CPU.

## Cara kerja

Sebelum draw group terrain dibuat (`LevelRenderer#extractSectionDrawGroups`), mod ini menyaring `visibleSections` dan membuang section yang:

1. **Di luar view cone** — arah pandangan pemain ± `viewConeDegrees / 2` (default `360°`, nonaktif). Nilai lebih kecil sengaja membatasi pandangan dan bisa menyembunyikan terrain yang masih terlihat pada FOV/aspect ratio tertentu.
2. **Di luar frustum kamera** (`strictFrustum`, default aktif).

Section di dekat pemain (`nearProtectionRadius`, default 12 blok, diukur ke batas section) tidak dibuang. Heuristik okklusi lama dihapus: beberapa ray yang terhalang tidak membuktikan seluruh section tertutup, dan dapat menyebabkan terrain hilang. Field lama `occlusionCulling` dan `maxOcclusionDistance` diabaikan.

Daftar `visibleSections` dikembalikan dengan urutan aslinya setelah draw group dibuat. Tidak ada perubahan pada world, blok, atau server — client-side saja.

**Upgrade:** config lama tetap dipakai. Ubah `viewConeDegrees` menjadi `360.0` untuk menonaktifkan pembatasan sudut lama. Build dan unit test tidak membuktikan kompatibilitas runtime, mixin, shader, atau renderer pihak ketiga; tetap perlu pengujian di game.

## Instalasi

1. Install **Fabric Loader 0.20.1+** untuk Minecraft **26.3** ([fabricmc.net](https://fabricmc.net/use/installer/)).
2. Install **Fabric API 0.170.0+26.3**.
3. Taruh `hiddenblock-1.0.0+26.3.jar` (dari [Releases](https://github.com/Novz1221/HiddenBlock/releases/tag/v1.0.0)) atau `hiddenblock.jar` (dari tab **Actions → Artifacts**) ke folder `mods`.
4. Jalankan game sekali agar file `config/hiddenblock.json` dibuat.

## Kontrol & perintah

| Aksi | Cara |
| --- | --- |
| Aktif / nonaktifkan | Tekan **`H`** (dapat diubah di *Controls → Misc*) |
| Cek status | `/hiddenblock` atau `/hb` |
| Aktifkan | `/hiddenblock on` |
| Nonaktifkan | `/hiddenblock off` |
| Toggle | `/hiddenblock toggle` |
| Muat ulang config | `/hiddenblock reload` |

Perintah ini adalah **client command** Fabric, jadi bekerja di singleplayer maupun multiplayer (hanya memengaruhi render di client Anda).

## Konfigurasi (`config/hiddenblock.json`)

```json
{
  "enabled": true,
  "strictFrustum": true,
  "viewConeDegrees": 360.0,
  "nearProtectionRadius": 12.0
}
```

- `enabled` — master switch (disimpan otomatis saat toggle).
- `strictFrustum` — culling tambahan di luar frustum kamera.
- `viewConeDegrees` — sudut pandang yang dirender (30–360).
- `nearProtectionRadius` — radius aman di sekitar kamera yang tidak pernah di-cull.

## Build

Membutuhkan **JDK 25** (tidak diuji di Android/HP):

```bash
./gradlew build
```

Hasil jar ada di `build/libs/`. Setiap push/PR menjalankan build dan unit test matematika visibility di GitHub Actions (Ubuntu + JDK 25). Unit test tidak menjalankan Minecraft.

---

## English summary

Hidden Block is a client-only section frustum culling mod for Minecraft Java 26.3 + Fabric, with optional view-cone clipping (disabled by default). Unsafe sampled-ray occlusion has been removed; old occlusion settings are ignored. Existing users should set `viewConeDegrees` to `360.0` to disable the old angle limit. The original section order is restored after draw-group extraction. Vanilla already performs frustum culling, so FPS improvement is not guaranteed. Build/unit-test success does not establish in-game or third-party renderer compatibility. Toggle with `H` or `/hiddenblock`, and tune via `config/hiddenblock.json`.
