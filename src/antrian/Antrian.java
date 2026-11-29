package antrian;

import model.Pasien;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Tiket antrean: satu objek mewakili satu kunjungan pasien ke sebuah poli.
 * <p>
 * Class ini menggabungkan objek {@link Pasien} dengan data kunjungan
 * (nomor, keluhan, tanggal, status), sehingga data identitas pasien tidak ikut berubah
 * ketika pasien mendaftar ke poli lain.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.0
 */
public class Antrian {
    private int nomorAntrian;
    private Pasien pasien;
    private String keluhan;
    private LocalDate tanggal;
    private StatusAntrian status;

    /**
     * Membuat tiket antrean baru. Tanggal kunjungan diambil otomatis dari
     * tanggal sistem saat tiket dibuat dan status awal adalah MENUNGGU.
     *
     * @param nomorAntrian nomor urut antrean di poli tujuan
     * @param pasien       pasien pemilik tiket
     * @param keluhan      keluhan pasien pada kunjungan ini
     */
    public Antrian(int nomorAntrian, Pasien pasien, String keluhan) {
        this.nomorAntrian = nomorAntrian;
        this.pasien = pasien;
        this.keluhan = keluhan;
        this.tanggal = LocalDate.now();
        this.status = StatusAntrian.MENUNGGU;
    }

    /**
     * Membuat tiket antrean dengan status awal yang ditentukan.
     */
    public Antrian(int nomorAntrian, Pasien pasien, String keluhan, StatusAntrian status) {
        this.nomorAntrian = nomorAntrian;
        this.pasien = pasien;
        this.keluhan = keluhan;
        this.tanggal = LocalDate.now();
        this.status = status != null ? status : StatusAntrian.MENUNGGU;
    }

    /**
     * Mengambil nomor urut antrean.
     *
     * @return nomor urut antrean
     */
    public int getNomorAntrian() { return nomorAntrian; }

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
