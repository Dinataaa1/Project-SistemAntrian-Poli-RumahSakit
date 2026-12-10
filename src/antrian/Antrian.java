package antrian;

import model.Pasien;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Tiket antrean: satu objek mewakili satu kunjungan pasien ke sebuah poli.
 * <p>
 * Class ini menggabungkan objek {@link Pasien} dengan data kunjungan
 * (nomor, keluhan, tanggal, status, dan idDatabase), sehingga data identitas pasien
 * tidak ikut berubah ketika pasien mendaftar ke poli lain.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public class Antrian {
    private int idDatabase; // Primary Key tabel antrian di SQLite (0 jika belum tersimpan)
    private int idPoli; // Poli pemilik tiket (0 jika objek belum dikaitkan dengan database)
    private int nomorAntrian;
    private Pasien pasien;
    private String keluhan;
    private LocalDate tanggal;
    private StatusAntrian status;

    /**
     * Membuat tiket antrean baru in-memory (idDatabase default 0).
     *
     * @param nomorAntrian nomor urut antrean di poli tujuan
     * @param pasien       pasien pemilik tiket
     * @param keluhan      keluhan pasien pada kunjungan ini
     */
    public Antrian(int nomorAntrian, Pasien pasien, String keluhan) {
        this(0, nomorAntrian, pasien, keluhan, LocalDate.now(), StatusAntrian.MENUNGGU);
    }

    /**
     * Membuat tiket antrean dengan status awal yang ditentukan.
     *
     * @param nomorAntrian nomor urut antrean di poli tujuan
     * @param pasien       pasien pemilik tiket
     * @param keluhan      keluhan pasien pada kunjungan ini
     * @param status       status awal tiket antrean
     */
    public Antrian(int nomorAntrian, Pasien pasien, String keluhan, StatusAntrian status) {
        this(0, nomorAntrian, pasien, keluhan, LocalDate.now(), status);
    }

    /**
     * Membuat tiket antrean lengkap yang dipetakan dari database SQLite.
     *
     * @param idDatabase   Primary Key id_antrian dari SQLite
     * @param nomorAntrian nomor urut antrean
     * @param pasien       objek pasien
     * @param keluhan      keluhan pasien
     * @param tanggal      tanggal kunjungan
     * @param status       status antrean
     */
    public Antrian(int idDatabase, int nomorAntrian, Pasien pasien, String keluhan, LocalDate tanggal, StatusAntrian status) {
        this(idDatabase, 0, nomorAntrian, pasien, keluhan, tanggal, status);
    }

    /**
     * Membuat tiket lengkap yang juga membawa ID poli dari hasil query database.
     *
     * @param idDatabase   primary key tiket dari SQLite, atau 0 jika belum tersimpan
     * @param idPoli       ID poli tujuan, atau 0 jika belum dikaitkan dengan database
     * @param nomorAntrian nomor urut antrean
     * @param pasien       pasien pemilik tiket
     * @param keluhan      keluhan pasien pada kunjungan ini
     * @param tanggal      tanggal kunjungan; tanggal hari ini digunakan jika null
     * @param status       status tiket; MENUNGGU digunakan jika null
     */
    public Antrian(int idDatabase, int idPoli, int nomorAntrian, Pasien pasien, String keluhan,
                   LocalDate tanggal, StatusAntrian status) {
        this.idDatabase = idDatabase;
        this.idPoli = idPoli;
        this.nomorAntrian = nomorAntrian;
        this.pasien = pasien;
        this.keluhan = keluhan;
        this.tanggal = tanggal != null ? tanggal : LocalDate.now();
        this.status = status != null ? status : StatusAntrian.MENUNGGU;
    }

    /**
     * Mengambil primary key tiket pada database.
     *
     * @return ID database, atau 0 jika tiket belum tersimpan
     */
    public int getIdDatabase() {
        return idDatabase;
    }

    /**
     * Mengambil ID poli tujuan tiket.
     *
     * @return ID poli, atau 0 jika tiket belum dikaitkan dengan database
     */
    public int getIdPoli() { return idPoli; }

    /**
     * Mengatur primary key tiket setelah diperoleh dari database.
     *
     * @param idDatabase ID database tiket
     */
    public void setIdDatabase(int idDatabase) {
        this.idDatabase = idDatabase;
    }

    /**
     * Mengambil nomor urut antrean.
     *
     * @return nomor urut antrean
     */
    public int getNomorAntrian() { return nomorAntrian; }

    /**
     * Mengatur nomor urut antrean.
     *
     * @param nomorAntrian nomor urut baru
     */
    public void setNomorAntrian(int nomorAntrian) {
        this.nomorAntrian = nomorAntrian;
    }

    /**
     * Mengambil pasien pemilik tiket.
     *
     * @return pasien pemilik tiket
     */
    public Pasien getPasien() { return pasien; }

    /**
     * Mengambil keluhan pasien.
     *
     * @return keluhan pasien
     */
    public String getKeluhan() { return keluhan; }

    /**
     * Mengambil tanggal kunjungan.
     *
     * @return tanggal kunjungan
     */
    public LocalDate getTanggal() { return tanggal; }

    /**
     * Mengambil status antrean.
     *
     * @return status antrean
     */
    public StatusAntrian getStatus() { return status; }

    /**
     * Mengubah status antrean.
     *
     * @param status status antrean baru
     */
    public void setStatus(StatusAntrian status) { this.status = status; }

    /**
     * Menghitung nama hari dari tanggal kunjungan.
     *
     * @return nama hari dalam bahasa Indonesia, misalnya "Senin"
     */
    public String getHari() {
        return tanggal.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("id-ID"));
    }
}
