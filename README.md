# Hidden Block

Mod **client-side** untuk **Minecraft Java Edition 26.3 (Fabric)** dengan pemeriksaan section bawah tanah tertutup, frustum section, dan pembatasan view cone opsional. Tidak menjamin kenaikan FPS: vanilla sudah melakukan visibility culling, dan mod ini menambahkan pemeriksaan CPU.

## Cara kerja

Sebelum draw group terrain dibuat (`LevelRenderer#extractSectionDrawGroups`), mod ini menyaring `visibleSections` dan membuang section yang:

1. **Di luar view cone** — arah pandangan pemain ± `viewConeDegrees / 2` (default `360°`, nonaktif). Nilai lebih kecil sengaja membatasi pandangan dan bisa menyembunyikan terrain yang masih terlihat pada FOV/aspect ratio tertentu.
2. **Di luar frustum kamera** (`strictFrustum`, default aktif).
3. **Section tertutup sepenuhnya** (`enclosedSectionCulling`, default aktif) — keenam section tetangga harus membuktikan bahwa seluruh batas yang menghadap target opaque, berdasarkan visibility graph mesh vanilla yang sudah di-compile/upload. Cave entrance atau satu lubang pun membuat batas tersebut tidak dianggap tertutup. Data yang hilang/belum di-compile selalu mempertahankan render. Ini bukan ray sampling dan tidak mengubah atau menghapus blok.

Section di dekat pemain (`nearProtectionRadius`, default 12 blok, diukur ke batas section) tidak dibuang. Heuristik okklusi lama dihapus: beberapa ray yang terhalang tidak membuktikan seluruh section tertutup, dan dapat menyebabkan terrain hilang. Field lama `occlusionCulling` dan `maxOcclusionDistance` diabaikan.

Pemeriksaan enclosure dibatasi `maxEnclosureChecksPerFrame` kandidat per pembuatan draw group (default 128; hingga 6 lookup mesh per kandidat). Saat budget habis, section tetap dirender. Hasil tidak di-cache antar pemanggilan; perubahan mengikuti mesh vanilla, bukan block state live yang mungkin belum tergambar. Mode spectator/kamera dalam blok solid tidak memakai enclosure culling. Fitur ini hanya menyembunyikan terrain section yang benar-benar tertutup, bukan semua gua yang terhalang bukit, dan tidak mencakup entity/block entity. Renderer pengganti seperti Sodium/VulkanMod belum diverifikasi.

Daftar `visibleSections` dikembalikan dengan urutan aslinya setelah draw group dibuat. Tidak ada perubahan pada world, blok, atau server — client-side saja.

**Upgrade:** config lama tetap dipakai. Ubah `viewConeDegrees` menjadi `360.0` untuk menonaktifkan pembatasan sudut lama. Build dan unit test tidak membuktikan kompatibilitas runtime, mixin, shader, atau renderer pihak ketiga; tetap perlu pengujian di game.

## Instalasi

1. Install **Fabric Loader 0.20.1+** untuk Minecraft **26.3** ([fabricmc.net](https://fabricmc.net/use/installer/)).
2. Install **Fabric API 0.170.0+26.3**.
3. Unduh artifact **hiddenblock-jar** dari build terbaru yang berhasil di tab **Actions**, ekstrak, lalu taruh `hiddenblock-1.1.0.jar` ke folder `mods`. Jangan pakai JAR `-sources`. Release lama `v1.0.0` tidak memiliki fitur ini.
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
  "enclosedSectionCulling": true,
  "maxEnclosureChecksPerFrame": 128,
  "viewConeDegrees": 360.0,
  "nearProtectionRadius": 12.0
}
```

- `enabled` — master switch (disimpan otomatis saat toggle).
- `strictFrustum` — culling tambahan di luar frustum kamera.
- `enclosedSectionCulling` — sembunyikan terrain section yang keenam batas luarnya terbukti opaque. Nilai default aktif juga berlaku pada config lama yang belum berisi field ini.
- `maxEnclosureChecksPerFrame` — batas kandidat per ekstraksi draw group (0–4096); `0` menonaktifkan pemeriksaan enclosure.
- `viewConeDegrees` — sudut pandang yang dirender (30–360).
- `nearProtectionRadius` — radius aman di sekitar kamera yang tidak pernah di-cull.

## Build

Membutuhkan **JDK 25** (tidak diuji di Android/HP):

```bash
./gradlew build
```

Hasil jar ada di `build/libs/`. Setiap push/PR menjalankan build, unit test matematika/budget, dan pemeriksaan metadata `VisGraph` vanilla (termasuk satu lubang pada setiap sisi) di GitHub Actions (Ubuntu + JDK 25). Test tidak meluncurkan game/window dan tidak menggantikan pengujian render di game.

---

## English summary

Hidden Block is a client-only mod for Minecraft Java 26.3 + Fabric. Version 1.1.0 adds bounded, conservative enclosed-section culling using all six neighboring compiled mesh boundaries; unknown/open boundaries keep terrain visible. It does not remove blocks, use sampled rays, hide every cave behind a hill, or cull entities/block entities. Near-camera terrain, spectators, and cameras inside solid blocks are protected. Results are rechecked against uploaded vanilla meshes, without stale cross-frame caches. Frustum culling remains enabled and view-cone clipping is optional (disabled by default); existing users should set `viewConeDegrees` to `360.0`. FPS gains and in-game/third-party renderer compatibility are not guaranteed. Toggle with `H` or `/hiddenblock`, and tune via `config/hiddenblock.json`.
