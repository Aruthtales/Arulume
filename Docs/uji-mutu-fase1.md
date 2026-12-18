# Uji Mutu Fase 1 — Arulume

Lembar uji untuk menutup sisa Definition of Done Fase 1 (`PRD.md` bagian 22).
Rujukan kasus: PRD 18.3 (set uji foto #1–#13) dan 18.5 (TC-01–TC-12).
Hasil akhir dicatat di `fase_done.md`; centang di `TASKS.md` hanya setelah lulus di perangkat.

Audit statis terakhir: 18 Desember 2026, kode `main` `418a052`.
Perangkat uji utama: Redmi Note 8 (Android 11/API 30, Adreno 610) — hasil 31 Oktober 2026 di `fase_done.md`.

## Status kasus

| Kasus | Isi | Status | Bukti / sisa |
|---|---|---|---|
| TC-01 | Mode pesawat, UI + fitur lengkap | Belum diuji eksplisit | Struktur: proses foto/video tanpa jaringan; hanya cek pembaruan yang butuh internet |
| TC-02 | Foto #1 skala 2× | Lulus (31 Okt 2026) | 1000×1000 → 2000×2000 |
| TC-03 | Batal di ~50% | Belum | `cancelJob` terpasang di Editor; perilaku file sementara + kembali ke Editor belum dibuktikan di perangkat |
| TC-04 | PNG transparan, alpha utuh | Lulus (31 Okt 2026) | Foto #3, alpha sesuai bentuk asli |
| TC-05 | Orientasi EXIF | Lulus (31 Okt 2026) | Foto #4 tag 6 dan 8 diputar benar |
| TC-06 | Foto 12 MP skala 4×, batas output | Belum | Bukan dialog: Editor menampilkan peringatan inline "Foto dikecilkan dulu supaya hasil pas 2048 px"; perlu dibuktikan + rumusan TC disesuaikan |
| TC-07 | Mesin CPU/GPU di Pengaturan | Siap diuji (18 Des 2026) | Sakelar Mesin proses foto ditambah di Pengaturan (bawaan CPU, GPU/Vulkan pilihan); Editor dan batch mengikuti pilihan. Rumusan TC di PRD diperbarui |
| TC-08 | Penyimpanan hampir penuh → `E_STORAGE_FULL` | Siap diuji (18 Des 2026) | `RuangSimpan` memeriksa ruang kosong sebelum job foto/video dan sebelum simpan ke galeri; ENOSPC di tengah jalan juga dipetakan ke `E_STORAGE_FULL` |
| TC-09 | Putar layar saat proses | Belum | Manifest `configChanges` mencakup `orientation|screenSize|...`, jadi Activity tidak dibuat ulang; progres tetap perlu dibuktikan |
| TC-10 | 20 proses berturut-turut | Lulus (31 Okt 2026) | 20/20 selesai, proses sama, tanpa log crash |
| TC-11 | `aapt dump permissions` pada APK final | Rumusan diperbarui (18 Des 2026) | Sejak `v0.1.2` `INTERNET` ada khusus pembaruan (`Docs/AGENTS.md` aturan #1); TC sekarang memeriksa daftar izin persis yang diizinkan |
| TC-12 | Bagikan hasil | Belum diuji end-to-end | `shareResult` (ACTION_SEND + FileProvider) terpasang dan dipanggil dari layar Hasil/video |

Set uji foto 18.3: 11 dari 11 foto valid lulus, #10 (rusak) gagal terkode sesuai rancangan.
Belum ada berkas uji: **#6 HEIC** dan **#11 wajah**.

## Temuan audit statis (18 Desember 2026)

- `npm run typecheck` lulus.
- `npm run lint` semula ikut memindai hasil build Capacitor di
  `android/app/src/main/assets/public/`; folder build dan mockup Stitch sekarang
  masuk `globalIgnores` di `eslint.config.mjs` (18 Des 2026).
- 7 error + 2 peringatan react-hooks di `src/` dibereskan 18 Des 2026:
  pengaturan dibaca lewat `useSyncExternalStore`, id riwayat dari location
  tanpa setState di effect, dan keadaan sentuh pembanding jadi state.
- Kontras warna sudah diaudit (19 pasangan per mode ≥ 4,5:1, `design.md` 3.1).
  Target sentuh dan TalkBack belum diaudit.

## Rencana menjalankan sisa uji

Butuh HP terhubung ke laptop (USB debugging atau Wi-Fi debugging) supaya bisa
dijalankan dan dicatat lewat ADB; tanpa itu hanya audit statis yang bisa jalan.

1. **TC-01** mode pesawat: buka aplikasi, proses satu foto, simpan, bagikan.
   Catatan: mode pesawat memutus ADB Wi-Fi — pakai USB, atau jalankan manual lalu laporkan.
2. **TC-03** batal di tengah proses foto besar: pastikan tidak ada berkas hasil di galeri,
   tidak ada sisa file sementara, dan UI kembali ke Editor.
3. **TC-06** foto 12 MP skala 4×: peringatan batas tampil, hasil pas 2048 px sisi terpanjang.
4. **TC-09** putar layar + Home/layar mati saat proses: progres berlanjut, hasil selesai.
5. **TC-12** bagikan hasil foto: share sheet terbuka dengan berkas yang benar.
6. **#6 HEIC**: siapkan satu berkas HEIC asli (dari kamera HP lain/iPhone), proses 2×.
7. **#11 wajah**: satu foto wajah (punya pemilik, tidak di-commit), proses 2×, nilai visual.
8. **Proses dibunuh sistem**: `am kill` / Doze saat job foto berjalan, lalu buka lagi —
   job harus pulih atau gagal dengan pesan jelas, bukan menggantung.
9. **Android 13+/14+**: dialog `POST_NOTIFICATIONS` dan penegakan `foregroundServiceType`
   — butuh perangkat/emulator API 33 dan 34; Redmi Note 8 (API 30) tidak bisa membuktikan ini.
10. **Aksesibilitas dasar**: TalkBack menyusuri Beranda → Editor → Hasil, target sentuh ≥ 44 dp.

Keputusan pemilik 18 Desember 2026: temuan kode dibereskan dulu — sakelar
mesin CPU/GPU ditambah, deteksi ruang kosong dipasang, rumusan TC-06/07/11
di PRD diperbarui. Sisa uji tinggal pembuktian di perangkat.
