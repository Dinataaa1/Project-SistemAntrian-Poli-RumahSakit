package poli;

import antrian.Antrian;
import antrian.StatusAntrian;
import java.util.LinkedList;
import java.util.Queue;
import model.Dokter;
import model.Pasien;

/**
 * Class abstrak induk semua poliklinik (abstraksi dan pewarisan).
 * <p>
 * Menyimpan nama poli, dokter penanggung jawab, antrean pasien berstruktur {@link Queue} (FIFO)
 * untuk status MENUNGGU, serta menampung pasien yang sedang berstatus SEDANG_DIPERIKSA.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.5
 */
public abstract class Poli implements PoliService {
    /** ID poli di database; bernilai 0 untuk objek yang belum disimpan. */
    protected int idPoli; // ID database poli di SQLite
    /** Kode stabil poli, misalnya UMUM atau PENYAKIT_DALAM. */
    protected String kodePoli; // Kode unik stabil (UMUM, GIGI, ANAK, PENYAKIT_DALAM)
    /** Nama tampilan poli. */
    protected String namaPoli;
    /** Dokter penanggung jawab poli. */
    protected Dokter dokter;
    /** Tiket yang masih menunggu, diproses dengan urutan FIFO. */
    protected Queue<Antrian> daftarAntrian = new LinkedList<>();
    /** Tiket yang sudah dipanggil dan sedang diperiksa, jika ada. */
    protected Antrian pasienSedangDiperiksa = null;
    /** Nomor terakhir yang diberikan oleh antrean in-memory poli. */
    protected int nomorTerakhir = 0;

    /**
     * Membuat poli in-memory yang belum memiliki ID dan kode database.
     *
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     * @throws IllegalArgumentException jika nama poli kosong atau dokter null
     */
    public Poli(String namaPoli, Dokter dokter) {
        this(0, "", namaPoli, dokter);
    }

    /**
     * Membuat poli dengan identitas database.
     *
     * @param idPoli ID poli, atau 0 jika belum tersimpan
     * @param kodePoli kode stabil poli, dapat kosong untuk poli in-memory
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     * @throws IllegalArgumentException jika nama poli kosong atau dokter null
     */
    public Poli(int idPoli, String kodePoli, String namaPoli, Dokter dokter) {
        if (namaPoli == null || namaPoli.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama poli tidak boleh kosong!");
        }
        if (dokter == null) {
            throw new IllegalArgumentException("Dokter penanggung jawab poli tidak boleh null!");
        }
        this.idPoli = idPoli;
        this.kodePoli = kodePoli != null ? kodePoli.trim() : "";
        this.namaPoli = namaPoli.trim();
        this.dokter = dokter;
    }

    /**
     * Mengambil ID database poli.
     *
     * @return ID poli, atau 0 jika belum tersimpan
     */
    public int getIdPoli() {
        return idPoli;
    }

    /**
     * Mengatur ID database poli. ID yang sudah tersimpan tidak dapat diganti.
     *
     * @param idPoli ID poli
     * @throws IllegalStateException jika mencoba mengganti ID yang sudah ditetapkan
     */
    public void setIdPoli(int idPoli) {
        if (this.idPoli > 0 && this.idPoli != idPoli) {
            throw new IllegalStateException("ID poli tidak dapat diubah setelah tersimpan.");
        }
        this.idPoli = idPoli;
    }

    /**
     * Mengambil kode stabil poli.
     *
     * @return kode poli
     */
    public String getKodePoli() {
        return kodePoli;
    }

    /**
     * Mengatur kode poli. Kode yang sudah tersimpan tidak dapat diganti.
     *
     * @param kodePoli kode poli baru; null disimpan sebagai string kosong
     * @throws IllegalStateException jika mencoba mengganti kode poli yang sudah tersimpan
     */
    public void setKodePoli(String kodePoli) {
        String kodeBaru = kodePoli != null ? kodePoli.trim() : "";
        if (this.idPoli > 0 && !this.kodePoli.equals(kodeBaru)) {
            throw new IllegalStateException("Kode poli tidak dapat diubah setelah tersimpan.");
        }
        this.kodePoli = kodeBaru;
    }

