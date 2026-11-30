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

    public RiwayatKunjungan(int idAntrian, int nomorAntrian, LocalDate tanggal, StatusAntrian status,
            String namaPoli, String keluhanPendaftaran, String namaDokter, LocalDateTime waktuPemeriksaan,
            String keluhanUtama, Integer sistolik, Integer diastolik, String diagnosis, String catatan) {
        this.idAntrian = idAntrian; this.nomorAntrian = nomorAntrian; this.tanggal = tanggal;
        this.status = status; this.namaPoli = namaPoli; this.keluhanPendaftaran = keluhanPendaftaran;
        this.namaDokter = namaDokter; this.waktuPemeriksaan = waktuPemeriksaan;
        this.keluhanUtama = keluhanUtama; this.sistolik = sistolik; this.diastolik = diastolik;
        this.diagnosis = diagnosis; this.catatan = catatan;
    }
    public int getIdAntrian() { return idAntrian; }
    public int getNomorAntrian() { return nomorAntrian; }
    public LocalDate getTanggal() { return tanggal; }
    public StatusAntrian getStatus() { return status; }
    public String getNamaPoli() { return namaPoli; }
    public String getKeluhanPendaftaran() { return keluhanPendaftaran; }
    public String getNamaDokter() { return namaDokter; }
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    public String getWaktuTampilan() {
        return waktuPemeriksaan == null ? tanggal.toString()
                : waktuPemeriksaan.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    public String getKeluhanPendaftaranTampilan() { return "Keluhan saat daftar: " + keluhanPendaftaran; }
    public String getTensiTampilan() { return sistolik == null ? "—" : sistolik + "/" + diastolik + " mmHg"; }
    public String getCatatanTampilan() { return catatan == null ? "—" : catatan; }
    public String getKeluhanUtamaTampilan() { return keluhanUtama == null ? "—" : keluhanUtama; }
    public String getNamaDokterTampilan() { return namaDokter == null ? "—" : namaDokter; }
    public boolean memilikiRekamMedis() { return waktuPemeriksaan != null; }
    public String getKeluhanUtama() { return keluhanUtama; }
    public Integer getSistolik() { return sistolik; }
    public Integer getDiastolik() { return diastolik; }
    public String getDiagnosis() { return diagnosis; }
    public String getCatatan() { return catatan; }
}
