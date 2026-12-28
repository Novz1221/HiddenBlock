# Hidden Block

Mod **client-side** untuk **Minecraft Java Edition 26.3 (Fabric)** yang menghilangkan render blok/chunk section yang tidak bisa dilihat pemain. Yang dirender hanya bagian dunia yang benar-benar terlihat, sehingga beban GPU & CPU render berkurang.

## Cara kerja

Sebelum draw group terrain dibuat (`LevelRenderer#extractSectionDrawGroups`), mod ini menyaring `visibleSections` dan membuang section yang:

1. **Di luar view cone** — arah pandangan pemain ± `viewConeDegrees / 2` (default `120°`; set `360` untuk menonaktifkan).
2. **Di luar frustum kamera** (`strictFrustum`, default aktif).
3. **Tertutup blok padat** (`occlusionCulling`, default aktif) — melakukan raycast dari kamera ke section dan memeriksa apakah seluruh jalur tertutup blok opaque (`canOcclude && isSolidRender`). Section di dekat pemain (`nearProtectionRadius`, default 12 blok) tidak pernah dibuang agar tidak muncul lubang saat kamera bergerak.

Daftar `visibleSections` dikembalikan lagi setelah draw group dibuat, sehingga logika pemuatan chunk vanilla tetap berjalan normal. Tidak ada perubahan pada world, blok, atau server — 100% client-side.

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
  "occlusionCulling": true,
  "strictFrustum": true,
  "viewConeDegrees": 120.0,
  "maxOcclusionDistance": 48.0,
  "nearProtectionRadius": 12.0
}
```

- `enabled` — master switch (disimpan otomatis saat toggle).
- `occlusionCulling` — sembunyikan section yang tertutup blok solid.
- `strictFrustum` — culling tambahan di luar frustum kamera.
- `viewConeDegrees` — sudut pandang yang dirender (30–360).
- `maxOcclusionDistance` — jarak maksimum (blok) untuk uji okklusi.
- `nearProtectionRadius` — radius aman di sekitar kamera yang tidak pernah di-cull.

## Build

Membutuhkan **JDK 25** (tidak diuji di Android/HP):

```bash
./gradlew build
```

Hasil jar ada di `build/libs/`. Setiap push/PR otomatis di-build di GitHub Actions (Ubuntu + JDK 25).

---

## English summary

Hidden Block is a client-only visibility culling mod for Minecraft Java 26.3 + Fabric. It skips rendering chunk sections outside your view cone, outside the camera frustum, or fully occluded behind opaque blocks, while preserving vanilla chunk-loading behavior. Toggle with `H` or `/hiddenblock`, and tune via `config/hiddenblock.json`.
