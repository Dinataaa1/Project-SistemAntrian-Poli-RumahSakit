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
import database.DatabaseConnection;
import model.Pasien;
import poli.Poli;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

    /** Constructor private Singleton */
    private RumahSakit() {
        this.namaRS = "RS Sehat Sentosa";
        this.pasienDAO = new PasienDAOImpl();
        this.dokterDAO = new DokterDAOImpl();
        this.poliDAO = new PoliDAOImpl();
        this.antrianDAO = new AntrianDAOImpl();
    }

    public static synchronized RumahSakit getInstance() {
        if (instance == null) {
            instance = new RumahSakit();
        }
        return instance;
    }

    /**
     * Memuat dan menginisialisasi seluruh data master dari SQLite:
     * 1. Memastikan inisialisasi tabel & seed database.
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
        Antrian tiketSah = antrianDAO.daftarAntrianBaru(pasien, idPoli, keluhan, tanggal);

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

    public List<Poli> getDaftarPoli() {
        return daftarPoli;
    }

    public Poli getPoliBerdasarkanNama(String namaPoli) {
        return mapPoliBerdasarkanNama.get(namaPoli);
    }

    public Poli getPoliBerdasarkanId(int idPoli) {
        return mapPoliBerdasarkanId.get(idPoli);
    }

    /**
     * Mendaftarkan sebuah poli secara manual ke rumah sakit (kompatibilitas skenario/demo).
     */
    public synchronized void tambahPoli(Poli poli) {
        if (poli != null && !daftarPoli.contains(poli)) {
            daftarPoli.add(poli);
            mapPoliBerdasarkanNama.put(poli.getNamaPoli(), poli);
            mapPoliBerdasarkanId.put(poli.getIdPoli(), poli);
        }
    }

    /**
     * Mendaftarkan pasien langsung ke poli in-memory (kompatibilitas skenario/demo).
     */
    public synchronized Antrian tambahPasienKeAntrian(Pasien pasien, Poli poli, String keluhan) {
        if (poli == null) {
            throw new IllegalArgumentException("Poli tujuan tidak boleh null!");
        }
        return poli.tambahPasienKeAntrian(pasien, keluhan);
    }

    /** Menampilkan antrean seluruh poli (monitoring terpusat). */
    public synchronized void tampilkanAntrian() {
        System.out.println("=== Antrian " + namaRS + " ===");
        for (Poli poli : daftarPoli) {
            poli.tampilkanAntrian();
        }
    }

    public String getNamaRS() {
        return namaRS;
    }

    public PasienDAO getPasienDAO() {
        return pasienDAO;
    }

    public DokterDAO getDokterDAO() {
        return dokterDAO;
    }

    public PoliDAO getPoliDAO() {
        return poliDAO;
    }

    public AntrianDAO getAntrianDAO() {
        return antrianDAO;
    }
}
