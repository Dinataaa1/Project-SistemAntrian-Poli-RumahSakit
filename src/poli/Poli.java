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
    protected int idPoli; // ID database poli di SQLite
    protected String kodePoli; // Kode unik stabil (UMUM, GIGI, ANAK, PENYAKIT_DALAM)
    protected String namaPoli;
    protected Dokter dokter;
    protected Queue<Antrian> daftarAntrian = new LinkedList<>();
    protected Antrian pasienSedangDiperiksa = null;
    protected int nomorTerakhir = 0;

    public Poli(String namaPoli, Dokter dokter) {
        this(0, "", namaPoli, dokter);
    }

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

    public int getIdPoli() {
        return idPoli;
    }

    public void setIdPoli(int idPoli) {
        if (this.idPoli > 0 && this.idPoli != idPoli) {
            throw new IllegalStateException("ID poli tidak dapat diubah setelah tersimpan.");
        }
        this.idPoli = idPoli;
    }

    public String getKodePoli() {
        return kodePoli;
    }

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

    public Antrian getPasienSedangDiperiksa() {
        return pasienSedangDiperiksa;
    }

    public void setPasienSedangDiperiksa(Antrian pasienSedangDiperiksa) {
        this.pasienSedangDiperiksa = pasienSedangDiperiksa;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public void setNamaPoli(String namaPoli) {
        if (namaPoli == null || namaPoli.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama poli tidak boleh kosong!");
        }
        this.namaPoli = namaPoli.trim();
    }

    public Dokter getDokter() {
        return dokter;
    }

    public void setDokter(Dokter dokter) {
        if (dokter == null) {
            throw new IllegalArgumentException("Dokter penanggung jawab poli tidak boleh null!");
        }
        this.dokter = dokter;
    }

    public Queue<Antrian> getDaftarAntrian() {
        return daftarAntrian;
    }

    public Antrian peekAntrian() {
        return daftarAntrian.peek();
    }

    public Antrian pollAntrian() {
        return daftarAntrian.poll();
    }

    public void bersihkanAntrian() {
        daftarAntrian.clear();
        pasienSedangDiperiksa = null;
        nomorTerakhir = 0;
    }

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
