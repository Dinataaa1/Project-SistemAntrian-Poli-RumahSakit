package model;

import antrian.StatusAntrian;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Baris riwayat kunjungan; data medis dapat kosong untuk tiket dari sebelum Modul Medis. */
public final class RiwayatKunjungan {
    private final int idAntrian;
    private final int nomorAntrian;
    private final LocalDate tanggal;
    private final StatusAntrian status;
    private final String namaPoli;
    private final String keluhanPendaftaran;
    private final String namaDokter;
    private final LocalDateTime waktuPemeriksaan;
    private final String keluhanUtama;
    private final Integer sistolik;
    private final Integer diastolik;
    private final String diagnosis;
    private final String catatan;

    /**
     * Membuat baris ringkasan kunjungan pasien.
     *
     * @param idAntrian ID tiket antrean
     * @param nomorAntrian nomor antrean pada poli
     * @param tanggal tanggal kunjungan
     * @param status status terakhir tiket
     * @param namaPoli nama poli yang dikunjungi
     * @param keluhanPendaftaran keluhan saat pendaftaran
     * @param namaDokter nama dokter pemeriksa, jika tersedia
     * @param waktuPemeriksaan waktu pemeriksaan, null jika belum ada rekam medis
     * @param keluhanUtama keluhan saat pemeriksaan, jika tersedia
     * @param sistolik tekanan sistolik, jika tersedia
     * @param diastolik tekanan diastolik, jika tersedia
     * @param diagnosis diagnosis, jika tersedia
     * @param catatan catatan tambahan, jika tersedia
     */
    public RiwayatKunjungan(int idAntrian, int nomorAntrian, LocalDate tanggal, StatusAntrian status,
            String namaPoli, String keluhanPendaftaran, String namaDokter, LocalDateTime waktuPemeriksaan,
            String keluhanUtama, Integer sistolik, Integer diastolik, String diagnosis, String catatan) {
        this.idAntrian = idAntrian; this.nomorAntrian = nomorAntrian; this.tanggal = tanggal;
        this.status = status; this.namaPoli = namaPoli; this.keluhanPendaftaran = keluhanPendaftaran;
        this.namaDokter = namaDokter; this.waktuPemeriksaan = waktuPemeriksaan;
        this.keluhanUtama = keluhanUtama; this.sistolik = sistolik; this.diastolik = diastolik;
        this.diagnosis = diagnosis; this.catatan = catatan;
    }
    /**
     * Mengambil ID tiket antrean.
     * @return ID antrean
     */
    public int getIdAntrian() { return idAntrian; }
    /**
     * Mengambil nomor antrean.
     * @return nomor antrean
     */
    public int getNomorAntrian() { return nomorAntrian; }
    /**
     * Mengambil tanggal kunjungan.
     * @return tanggal kunjungan
     */
    public LocalDate getTanggal() { return tanggal; }
    /**
     * Mengambil status tiket.
     * @return status antrean
     */
    public StatusAntrian getStatus() { return status; }
    /**
     * Mengambil nama poli.
     * @return nama poli
     */
    public String getNamaPoli() { return namaPoli; }
    /**
     * Mengambil keluhan yang dicatat saat pendaftaran.
     * @return keluhan pendaftaran
     */
    public String getKeluhanPendaftaran() { return keluhanPendaftaran; }
    /**
     * Mengambil nama dokter pemeriksa.
     * @return nama dokter atau null
     */
    public String getNamaDokter() { return namaDokter; }
    /**
     * Mengambil waktu pemeriksaan.
     * @return waktu pemeriksaan atau null
     */
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    /**
     * Mengambil waktu kunjungan dalam format untuk tampilan.
     *
     * @return waktu pemeriksaan terformat, atau tanggal jika belum diperiksa
     */
    public String getWaktuTampilan() {
        return waktuPemeriksaan == null ? tanggal.toString()
                : waktuPemeriksaan.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    /**
     * Mengambil keluhan pendaftaran dengan label untuk tampilan.
     * @return teks keluhan
     */
    public String getKeluhanPendaftaranTampilan() { return "Keluhan saat daftar: " + keluhanPendaftaran; }
    /**
     * Mengambil nilai tekanan darah untuk tampilan.
     * @return tensi atau tanda belum tersedia
     */
    public String getTensiTampilan() { return sistolik == null ? "—" : sistolik + "/" + diastolik + " mmHg"; }
    /**
     * Mengambil catatan dengan tanda jika belum tersedia.
     * @return catatan tampilan
     */
    public String getCatatanTampilan() { return catatan == null ? "—" : catatan; }
    /**
     * Mengambil keluhan utama dengan tanda jika belum tersedia.
     * @return keluhan utama tampilan
     */
    public String getKeluhanUtamaTampilan() { return keluhanUtama == null ? "—" : keluhanUtama; }
    /**
     * Mengambil nama dokter dengan tanda jika belum tersedia.
     * @return nama dokter tampilan
     */
    public String getNamaDokterTampilan() { return namaDokter == null ? "—" : namaDokter; }
    /**
     * Memeriksa apakah kunjungan memiliki waktu pemeriksaan.
     * @return true jika rekam medis tersedia
     */
    public boolean memilikiRekamMedis() { return waktuPemeriksaan != null; }
    /**
     * Mengambil keluhan utama saat pemeriksaan.
     * @return keluhan utama atau null
     */
    public String getKeluhanUtama() { return keluhanUtama; }
    /**
     * Mengambil tekanan sistolik.
     * @return nilai sistolik atau null
     */
    public Integer getSistolik() { return sistolik; }
    /**
     * Mengambil tekanan diastolik.
     * @return nilai diastolik atau null
     */
    public Integer getDiastolik() { return diastolik; }
    /**
     * Mengambil diagnosis.
     * @return diagnosis atau null
     */
    public String getDiagnosis() { return diagnosis; }
    /**
     * Mengambil catatan tambahan.
     * @return catatan atau null
     */
    public String getCatatan() { return catatan; }
}
