package model;

import java.time.LocalDateTime;

/** Hasil pemeriksaan dokter yang tersimpan untuk satu tiket antrean. */
public final class RekamMedis {
    private final int idRekamMedis;
    private final int idAntrian;
    private final String nipDokter;
    private final LocalDateTime waktuPemeriksaan;
    private final String keluhanUtama;
    private final Integer tekananSistolik;
    private final Integer tekananDiastolik;
    private final String diagnosis;
    private final String catatan;

    /**
     * Membuat hasil pemeriksaan dokter untuk satu tiket antrean.
     *
     * @param idRekamMedis ID rekam medis, atau 0 sebelum disimpan
     * @param idAntrian ID tiket yang diperiksa
     * @param nipDokter NIP dokter pemeriksa
     * @param waktuPemeriksaan waktu pemeriksaan
     * @param keluhanUtama keluhan utama saat pemeriksaan
     * @param tekananSistolik tekanan sistolik; boleh null bersama tekanan diastolik
     * @param tekananDiastolik tekanan diastolik; boleh null bersama tekanan sistolik
     * @param diagnosis diagnosis hasil pemeriksaan
     * @param catatan catatan tambahan, boleh null atau kosong
     * @throws IllegalArgumentException jika tiket, dokter, waktu, keluhan, diagnosis,
     *         atau pasangan nilai tekanan tidak valid
     */
    public RekamMedis(int idRekamMedis, int idAntrian, String nipDokter, LocalDateTime waktuPemeriksaan,
                      String keluhanUtama, Integer tekananSistolik, Integer tekananDiastolik,
                      String diagnosis, String catatan) {
        if (idAntrian <= 0) throw new IllegalArgumentException("Tiket antrean tidak valid.");
        Dokter.validasiNip(nipDokter);
        if (waktuPemeriksaan == null) throw new IllegalArgumentException("Waktu pemeriksaan wajib tersedia.");
        this.keluhanUtama = wajib( keluhanUtama, "Keluhan utama");
        this.diagnosis = wajib(diagnosis, "Diagnosis");
        if ((tekananSistolik == null) != (tekananDiastolik == null)) {
            throw new IllegalArgumentException("Tensi sistolik dan diastolik harus diisi berpasangan.");
        }
        if (tekananSistolik != null && (tekananSistolik <= 0 || tekananDiastolik <= 0)) {
            throw new IllegalArgumentException("Nilai tensi harus berupa bilangan bulat positif.");
        }
        this.idRekamMedis = idRekamMedis;
        this.idAntrian = idAntrian;
        this.nipDokter = nipDokter.trim();
        this.waktuPemeriksaan = waktuPemeriksaan;
        this.tekananSistolik = tekananSistolik;
        this.tekananDiastolik = tekananDiastolik;
        this.catatan = catatan == null || catatan.trim().isEmpty() ? null : catatan.trim();
    }

    private static String wajib(String value, String label) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(label + " wajib diisi.");
        return value.trim();
    }

    /**
     * Mengambil ID rekam medis.
     * @return ID rekam medis
     */
    public int getIdRekamMedis() { return idRekamMedis; }
    /**
     * Mengambil ID tiket antrean yang diperiksa.
     * @return ID antrean
     */
    public int getIdAntrian() { return idAntrian; }
    /**
     * Mengambil NIP dokter pemeriksa.
     * @return NIP dokter
     */
    public String getNipDokter() { return nipDokter; }
    /**
     * Mengambil waktu pemeriksaan.
     * @return waktu pemeriksaan
     */
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    /**
     * Mengambil keluhan utama.
     * @return keluhan utama
     */
    public String getKeluhanUtama() { return keluhanUtama; }
    /**
     * Mengambil tekanan sistolik, jika diisi.
     * @return nilai sistolik atau null
     */
    public Integer getTekananSistolik() { return tekananSistolik; }
    /**
     * Mengambil tekanan diastolik, jika diisi.
     * @return nilai diastolik atau null
     */
    public Integer getTekananDiastolik() { return tekananDiastolik; }
    /**
     * Mengambil diagnosis pemeriksaan.
     * @return diagnosis
     */
    public String getDiagnosis() { return diagnosis; }
    /**
     * Mengambil catatan tambahan.
     * @return catatan atau null
     */
    public String getCatatan() { return catatan; }
}
