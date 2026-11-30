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

    public int getIdRekamMedis() { return idRekamMedis; }
    public int getIdAntrian() { return idAntrian; }
    public String getNipDokter() { return nipDokter; }
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    public String getKeluhanUtama() { return keluhanUtama; }
    public Integer getTekananSistolik() { return tekananSistolik; }
    public Integer getTekananDiastolik() { return tekananDiastolik; }
    public String getDiagnosis() { return diagnosis; }
    public String getCatatan() { return catatan; }
}
