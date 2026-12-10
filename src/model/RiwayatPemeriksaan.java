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

    /**
     * Membuat DTO ringkasan pemeriksaan lengkap untuk tampilan riwayat.
     *
     * @param idRekamMedis ID rekam medis
     * @param idAntrian ID tiket antrean
     * @param idPoli ID poli
     * @param namaPoli nama poli
     * @param nomorAntrian nomor antrean poli
     * @param tanggalKunjungan tanggal kunjungan
     * @param waktuPemeriksaan waktu pemeriksaan
     * @param nikPasien NIK pasien
     * @param namaPasien nama pasien
     * @param jenisKelamin jenis kelamin pasien
     * @param nipDokter NIP dokter pemeriksa
     * @param namaDokter nama dokter pemeriksa
     * @param keluhanPendaftaran keluhan saat pendaftaran
     * @param keluhanUtama keluhan utama saat pemeriksaan
     * @param sistolik tekanan sistolik, jika tersedia
     * @param diastolik tekanan diastolik, jika tersedia
     * @param diagnosis diagnosis pemeriksaan
     * @param catatan catatan tambahan, jika tersedia
     * @param jumlahItemResep jumlah item pada resep
     * @param nomorFarmasi nomor antrean farmasi, jika ada
     * @param statusFarmasi status tiket farmasi, jika ada
     */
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

    /**
     * Mengambil ID rekam medis.
     * @return ID rekam medis
     */
    public int getIdRekamMedis() { return idRekamMedis; }
    /**
     * Mengambil ID antrean.
     * @return ID antrean
     */
    public int getIdAntrian() { return idAntrian; }
    /**
     * Mengambil ID poli.
     * @return ID poli
     */
    public int getIdPoli() { return idPoli; }
    /**
     * Mengambil nama poli.
     * @return nama poli
     */
    public String getNamaPoli() { return namaPoli; }
    /**
     * Mengambil nomor antrean poli.
     * @return nomor antrean
     */
    public int getNomorAntrian() { return nomorAntrian; }
    /**
     * Mengambil tanggal kunjungan.
     * @return tanggal kunjungan
     */
    public LocalDate getTanggalKunjungan() { return tanggalKunjungan; }
    /**
     * Mengambil waktu pemeriksaan.
     * @return waktu pemeriksaan atau null
     */
    public LocalDateTime getWaktuPemeriksaan() { return waktuPemeriksaan; }
    /**
     * Mengambil NIK pasien.
     * @return NIK pasien
     */
    public String getNikPasien() { return nikPasien; }
    /**
     * Mengambil nama pasien.
     * @return nama pasien
     */
    public String getNamaPasien() { return namaPasien; }
    /**
     * Mengambil jenis kelamin pasien.
     * @return label jenis kelamin
     */
    public String getJenisKelamin() { return jenisKelamin; }
    /**
     * Mengambil NIP dokter pemeriksa.
     * @return NIP dokter
     */
    public String getNipDokter() { return nipDokter; }
    /**
     * Mengambil nama dokter pemeriksa.
     * @return nama dokter
     */
    public String getNamaDokter() { return namaDokter; }
    /**
     * Mengambil keluhan saat pendaftaran.
     * @return keluhan pendaftaran
     */
    public String getKeluhanPendaftaran() { return keluhanPendaftaran; }
    /**
     * Mengambil keluhan utama saat pemeriksaan.
     * @return keluhan utama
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
     * Mengambil diagnosis pemeriksaan.
     * @return diagnosis
     */
    public String getDiagnosis() { return diagnosis; }
    /**
     * Mengambil catatan pemeriksaan.
     * @return catatan atau null
     */
    public String getCatatan() { return catatan; }
    /**
     * Mengambil jumlah item resep.
     * @return jumlah item
     */
    public int getJumlahItemResep() { return jumlahItemResep; }
    /**
     * Mengambil nomor antrean farmasi.
     * @return nomor tiket atau null
     */
    public Integer getNomorFarmasi() { return nomorFarmasi; }
    /**
     * Mengambil status tiket farmasi.
     * @return status atau null
     */
    public String getStatusFarmasi() { return statusFarmasi; }

    /**
     * Mengambil tanggal kunjungan dalam format dd-MM-yyyy.
     *
     * @return tanggal terformat atau tanda jika tanggal null
     */
    public String getTanggalTampilan() {
        return tanggalKunjungan == null ? "—" : tanggalKunjungan.format(FORMAT_TANGGAL);
    }

    /**
     * Mengambil waktu pemeriksaan untuk tampilan; tanggal kunjungan digunakan jika waktu null.
     *
     * @return waktu atau tanggal terformat
     */
    public String getWaktuTampilan() {
        return waktuPemeriksaan == null ? getTanggalTampilan() : waktuPemeriksaan.format(FORMAT_WAKTU);
    }

    /**
     * Mengambil tekanan darah dalam format tampilan.
     *
     * @return nilai sistolik/diastolik atau tanda jika tidak tersedia
     */
    public String getTensiTampilan() {
        return (sistolik == null || diastolik == null) ? "—" : sistolik + "/" + diastolik + " mmHg";
    }

    /**
     * Mengambil catatan untuk tampilan.
     *
     * @return catatan atau tanda jika kosong
     */
    public String getCatatanTampilan() {
        return (catatan == null || catatan.isBlank()) ? "—" : catatan;
    }

    /**
     * Membuat ringkasan jumlah item resep dan status farmasi.
     *
     * @return ringkasan resep atau "Tanpa resep"
     */
    public String getRingkasanResep() {
        if (jumlahItemResep <= 0) {
            return "Tanpa resep";
        }
        String labelStatus = statusFarmasi == null ? "" : " (" + statusFarmasi.replace('_', ' ') + ")";
        return jumlahItemResep + " item obat" + labelStatus;
    }

    /**
     * Mengambil kode tiket farmasi untuk tampilan.
     *
     * @return kode format F-xxx atau tanda jika tidak ada tiket
     */
    public String getKodeFarmasiTampilan() {
        if (nomorFarmasi == null) {
            return "—";
        }
        return String.format("F-%03d", nomorFarmasi);
    }
}
