package rumahsakit;

import antrian.Antrian;
import antrian.StatusAntrian;
import dao.AntrianDAO;
import dao.AntrianDAOImpl;
import dao.DokterDAO;
import dao.DokterDAOImpl;
import dao.PasienDAO;
import dao.PasienDAOImpl;
import dao.PoliDAO;
import dao.PoliDAOImpl;
import dao.RekamMedisDAO;
import dao.RekamMedisDAOImpl;
import database.DatabaseConnection;
import model.Pasien;
import model.RekamMedis;
import model.RiwayatKunjungan;
import model.RiwayatPemeriksaan;
import model.ResepItem;
import model.TiketFarmasi;
import model.Dokter;
import model.Gender;
import poli.Poli;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Service Facade dan Pusat Manajemen Rumah Sakit dengan Pola Singleton.
 * <p>
 * Bertanggung jawab menjadi jembatan penghubung antara alur bisnis antarmuka (Controller)
 * dengan lapisan persistensi data (DAO) dan domain model (Poli, Pasien, Antrian).
 * Mencegah ketergantungan SQL langsung pada Controller.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.5
 */
public class RumahSakit {
    private static RumahSakit instance;

    private String namaRS;
    private List<Poli> daftarPoli = new ArrayList<>();
    private Map<String, Poli> mapPoliBerdasarkanNama = new LinkedHashMap<>();
    private Map<Integer, Poli> mapPoliBerdasarkanId = new LinkedHashMap<>();

    // Dependensi Layer DAO
    private final PasienDAO pasienDAO;
    private final DokterDAO dokterDAO;
    private final PoliDAO poliDAO;
    private final AntrianDAO antrianDAO;
    private final RekamMedisDAO rekamMedisDAO;

    /** Membuat service singleton dan menginisialisasi implementasi DAO. */
    private RumahSakit() {
        this.namaRS = "RS Sehat Sentosa";
        this.pasienDAO = new PasienDAOImpl();
        this.dokterDAO = new DokterDAOImpl();
        this.poliDAO = new PoliDAOImpl();
        this.antrianDAO = new AntrianDAOImpl();
        this.rekamMedisDAO = new RekamMedisDAOImpl();
    }

    /**
     * Mengambil satu-satunya facade rumah sakit yang digunakan aplikasi.
     *
     * @return instance singleton RumahSakit
     */
    public static synchronized RumahSakit getInstance() {
        if (instance == null) {
            instance = new RumahSakit();
        }
        return instance;
    }

    /**
     * Memuat dan menginisialisasi seluruh data master dari SQLite:
     * 1. Memastikan inisialisasi tabel dan seed database.
     * 2. Memuat daftar Poli dan Dokter penanggung jawab dari database.
     *
     * @throws SQLException jika terjadi kesalahan akses data
     */
    public synchronized void inisialisasiSistem() throws SQLException {
        DatabaseConnection.inisialisasiDatabase();
        muatDaftarPoliDariDatabase();
    }

    /**
     * Mengambil daftar poli dari database dan memperbarui cache in-memory.
     *
     * @throws SQLException jika daftar poli atau dokter gagal dibaca
     */
    public synchronized void muatDaftarPoliDariDatabase() throws SQLException {
        daftarPoli.clear();
        mapPoliBerdasarkanNama.clear();
        mapPoliBerdasarkanId.clear();

        List<Poli> dariDb = poliDAO.ambilSemuaPoli();
        for (Poli p : dariDb) {
            daftarPoli.add(p);
            mapPoliBerdasarkanNama.put(p.getNamaPoli(), p);
            mapPoliBerdasarkanId.put(p.getIdPoli(), p);
        }
    }

