package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DTO riwayat lengkap hasil pemeriksaan dokter untuk ditampilkan per poliklinik maupun keseluruhan.
 * Menyimpan informasi kunjungan, identitas pasien, dokter pemeriksa, hasil medis, serta ringkasan resep.
 */
public final class RiwayatPemeriksaan {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final int idRekamMedis;
    private final int idAntrian;
    private final int idPoli;
    private final String namaPoli;
    private final int nomorAntrian;
    private final LocalDate tanggalKunjungan;
    private final LocalDateTime waktuPemeriksaan;
    private final String nikPasien;
    private final String namaPasien;
    private final String jenisKelamin;
    private final String nipDokter;
    private final String namaDokter;
    private final String keluhanPendaftaran;
    private final String keluhanUtama;
    private final Integer sistolik;
    private final Integer diastolik;
    private final String diagnosis;
    private final String catatan;
    private final int jumlahItemResep;
    private final Integer nomorFarmasi;
    private final String statusFarmasi;

    public RiwayatPemeriksaan(int idRekamMedis, int idAntrian, int idPoli, String namaPoli,
            int nomorAntrian, LocalDate tanggalKunjungan, LocalDateTime waktuPemeriksaan,
            String nikPasien, String namaPasien, String jenisKelamin,
            String nipDokter, String namaDokter, String keluhanPendaftaran, String keluhanUtama,
            Integer sistolik, Integer diastolik, String diagnosis, String catatan,
            int jumlahItemResep, Integer nomorFarmasi, String statusFarmasi) {
        this.idRekamMedis = idRekamMedis;
        this.idAntrian = idAntrian;
        this.idPoli = idPoli;
        this.namaPoli = namaPoli;
        this.nomorAntrian = nomorAntrian;
        this.tanggalKunjungan = tanggalKunjungan;
        this.waktuPemeriksaan = waktuPemeriksaan;
        this.nikPasien = nikPasien;
        this.namaPasien = namaPasien;
        this.jenisKelamin = jenisKelamin;
        this.nipDokter = nipDokter;
        this.namaDokter = namaDokter;
        this.keluhanPendaftaran = keluhanPendaftaran;
        this.keluhanUtama = keluhanUtama;
        this.sistolik = sistolik;
        this.diastolik = diastolik;
        this.diagnosis = diagnosis;
        this.catatan = catatan;
        this.jumlahItemResep = jumlahItemResep;
        this.nomorFarmasi = nomorFarmasi;
        this.statusFarmasi = statusFarmasi;
    }

    public int getIdRekamMedis() { return idRekamMedis; }
    public int getIdAntrian() { return idAntrian; }
    public int getIdPoli() { return idPoli; }
    public String getNamaPoli() { return namaPoli; }
    public int getNomorAntrian() { return nomorAntrian; }
    public LocalDate getTanggalKunjungan() { return tanggalKunjungan; }
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    public String getNikPasien() { return nikPasien; }
    public String getNamaPasien() { return namaPasien; }
    public String getJenisKelamin() { return jenisKelamin; }
    public String getNipDokter() { return nipDokter; }
    public String getNamaDokter() { return namaDokter; }
    public String getKeluhanPendaftaran() { return keluhanPendaftaran; }
    public String getKeluhanUtama() { return keluhanUtama; }
    public Integer getSistolik() { return sistolik; }
    public Integer getDiastolik() { return diastolik; }
    public String getDiagnosis() { return diagnosis; }
    public String getCatatan() { return catatan; }
    public int getJumlahItemResep() { return jumlahItemResep; }
    public Integer getNomorFarmasi() { return nomorFarmasi; }
    public String getStatusFarmasi() { return statusFarmasi; }

    public String getTanggalTampilan() {
        return tanggalKunjungan == null ? "—" : tanggalKunjungan.format(FORMAT_TANGGAL);
    }

    public String getWaktuTampilan() {
        return waktuPemeriksaan == null ? getTanggalTampilan() : waktuPemeriksaan.format(FORMAT_WAKTU);
    }

    public String getTensiTampilan() {
        return (sistolik == null || diastolik == null) ? "—" : sistolik + "/" + diastolik + " mmHg";
    }

    public String getCatatanTampilan() {
        return (catatan == null || catatan.isBlank()) ? "—" : catatan;
    }

    public String getRingkasanResep() {
        if (jumlahItemResep <= 0) {
            return "Tanpa resep";
        }
        String labelStatus = statusFarmasi == null ? "" : " (" + statusFarmasi.replace('_', ' ') + ")";
        return jumlahItemResep + " item obat" + labelStatus;
    }

    public String getKodeFarmasiTampilan() {
        if (nomorFarmasi == null) {
            return "—";
        }
        return String.format("F-%03d", nomorFarmasi);
    }
}
