package id.aruthtale.arulume

import android.content.Context
import android.os.StatFs
import java.io.IOException

/**
 * Pemeriksaan ruang kosong sebelum kerja berat (PRD TC-08, FR-26).
 *
 * Tujuannya gagal **di awal** dengan pesan yang jelas (`E_STORAGE_FULL`)
 * daripada berhenti di tengah proses dan meninggalkan berkas separuh.
 * Perkiraan kebutuhan sengaja longgar: hasil foto dibatasi 2048 px, jadi
 * satu hasil PNG paling besar belasan MB; video dihitung dari durasi ×
 * bitrate keluaran ditambah margin untuk segmen sementara.
 */
object RuangSimpan {

    /** Dilempar saat ruang kosong tidak cukup; dipetakan ke `E_STORAGE_FULL`. */
    class Penuh(pesan: String) : IOException(pesan)

    private const val MB = 1024L * 1024L

    /** Ruang kosong di volume yang memuat cache aplikasi, dalam byte. */
    fun tersedia(ctx: Context): Long = try {
        StatFs(ctx.cacheDir.path).availableBytes
    } catch (t: Throwable) {
        // Gagal membaca bukan alasan menolak pekerjaan; biarkan proses
        // berjalan dan kegagalan tulis ditangani di tempatnya.
        Long.MAX_VALUE
    }

    fun cukup(ctx: Context, butuhBytes: Long): Boolean =
        tersedia(ctx) >= butuhBytes

    /** Perkiraan kebutuhan job foto: pratinjau + hasil per foto + margin. */
    fun kebutuhanFoto(totalFoto: Int): Long =
        32 * MB + totalFoto.coerceAtLeast(1) * 20 * MB

    /**
     * Perkiraan kebutuhan job video. [bitrate] 0 berarti otomatis, jadi
     * dipakai patokan target: 720p ≈ 6 Mbps, 1080p ≈ 12 Mbps. Segmen
     * sementara dan berkas akhir hidup berdampingan, jadi dikali 1,5,
     * ditambah margin tetap.
     */
    fun kebutuhanVideo(durasiMs: Long, bitrate: Int, targetSisi: Int): Long {
        val bps = when {
            bitrate > 0 -> bitrate.toLong()
            targetSisi >= 1800 -> 12_000_000L
            else -> 6_000_000L
        }
        val perkiraanHasil = durasiMs.coerceAtLeast(0) / 1000 * bps / 8
        return perkiraanHasil * 3 / 2 + 64 * MB
    }

    /** Kebutuhan menyalin satu berkas hasil ke galeri. */
    fun kebutuhanSimpan(ukuranBerkas: Long): Long =
        ukuranBerkas.coerceAtLeast(0) + 8 * MB

    /** True bila kegagalan tulis ini disebabkan ruang habis (ENOSPC). */
    fun sebabRuangPenuh(t: Throwable): Boolean {
        var kini: Throwable? = t
        while (kini != null) {
            if (kini is Penuh) return true
            val pesan = kini.message.orEmpty()
            if (pesan.contains("No space left", ignoreCase = true) ||
                pesan.contains("ENOSPC", ignoreCase = true)
            ) {
                return true
            }
            kini = kini.cause
        }
        return false
    }
}