    /**
     * Mencari pasien terdaftar berdasarkan NIK melalui lapisan DAO.
     *
     * @param nik NIK pasien
     * @return pasien jika ditemukan, atau null jika belum terdaftar
     * @throws IllegalArgumentException jika NIK tidak valid
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized Pasien cariPasienBerdasarkanNik(String nik) throws SQLException {
        Pasien.validasiNik(nik);
        return pasienDAO.cariBerdasarkanNik(nik.trim());
    }

    /**
     * Memulihkan seluruh antrean hari ini dari SQLite:
     * - Antrean MENUNGGU dipulihkan ke Queue poli secara FIFO (diurutkan nomor_antrian ASC).
     * - Antrean SEDANG_DIPERIKSA dipulihkan sebagai pasien aktif di poli (bukan ke Queue).
     * - Mengembalikan seluruh riwayat tiket hari ini untuk keperluan TableView GUI.
     *
     * @param tanggal tanggal hari ini (default LocalDate.now())
     * @return list seluruh tiket hari ini (MENUNGGU, SEDANG_DIPERIKSA, SELESAI, BATAL)
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<Antrian> pulihkanAntrianHariIni(LocalDate tanggal) throws SQLException {
        if (tanggal == null) tanggal = LocalDate.now();

        // Bersihkan state antrean lama di masing-masing poli
        for (Poli p : daftarPoli) {
            p.bersihkanAntrian();
        }

        // Ambil riwayat hari ini dari SQLite
        List<Antrian> riwayatHariIni = antrianDAO.ambilRiwayatBerdasarkanTanggal(tanggal);

        // Gunakan instance tiket yang sama untuk riwayat GUI dan state antrean service.
        for (Antrian tiket : riwayatHariIni) {
            Poli targetPoli = mapPoliBerdasarkanId.get(tiket.getIdPoli());
            if (targetPoli == null) {
                throw new SQLException("Poli untuk tiket " + tiket.getIdDatabase() + " tidak ditemukan.");
            }

            if (tiket.getStatus() == StatusAntrian.MENUNGGU) {
                targetPoli.masukkanKeQueue(tiket);
            } else if (tiket.getStatus() == StatusAntrian.SEDANG_DIPERIKSA) {
                if (targetPoli.getPasienSedangDiperiksa() != null) {
                    throw new SQLException("Lebih dari satu tiket sedang diperiksa di " + targetPoli.getNamaPoli() + ".");
                }
                targetPoli.setPasienSedangDiperiksa(tiket);
            }
        }

        return riwayatHariIni;
    }

    /**
     * Mendaftarkan pasien baru ke poli tertentu secara atomik:
     * Menyimpan ke database via DAO terlebih dahulu, lalu memasukkan objek ke Queue poli.
     *
     * @param pasien  objek pasien
     * @param idPoli  ID database poli
     * @param keluhan keluhan pasien
     * @param tanggal tanggal kunjungan
     * @return tiket {@link Antrian} yang sah dengan idDatabase dan nomor urut resmi
     * @throws SQLException jika validasi database menolak (misal duplicate NIK di hari sama)
     */
    public synchronized Antrian daftarkanPasien(Pasien pasien, int idPoli, String keluhan, LocalDate tanggal) throws SQLException {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien tidak boleh null!");
        }
        Pasien.validasiNik(pasien.getNik());
        Poli poli = mapPoliBerdasarkanId.get(idPoli);
        if (poli == null) {
            throw new IllegalArgumentException("Poli dengan ID " + idPoli + " tidak ditemukan!");
        }

        // 1. Simpan ke database via DAO secara atomik (Database-First)
        Antrian tiketSah;
        try {
            tiketSah = antrianDAO.daftarAntrianBaru(pasien, idPoli, keluhan, tanggal);
        } catch (SQLException e) {
            String detail = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
            if (detail.contains("idx_antrian_unik_harian")
                    || detail.contains("unique constraint failed: antrian.nik_pasien, antrian.id_poli, antrian.tanggal")) {
                throw new SQLException("Pasien sudah terdaftar pada poli ini untuk tanggal tersebut.", e);
            }
            throw e;
        }

        // 2. Masukkan ke Queue poli in-memory setelah transaksi database sukses
        poli.masukkanKeQueue(tiketSah);