    @Override
    public Antrian tambahPasienKeAntrian(Pasien pasien, String keluhan) {
        if (pasien == null) {
            throw new IllegalArgumentException("Pasien tidak boleh null!");
        }
        nomorTerakhir++;
        Antrian tiket = new Antrian(nomorTerakhir, pasien, keluhan);
        masukkanKeQueue(tiket);
        return tiket;
    }

    /**
     * Memasukkan tiket antrean berstatus MENUNGGU ke akhir Queue FIFO.
     *
     * @param tiket tiket antrean
     */
    /**
     * Memasukkan tiket antrean berstatus MENUNGGU ke akhir Queue FIFO.
     *
     * @param tiket tiket yang dimasukkan; null diabaikan
     */
    public void masukkanKeQueue(Antrian tiket) {
        if (tiket != null) {
            daftarAntrian.add(tiket);
            if (tiket.getNomorAntrian() > nomorTerakhir) {
                nomorTerakhir = tiket.getNomorAntrian();
            }
        }
    }

    /**
     * Menghapus tiket dari Queue (digunakan saat antrean berstatus MENUNGGU dibatalkan).
     *
     * @param idDatabase ID database antrean
     * @return true jika ditemukan dan dihapus
     */
    public boolean hapusDariQueue(int idDatabase) {
        return daftarAntrian.removeIf(a -> a.getIdDatabase() == idDatabase);
    }

    /**
     * Mengambil tiket yang sedang diperiksa.
     *
     * @return tiket aktif, atau null jika tidak ada pemeriksaan
     */
    public Antrian getPasienSedangDiperiksa() {
        return pasienSedangDiperiksa;
    }

    /**
     * Mengatur tiket yang sedang diperiksa.
     *
     * @param pasienSedangDiperiksa tiket aktif, atau null jika tidak ada
     */
    public void setPasienSedangDiperiksa(Antrian pasienSedangDiperiksa) {
        this.pasienSedangDiperiksa = pasienSedangDiperiksa;
    }

    /**
     * Mengambil nama tampilan poli.
     *
     * @return nama poli
     */
    public String getNamaPoli() {
        return namaPoli;
    }

    /**
     * Mengatur nama tampilan poli.
     *
     * @param namaPoli nama baru yang tidak null atau kosong
     * @throws IllegalArgumentException jika nama null atau kosong
     */
    public void setNamaPoli(String namaPoli) {
        if (namaPoli == null || namaPoli.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama poli tidak boleh kosong!");
        }
        this.namaPoli = namaPoli.trim();
    }

    /**
     * Mengambil dokter penanggung jawab poli.
     *
     * @return dokter penanggung jawab
     */
    public Dokter getDokter() {
        return dokter;
    }

    /**
     * Mengatur dokter penanggung jawab poli.
     *
     * @param dokter dokter baru yang tidak null
     * @throws IllegalArgumentException jika dokter null
     */
    public void setDokter(Dokter dokter) {
        if (dokter == null) {
            throw new IllegalArgumentException("Dokter penanggung jawab poli tidak boleh null!");
        }
        this.dokter = dokter;
    }

    /**
     * Mengambil antrean MENUNGGU yang digunakan langsung oleh objek poli.
     *
     * @return antrean FIFO yang dapat dimutasi
     */
    public Queue<Antrian> getDaftarAntrian() {
        return daftarAntrian;
    }

    /**
     * Melihat tiket paling depan tanpa menghapusnya dari antrean.
     *
     * @return tiket terdepan, atau null jika antrean kosong
     */
    public Antrian peekAntrian() {
        return daftarAntrian.peek();
    }

    /**
     * Mengambil dan menghapus tiket paling depan dari antrean.
     *
     * @return tiket terdepan, atau null jika antrean kosong
     */
    public Antrian pollAntrian() {
        return daftarAntrian.poll();
    }

    /**
     * Mengosongkan antrean, tiket yang sedang diperiksa, dan penghitung nomor in-memory.
     */
    public void bersihkanAntrian() {
        daftarAntrian.clear();
        pasienSedangDiperiksa = null;
        nomorTerakhir = 0;
    }

    /**
     * Menampilkan dokter dan tiket yang masih menunggu ke konsol.
     */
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

    @Override
    public abstract void panggilAntrian();

    @Override
    public abstract void prosesPemeriksaan();
}
