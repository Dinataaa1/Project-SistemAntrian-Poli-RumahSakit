package poli;

import antrian.Antrian;
import antrian.StatusAntrian;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Queue;
import model.Dokter;
import model.Pasien;

/**
 * Class abstrak induk semua poliklinik (abstraksi dan pewarisan).
 * <p>
 * Menyimpan nama poli, dokter penanggung jawab, dan antrean pasien
 * berstruktur {@link Queue} (FIFO). Subclass wajib mengimplementasikan
 * {@link #panggilAntrian()} dan {@link #prosesPemeriksaan()} sesuai
 * kekhasan poli masing-masing (polimorfisme).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public abstract class Poli implements PoliService {
    /** Nama poli, misalnya "Poli Umum". */
    protected String namaPoli;
    /** Dokter penanggung jawab poli ini. */
    protected Dokter dokter;
    /** Antrean tiket pasien dengan urutan FIFO. */
    protected Queue<Antrian> daftarAntrian = new LinkedList<>();
    /** Nomor antrean terakhir yang sudah diberikan. */
    protected int nomorTerakhir = 0;

    /**
     * Membuat poli baru.
     *
     * @param namaPoli nama poli
     * @param dokter   dokter penanggung jawab
     */
    public Poli(String namaPoli, Dokter dokter) {
        if (namaPoli == null || namaPoli.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama poli tidak boleh kosong!");
        }
        if (dokter == null) {
            throw new IllegalArgumentException("Dokter penanggung jawab poli tidak boleh null!");
        }
        this.namaPoli = namaPoli.trim();
        this.dokter = dokter;
    }

    /**
     * Mendaftarkan pasien ke antrean poli. Nomor antrean naik otomatis dan
     * sebuah tiket {@link Antrian} dimasukkan ke akhir antrean.
     *
     * @param pasien  pasien yang mendaftar
     * @param keluhan keluhan pasien
     * @return objek {@link Antrian} yang dibuat dan disimpan ke antrean
     */
    @Override
    public Antrian tambahPasienKeAntrian(Pasien pasien, String keluhan) {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien tidak boleh null!");
        }
        nomorTerakhir++;
        Antrian tiket = new Antrian(nomorTerakhir, pasien, keluhan);
        daftarAntrian.add(tiket);
        return tiket;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public Dokter getDokter() {
        return dokter;
    }

    /**
     * Mengambil antrean pasien saat ini (unmodifiable view untuk keamanan data).
     *
     * @return Queue antrean pasien
     */
    public Queue<Antrian> getDaftarAntrian() {
        return daftarAntrian;
    }

    /**
     * Mengambil pasien yang sedang berada di depan antrean tanpa mengeluarkannya.
     *
     * @return Antrian terdepan, atau null jika kosong
     */
    public Antrian peekAntrian() {
        return daftarAntrian.peek();
    }

    /**
     * Mengambil dan mengeluarkan pasien terdepan dari antrean.
     *
     * @return Antrian yang dikeluarkan, atau null jika kosong
     */
    public Antrian pollAntrian() {
        return daftarAntrian.poll();
    }

    /** Mencetak dokter dan seluruh antrean yang masih menunggu di poli ini. */
    public void tampilkanAntrian() {
        System.out.println("[" + namaPoli + "] Dokter: " + dokter.getNamaDokter()
                + " (" + dokter.getSpesialis() + ") " + dokter.getNip());
        if (daftarAntrian.isEmpty()) {
            System.out.println("   (antrian kosong)");
        }
        for (Antrian a : daftarAntrian) {
            System.out.println("   No. " + a.getNomorAntrian() + " - " + a.getPasien().getNama() + " [" + a.getStatus().getLabel() + "]");
        }
    }

    /**
     * Memanggil pasien terdepan masuk ruangan dan menampilkan datanya.
     * Pasien tidak dihapus dari antrean (memakai {@code peek()}).
     */
    @Override
    public abstract void panggilAntrian();

    /**
     * Memeriksa pasien terdepan lalu mengeluarkannya dari antrean
     * (memakai {@code poll()}). Tidak melakukan apa-apa jika antrean kosong.
     */
    @Override
    public abstract void prosesPemeriksaan();
}