        return tiketSah;
    }

    /**
     * Memanggil pasien berikutnya pada poli tertentu:
     * - Memastikan tidak ada pasien yang sedang berstatus SEDANG_DIPERIKSA pada poli tersebut.
     * - Mengambil pasien terdepan dari Queue poli.
     * - Memperbarui status di database menjadi SEDANG_DIPERIKSA.
     * - Mengubah state in-memory poli.
     *
     * @param idPoli ID database poli
     * @return objek {@link Antrian} yang dipanggil, atau null jika antrean kosong
     * @throws SQLException jika transaksi database gagal
     */
    public synchronized Antrian panggilPasienBerikutnya(int idPoli) throws SQLException {
        Poli poli = mapPoliBerdasarkanId.get(idPoli);
        if (poli == null) {
            throw new IllegalArgumentException("Poli tidak ditemukan!");
        }

        // Validasi aturan: tidak boleh panggil jika masih ada pasien yang sedang diperiksa
        if (poli.getPasienSedangDiperiksa() != null) {
            throw new IllegalStateException("Masih ada pasien dalam pemeriksaan (" 
                    + poli.getPasienSedangDiperiksa().getPasien().getNama() + "). Selesaikan terlebih dahulu!");
        }

        // Intip pasien terdepan di Queue (tanpa menghapus dulu)
        Antrian terdepan = poli.peekAntrian();
        if (terdepan == null) {
            return null; // Antrean kosong
        }

        // 1. Update database terlebih dahulu (Database-First)
        boolean dbUpdated = antrianDAO.updateStatus(terdepan.getIdDatabase(), StatusAntrian.MENUNGGU, StatusAntrian.SEDANG_DIPERIKSA);
        if (!dbUpdated) {
            throw new SQLException("Gagal memperbarui status antrean di database.");
        }

        // 2. Update state in-memory poli
        poli.pollAntrian(); // Keluarkan dari Queue menunggu
        terdepan.setStatus(StatusAntrian.SEDANG_DIPERIKSA);
        poli.setPasienSedangDiperiksa(terdepan);

        return terdepan;
    }

    /**
     * Menyelesaikan pemeriksaan pasien yang sedang aktif di poli tertentu:
     * - Memperbarui status di database menjadi SELESAI.
     * - Mengosongkan state pasienSedangDiperiksa di poli.
     *
     * @param idPoli ID database poli
     * @return objek {@link Antrian} yang telah selesai
     * @throws SQLException jika transaksi database gagal
     */
    public synchronized Antrian selesaikanPemeriksaan(int idPoli) throws SQLException {
        Poli poli = mapPoliBerdasarkanId.get(idPoli);
        if (poli == null) {
            throw new IllegalArgumentException("Poli tidak ditemukan!");
        }

        Antrian aktif = poli.getPasienSedangDiperiksa();
        if (aktif == null) {
            throw new IllegalStateException("Tidak ada pasien yang sedang dalam status diperiksa pada poli ini.");
        }

        // 1. Update database terlebih dahulu
        boolean dbUpdated = antrianDAO.updateStatus(aktif.getIdDatabase(), StatusAntrian.SEDANG_DIPERIKSA, StatusAntrian.SELESAI);
        if (!dbUpdated) {
            throw new SQLException("Gagal memperbarui status selesai di database.");
        }

        // 2. Update state in-memory
        aktif.setStatus(StatusAntrian.SELESAI);
        poli.setPasienSedangDiperiksa(null);

        return aktif;
    }

    /**
     * Menyimpan hasil pemeriksaan tanpa resep dan menyelesaikan tiket secara atomik.
     *
     * @param idPoli ID poli pemilik tiket
     * @param idAntrian ID tiket yang sedang diperiksa
     * @param nipDokter NIP dokter pemeriksa aktual
     * @param keluhanUtama keluhan utama saat pemeriksaan
     * @param sistolik tekanan sistolik, atau null jika tidak dicatat
     * @param diastolik tekanan diastolik, atau null jika tidak dicatat
     * @param diagnosis diagnosis pemeriksaan
     * @param catatan catatan tambahan, boleh null
     * @return rekam medis yang tersimpan
     * @throws IllegalArgumentException jika data atau dokter tidak valid
     * @throws IllegalStateException jika tiket bukan pasien aktif pada poli
     * @throws SQLException jika penyimpanan gagal
     */
    public synchronized RekamMedis simpanHasilPemeriksaan(int idPoli, int idAntrian, String nipDokter,
            String keluhanUtama, Integer sistolik, Integer diastolik, String diagnosis, String catatan)
            throws SQLException {
        return simpanHasilPemeriksaan(idPoli, idAntrian, nipDokter, keluhanUtama, sistolik, diastolik, diagnosis, catatan, List.of());
    }

    /**
     * Menyimpan hasil pemeriksaan dan resep, membuat antrean farmasi bila resep berisi item,
     * serta menyelesaikan tiket poli.
     *
     * @param idPoli ID poli pemilik tiket
     * @param idAntrian ID tiket yang sedang diperiksa
     * @param nipDokter NIP dokter pemeriksa aktual
     * @param keluhanUtama keluhan utama saat pemeriksaan
     * @param sistolik tekanan sistolik, atau null jika tidak dicatat
     * @param diastolik tekanan diastolik, atau null jika tidak dicatat
     * @param diagnosis diagnosis pemeriksaan
     * @param catatan catatan tambahan, boleh null
     * @param resep daftar item resep, tidak boleh null
     * @return rekam medis yang tersimpan
     * @throws IllegalArgumentException jika poli, tiket, dokter, atau item resep tidak valid
     * @throws IllegalStateException jika tiket bukan pasien aktif pada poli
     * @throws SQLException jika penyimpanan pemeriksaan, resep, atau tiket farmasi gagal
     */
    public synchronized RekamMedis simpanHasilPemeriksaan(int idPoli, int idAntrian, String nipDokter,
            String keluhanUtama, Integer sistolik, Integer diastolik, String diagnosis, String catatan,
            List<ResepItem> resep) throws SQLException {
        Poli poli = mapPoliBerdasarkanId.get(idPoli);
        if (poli == null) throw new IllegalArgumentException("Poli tidak ditemukan.");
        Antrian aktif = poli.getPasienSedangDiperiksa();
        if (aktif == null || aktif.getIdDatabase() != idAntrian || aktif.getIdPoli() != idPoli
                || aktif.getStatus() != StatusAntrian.SEDANG_DIPERIKSA) {
            throw new IllegalStateException("Tiket yang dipilih bukan pasien aktif pada poli ini.");
        }
        Dokter.validasiNip(nipDokter);
        Dokter dokter = dokterDAO.cariBerdasarkanNip(nipDokter.trim());
        if (dokter == null) throw new IllegalArgumentException("Dokter pemeriksa tidak ditemukan.");
        RekamMedis draft = new RekamMedis(0, idAntrian, dokter.getNip(), LocalDateTime.now(),
                keluhanUtama, sistolik, diastolik, diagnosis, catatan);
        if (resep == null) throw new IllegalArgumentException("Data resep tidak valid.");
        for (ResepItem item : resep) if (item == null) throw new IllegalArgumentException("Item resep tidak valid.");
        RekamMedis tersimpan = rekamMedisDAO.simpanDanSelesaikan(draft, idPoli, List.copyOf(resep));
        aktif.setStatus(StatusAntrian.SELESAI);
        poli.setPasienSedangDiperiksa(null);
        return tersimpan;
    }

    /**
     * Mengambil riwayat seluruh kunjungan pasien; tiket lama tanpa hasil medis tetap disertakan.
     *
     * @param nik NIK pasien
     * @return riwayat kunjungan dari yang terbaru
     * @throws IllegalArgumentException jika NIK tidak valid
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<RiwayatKunjungan> ambilRiwayatKunjunganPasien(String nik) throws SQLException {
        Pasien.validasiNik(nik);
        return rekamMedisDAO.ambilRiwayatPasien(nik.trim());
    }

    /**
     * Mengambil riwayat pemeriksaan dokter dengan filter poli dan tanggal opsional.
     *
     * @param idPoli ID poli, atau null untuk semua poli
     * @param tanggal tanggal kunjungan, atau null untuk semua tanggal
     * @return riwayat pemeriksaan yang sesuai filter
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<RiwayatPemeriksaan> ambilRiwayatPemeriksaan(Integer idPoli, LocalDate tanggal)
            throws SQLException {
        return rekamMedisDAO.ambilRiwayatPemeriksaan(idPoli, tanggal);
    }

    /**
     * Mengambil item resep untuk satu rekam medis.
     *
     * @param idRekamMedis ID rekam medis
     * @return item resep dalam urutan penyimpanan
     * @throws IllegalArgumentException jika ID tidak positif
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<ResepItem> ambilItemResepRekamMedis(int idRekamMedis) throws SQLException {
        if (idRekamMedis <= 0) {
            throw new IllegalArgumentException("ID rekam medis tidak valid.");
        }
        return rekamMedisDAO.ambilItemResepBerdasarkanRekamMedis(idRekamMedis);
    }

    /**
     * Mengambil antrean farmasi berdasarkan tanggal; null berarti tanggal hari ini.
     *
     * @param tanggal tanggal antrean, atau null untuk hari ini
     * @return tiket farmasi berurutan berdasarkan nomor
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<TiketFarmasi> ambilAntreanFarmasi(LocalDate tanggal) throws SQLException {
        return rekamMedisDAO.ambilAntreanFarmasi(tanggal == null ? LocalDate.now() : tanggal);
    }

    /**
     * Mengambil item resep untuk satu tiket farmasi.
     *
     * @param idTiket ID tiket farmasi
     * @return item resep dalam urutan penyimpanan
     * @throws IllegalArgumentException jika ID tidak positif
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<ResepItem> ambilItemResepFarmasi(int idTiket) throws SQLException {
        if (idTiket <= 0) throw new IllegalArgumentException("Tiket farmasi tidak valid.");
        return rekamMedisDAO.ambilItemResep(idTiket);
    }

    /**
     * Memajukan status tiket farmasi satu tahap dengan validasi urutan FIFO saat mulai diproses.
     *
     * @param idTiket ID tiket farmasi
     * @return status baru tiket
     * @throws IllegalArgumentException jika ID tidak positif
     * @throws SQLException jika tiket tidak ditemukan atau transisi/FIFO tidak valid
     */
    public synchronized String lanjutkanStatusFarmasi(int idTiket) throws SQLException {
        if (idTiket <= 0) throw new IllegalArgumentException("Tiket farmasi tidak valid.");
        return rekamMedisDAO.lanjutkanStatusFarmasi(idTiket);
    }

    /**
     * Membatalkan antrean pasien:
     * - Hanya tiket berstatus MENUNGGU yang boleh dibatalkan.
     * - Memperbarui status di database menjadi BATAL.
     * - Menghapus tiket dari Queue poli.
     *
     * @param idDatabase ID antrean
     * @param idPoli     ID poli
     * @param tiket      objek antrean
     * @return true jika berhasil dibatalkan
     * @throws SQLException jika transaksi database gagal
     */
    public synchronized boolean batalkanAntrian(int idDatabase, int idPoli, Antrian tiket) throws SQLException {
        if (tiket == null || tiket.getStatus() != StatusAntrian.MENUNGGU) {
            throw new IllegalStateException("Hanya antrean berstatus 'Menunggu' yang dapat dibatalkan!");
        }

        // 1. Update database terlebih dahulu
        boolean dbUpdated = antrianDAO.updateStatus(idDatabase, StatusAntrian.MENUNGGU, StatusAntrian.BATAL);
        if (!dbUpdated) {
            return false;
        }

        // 2. Update state in-memory
        tiket.setStatus(StatusAntrian.BATAL);
        Poli poli = mapPoliBerdasarkanId.get(idPoli);
        if (poli != null) {
            poli.hapusDariQueue(idDatabase);
        }

        return true;
    }

    // ===== Pengelolaan data master =====

    /**
     * Mengambil seluruh pasien dari database.
     *
     * @return daftar pasien
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<Pasien> ambilSemuaPasien() throws SQLException {
        return pasienDAO.ambilSemua();
    }

    /**
     * Mengambil seluruh dokter dari database.
     *
     * @return daftar dokter
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<Dokter> ambilSemuaDokter() throws SQLException {
        return dokterDAO.ambilSemua();
    }

    /**
     * Mengambil seluruh poli beserta dokter penanggung jawabnya dari database.
     *
     * @return daftar poli
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized List<Poli> ambilSemuaPoli() throws SQLException {
        return poliDAO.ambilSemuaPoli();
    }

    /**
     * Menambahkan pasien baru setelah memvalidasi identitas dan mencegah NIK duplikat.
     *
     * @param pasien data pasien yang akan disimpan
     * @throws IllegalArgumentException jika data tidak valid atau NIK sudah terdaftar
     * @throws SQLException jika penyimpanan gagal
     */
    public synchronized void tambahPasien(Pasien pasien) throws SQLException {
        validasiPasien(pasien);
        if (pasienDAO.cariBerdasarkanNik(pasien.getNik()) != null) {
            throw new IllegalArgumentException("NIK tersebut sudah terdaftar.");
        }
        try {
            pasienDAO.simpan(pasien);
        } catch (SQLException e) {
            throw konflikData(e, "NIK sudah digunakan pasien lain.");
        }
    }

    /**
     * Membuat dan menyimpan pasien baru dari nilai identitas.
     *
     * @param nik NIK pasien
     * @param nama nama pasien
     * @param gender jenis kelamin pasien
     * @throws IllegalArgumentException jika data tidak valid atau NIK sudah terdaftar
     * @throws SQLException jika penyimpanan gagal
     */
    public synchronized void tambahPasien(String nik, String nama, Gender gender) throws SQLException {
        Pasien.validasiNik(nik);
        tambahPasien(new Pasien(nik, nama, gender));
    }

    /**
     * Memperbarui nama dan jenis kelamin pasien tanpa mengubah NIK.
     *
     * @param nik NIK pasien yang akan diperbarui
     * @param nama nama baru pasien
     * @param gender jenis kelamin baru
     * @throws IllegalArgumentException jika data tidak valid
     * @throws IllegalStateException jika pasien tidak ditemukan atau gagal diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void ubahPasien(String nik, String nama, Gender gender) throws SQLException {
        Pasien.validasiNik(nik);
        Pasien pasien = new Pasien(nik, nama, gender);
        if (pasienDAO.cariBerdasarkanNik(nik) == null) {
            throw new IllegalStateException("Pasien tidak ditemukan.");
        }
        if (!pasienDAO.ubah(pasien)) {
            throw new IllegalStateException("Data pasien tidak berhasil diperbarui.");
        }
    }

    /**
     * Menghapus pasien yang belum memiliki riwayat antrean.
     *
     * @param nik NIK pasien
     * @throws IllegalArgumentException jika NIK tidak valid
     * @throws IllegalStateException jika pasien tidak ditemukan atau memiliki riwayat
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void hapusPasien(String nik) throws SQLException {
        Pasien.validasiNik(nik);
        if (pasienDAO.cariBerdasarkanNik(nik) == null) {
            throw new IllegalStateException("Pasien tidak ditemukan.");
        }
        if (pasienDAO.memilikiRiwayatAntrian(nik)) {
            throw new IllegalStateException("Pasien tidak dapat dihapus karena memiliki riwayat antrean.");
        }
        if (!pasienDAO.hapus(nik)) {
            throw new IllegalStateException("Pasien tidak dapat dihapus karena sudah memiliki riwayat antrean.");
        }
    }

    /**
     * Menambahkan dokter baru setelah memvalidasi data dan mencegah NIP duplikat.
     *
     * @param dokter data dokter
     * @throws IllegalArgumentException jika data tidak valid atau NIP sudah terdaftar
     * @throws SQLException jika penyimpanan gagal
     */
    public synchronized void tambahDokter(Dokter dokter) throws SQLException {
        validasiDokter(dokter);
        if (dokterDAO.cariBerdasarkanNip(dokter.getNip()) != null) {
            throw new IllegalArgumentException("NIP tersebut sudah terdaftar.");
        }
        try {
            dokterDAO.simpan(dokter);
        } catch (SQLException e) {
            throw konflikData(e, "NIP sudah digunakan dokter lain.");
        }
    }

    /**
     * Membuat dan menyimpan dokter baru dari nilai identitas.
     *
     * @param nama nama dokter beserta gelar
     * @param spesialisasi bidang spesialisasi
     * @param nip NIP dokter
     * @param gender jenis kelamin dokter
     * @throws IllegalArgumentException jika data tidak valid atau NIP sudah terdaftar
     * @throws SQLException jika penyimpanan gagal
     */
    public synchronized void tambahDokter(String nama, String spesialisasi, String nip, Gender gender) throws SQLException {
        Dokter.validasiNip(nip);
        validasiTeks(nama, "Nama dokter");
        validasiTeks(spesialisasi, "Spesialisasi");
        if (gender == null) throw new IllegalArgumentException("Jenis kelamin dokter wajib dipilih.");
        tambahDokter(new Dokter(nama, spesialisasi, nip, gender));
    }

    /**
     * Memperbarui nama, spesialisasi, dan jenis kelamin dokter tanpa mengubah NIP,
     * serta menyegarkan referensi dokter pada poli terkait.
     *
     * @param nip NIP dokter yang akan diperbarui
     * @param nama nama baru dokter
     * @param spesialisasi spesialisasi baru
     * @param gender jenis kelamin baru
     * @throws IllegalArgumentException jika data tidak valid
     * @throws IllegalStateException jika dokter tidak ditemukan atau gagal diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void ubahDokter(String nip, String nama, String spesialisasi, Gender gender) throws SQLException {
        Dokter.validasiNip(nip);
        Dokter dokter = new Dokter(nama, spesialisasi, nip, gender);
        if (dokterDAO.cariBerdasarkanNip(nip) == null) {
            throw new IllegalStateException("Dokter tidak ditemukan.");
        }
        if (!dokterDAO.ubah(dokter)) {
            throw new IllegalStateException("Data dokter tidak berhasil diperbarui.");
        }
        Dokter dokterTersimpan = dokterDAO.cariBerdasarkanNip(nip);
        for (Poli poli : daftarPoli) {
            if (poli.getDokter().getNip().equals(nip)) poli.setDokter(dokterTersimpan);
        }
    }

    /**
     * Menghapus dokter yang tidak sedang ditugaskan ke poli.
     *
     * @param nip NIP dokter
     * @throws IllegalArgumentException jika NIP tidak valid
     * @throws IllegalStateException jika dokter tidak ditemukan atau masih digunakan poli
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void hapusDokter(String nip) throws SQLException {
        Dokter.validasiNip(nip);
        if (dokterDAO.cariBerdasarkanNip(nip) == null) {
            throw new IllegalStateException("Dokter tidak ditemukan.");
        }
        if (dokterDAO.digunakanOlehPoli(nip)) {
            throw new IllegalStateException("Dokter tidak dapat dihapus karena masih ditugaskan pada poli.");
        }
        if (!dokterDAO.hapus(nip)) {
            throw new IllegalStateException("Dokter tidak dapat dihapus karena sedang digunakan oleh poli.");
        }
    }

    /**
     * Menambahkan poli dengan kode unik, nama tampilan, dan dokter penanggung jawab.
     *
     * @param kodePoli kode poli yang didukung sistem
     * @param namaPoli nama tampilan poli
     * @param nipDokter NIP dokter penanggung jawab
     * @throws IllegalArgumentException jika kode/nama duplikat atau data tidak valid
     * @throws SQLException jika penyimpanan atau pembacaan ulang gagal
     */
    public synchronized void tambahPoli(String kodePoli, String namaPoli, String nipDokter) throws SQLException {
        String kode = validasiKodePoli(kodePoli);
        String nama = validasiTeks(namaPoli, "Nama poli");
        Dokter dokter = validasiDokterPoli(nipDokter);
        if (poliDAO.ambilIdPoliBerdasarkanKode(kode) != -1) {
            throw new IllegalArgumentException("Kode poli tersebut sudah digunakan.");
        }
        if (poliDAO.ambilIdPoliBerdasarkanNama(nama) != -1) {
            throw new IllegalArgumentException("Nama poli tersebut sudah digunakan.");
        }
        try {
            poliDAO.simpan(kode, nama, dokter.getNip());
            Poli tersimpan = poliDAO.cariBerdasarkanKode(kode);
            if (tersimpan == null) throw new SQLException("Data poli tersimpan tetapi tidak dapat dibaca kembali.");
            masukkanCachePoli(tersimpan);
        } catch (SQLException e) {
            throw konflikData(e, "Kode atau nama poli sudah digunakan, atau dokter tidak lagi tersedia.");
        }
    }

    /**
     * Memperbarui nama dan dokter penanggung jawab poli. Kode poli tidak dapat diubah.
     *
     * @param idPoli ID poli yang akan diperbarui
     * @param namaPoli nama tampilan baru
     * @param nipDokter NIP dokter penanggung jawab baru
     * @throws IllegalArgumentException jika nama atau dokter tidak valid
     * @throws IllegalStateException jika poli tidak ditemukan, memiliki riwayat yang melarang
     *         perubahan nama, atau gagal diperbarui
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void ubahPoli(int idPoli, String namaPoli, String nipDokter) throws SQLException {
        String nama = validasiTeks(namaPoli, "Nama poli");
        Dokter dokter = validasiDokterPoli(nipDokter);
        Poli poliLama = poliDAO.cariBerdasarkanId(idPoli);
        if (poliLama == null) throw new IllegalStateException("Poli tidak ditemukan.");

        int idNamaTerpakai = poliDAO.ambilIdPoliBerdasarkanNama(nama);
        if (idNamaTerpakai != -1 && idNamaTerpakai != idPoli) {
            throw new IllegalArgumentException("Nama poli tersebut sudah digunakan.");
        }
        if (!poliLama.getNamaPoli().equals(nama) && poliDAO.memilikiRiwayatAntrian(idPoli)) {
            throw new IllegalStateException("Nama poli tidak dapat diubah karena poli memiliki riwayat antrean.");
        }
        try {
            if (!poliDAO.ubah(idPoli, nama, dokter.getNip())) {
                throw new IllegalStateException("Data poli tidak berhasil diperbarui.");
            }
            Poli tersimpan = poliDAO.cariBerdasarkanId(idPoli);
            perbaruiCachePoli(tersimpan);
        } catch (SQLException e) {
            throw konflikData(e, "Nama poli sudah digunakan atau dokter tidak lagi tersedia.");
        }
    }

    /**
     * Menghapus poli yang tidak memiliki riwayat atau antrean aktif.
     *
     * @param idPoli ID poli
     * @throws IllegalStateException jika poli tidak ditemukan, memiliki riwayat/antrean,
     *         atau gagal dihapus
     * @throws SQLException jika terjadi kesalahan database
     */
    public synchronized void hapusPoli(int idPoli) throws SQLException {
        Poli poli = poliDAO.cariBerdasarkanId(idPoli);
        if (poli == null) throw new IllegalStateException("Poli tidak ditemukan.");
        if (poliDAO.memilikiRiwayatAntrian(idPoli)) {
            throw new IllegalStateException("Poli tidak dapat dihapus karena memiliki riwayat antrean.");
        }
        Poli poliCache = mapPoliBerdasarkanId.get(idPoli);
        if (poliDAO.memilikiAntrianAktif(idPoli)
                || (poliCache != null && (poliCache.getPasienSedangDiperiksa() != null
                || !poliCache.getDaftarAntrian().isEmpty()))) {
            throw new IllegalStateException("Poli tidak dapat dihapus karena masih memiliki antrean aktif.");
        }
        if (!poliDAO.hapus(idPoli)) {
            throw new IllegalStateException("Poli tidak dapat dihapus karena memiliki riwayat antrean.");
        }
        hapusDariCachePoli(idPoli);
    }

    private static void validasiPasien(Pasien pasien) {
        if (pasien == null) throw new IllegalArgumentException("Data pasien wajib diisi.");
        Pasien.validasiNik(pasien.getNik());
        validasiTeks(pasien.getNama(), "Nama pasien");
        if (pasien.getGender() == null) throw new IllegalArgumentException("Jenis kelamin pasien wajib dipilih.");
    }

    private static void validasiDokter(Dokter dokter) {
        if (dokter == null) throw new IllegalArgumentException("Data dokter wajib diisi.");
        Dokter.validasiNip(dokter.getNip());
        validasiTeks(dokter.getNamaDokter(), "Nama dokter");
        validasiTeks(dokter.getSpesialis(), "Spesialisasi");
        if (dokter.getGender() == null) throw new IllegalArgumentException("Jenis kelamin dokter wajib dipilih.");
    }

    private Dokter validasiDokterPoli(String nip) throws SQLException {
        Dokter.validasiNip(nip);
        Dokter dokter = dokterDAO.cariBerdasarkanNip(nip.trim());
        if (dokter == null) throw new IllegalArgumentException("Dokter penanggung jawab tidak ditemukan.");
        return dokter;
    }

    private static String validasiKodePoli(String kodePoli) {
        if (kodePoli == null) throw new IllegalArgumentException("Kode poli wajib dipilih.");
        String kode = kodePoli.trim().toUpperCase(Locale.ROOT);
        if (!List.of("UMUM", "GIGI", "ANAK", "PENYAKIT_DALAM").contains(kode)) {
            throw new IllegalArgumentException("Kode poli harus UMUM, GIGI, ANAK, atau PENYAKIT_DALAM.");
        }
        return kode;
    }

    private static String validasiTeks(String nilai, String namaBidang) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new IllegalArgumentException(namaBidang + " wajib diisi.");
        }
        return nilai.trim();
    }

    private static SQLException konflikData(SQLException e, String pesan) {
        String detail = e.getMessage() != null ? e.getMessage().toLowerCase(Locale.ROOT) : "";
        if (detail.contains("unique constraint") || detail.contains("primary key")) {
            return new SQLException(pesan, e);
        }
        if (detail.contains("foreign key constraint")) {
            return new SQLException("Relasi data tidak valid atau masih digunakan oleh data lain.", e);
        }
        return e;
    }

    private void masukkanCachePoli(Poli poli) {
        daftarPoli.add(poli);
        mapPoliBerdasarkanNama.put(poli.getNamaPoli(), poli);
        mapPoliBerdasarkanId.put(poli.getIdPoli(), poli);
    }

    private void perbaruiCachePoli(Poli poliTersimpan) {
        Poli poliAktif = mapPoliBerdasarkanId.get(poliTersimpan.getIdPoli());
        if (poliAktif == null) {
            masukkanCachePoli(poliTersimpan);
            return;
        }
        mapPoliBerdasarkanNama.remove(poliAktif.getNamaPoli());
        poliAktif.setNamaPoli(poliTersimpan.getNamaPoli());
        poliAktif.setDokter(poliTersimpan.getDokter());
        mapPoliBerdasarkanNama.put(poliAktif.getNamaPoli(), poliAktif);
    }

    private void hapusDariCachePoli(int idPoli) {
        Poli dihapus = mapPoliBerdasarkanId.remove(idPoli);
        if (dihapus != null) {
            mapPoliBerdasarkanNama.remove(dihapus.getNamaPoli());
            daftarPoli.remove(dihapus);
        }
    }

    /**
     * Mengambil daftar poli yang sedang tersimpan pada cache service.
     *
     * @return daftar poli in-memory yang digunakan facade
     */
    public List<Poli> getDaftarPoli() {
        return daftarPoli;
    }

    /**
     * Mencari poli pada cache berdasarkan nama tampilan.
     *
     * @param namaPoli nama poli
     * @return poli jika ditemukan, atau null
     */
    public Poli getPoliBerdasarkanNama(String namaPoli) {
        return mapPoliBerdasarkanNama.get(namaPoli);
    }

    /**
     * Mencari poli pada cache berdasarkan ID database.
     *
     * @param idPoli ID poli
     * @return poli jika ditemukan, atau null
     */
    public Poli getPoliBerdasarkanId(int idPoli) {
        return mapPoliBerdasarkanId.get(idPoli);
    }

    /**
     * Mendaftarkan poli langsung ke cache in-memory untuk kompatibilitas skenario/demo;
     * metode ini tidak menyimpan poli ke database.
     *
     * @param poli objek poli yang akan dimasukkan; null diabaikan
     */
    public synchronized void tambahPoli(Poli poli) {
        if (poli != null && !daftarPoli.contains(poli)) {
            daftarPoli.add(poli);
            mapPoliBerdasarkanNama.put(poli.getNamaPoli(), poli);
            mapPoliBerdasarkanId.put(poli.getIdPoli(), poli);
        }
    }

    /**
     * Mendaftarkan pasien langsung ke antrean poli in-memory untuk skenario/demo;
     * metode ini tidak menyimpan tiket melalui DAO.
     *
     * @param pasien pasien yang didaftarkan
     * @param poli poli tujuan
     * @param keluhan keluhan pasien
     * @return tiket antrean yang dibuat
     * @throws IllegalArgumentException jika poli null atau pasien tidak valid
     */
    public synchronized Antrian tambahPasienKeAntrian(Pasien pasien, Poli poli, String keluhan) {
        if (poli == null) {
            throw new IllegalArgumentException("Poli tujuan tidak boleh null!");
        }
        return poli.tambahPasienKeAntrian(pasien, keluhan);
    }

    /**
     * Menampilkan antrean seluruh poli yang ada pada cache in-memory ke konsol.
     */
    public synchronized void tampilkanAntrian() {
        System.out.println("=== Antrian " + namaRS + " ===");
        for (Poli poli : daftarPoli) {
            poli.tampilkanAntrian();
        }
    }

    /**
     * Mengambil nama rumah sakit.
     *
     * @return nama rumah sakit
     */
    public String getNamaRS() {
        return namaRS;
    }

    /**
     * Mengambil DAO pasien yang digunakan facade.
     *
     * @return implementasi kontrak akses data pasien
     */
    public PasienDAO getPasienDAO() {
        return pasienDAO;
    }

    /**
     * Mengambil DAO dokter yang digunakan facade.
     *
     * @return implementasi kontrak akses data dokter
     */
    public DokterDAO getDokterDAO() {
        return dokterDAO;
    }

    /**
     * Mengambil DAO poli yang digunakan facade.
     *
     * @return implementasi kontrak akses data poli
     */
    public PoliDAO getPoliDAO() {
        return poliDAO;
    }

    /**
     * Mengambil DAO antrean yang digunakan facade.
     *
     * @return implementasi kontrak akses data antrean
     */
    public AntrianDAO getAntrianDAO() {
        return antrianDAO;
    }
}
