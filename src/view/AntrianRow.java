package view;

import antrian.Antrian;
import antrian.StatusAntrian;
import poli.Poli;

/**
 * Data Transfer Object (DTO) / Presenter untuk baris antrean pada TableView.
 * Menyajikan data dari objek {@link Antrian} dan {@link Poli} ke antarmuka pengguna
 * tanpa membuat salinan data pasien terpisah (Single Source of Truth).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public class AntrianRow {
    private final Antrian antrianRef;
    private final Poli poliRef;
    private final String poli;
    private final String kodeAntrian;

    /**
     * Membuat baris presentasi antrean dari objek Antrian dan Poli yang sesungguhnya.
     *
     * @param antrian referensi objek tiket antrean asli
     * @param namaPoli nama poli tujuan
     * @param poli referensi objek poli
     */
    public AntrianRow(Antrian antrian, String namaPoli, Poli poli) {
        if (antrian == null) {
            throw new IllegalArgumentException("Objek Antrian tidak boleh null!");
        }
        this.antrianRef = antrian;
        this.poliRef = poli;
        this.poli = namaPoli;
        this.kodeAntrian = formatKodeAntrian(namaPoli, antrian.getNomorAntrian());
    }

    /**
     * Overload constructor untuk kompatibilitas jika dipanggil dengan status.
     * Status diteruskan langsung ke objek Antrian inti.
     */
    public AntrianRow(Antrian antrian, String namaPoli, Poli poli, StatusAntrian status) {
        this(antrian, namaPoli, poli);
        if (status != null) {
            this.antrianRef.setStatus(status);
        }
    }

    /**
     * Menghasilkan kode antrean rumah sakit standar (AA-001, BB-001, CC-001, DD-001).
     */
    public static String formatKodeAntrian(String namaPoli, int no) {
        String prefix = "AA";
        if (namaPoli != null) {
            String lower = namaPoli.toLowerCase();
            if (lower.contains("umum")) {
                prefix = "AA";
            } else if (lower.contains("gigi")) {
                prefix = "BB";
            } else if (lower.contains("anak")) {
                prefix = "CC";
            } else if (lower.contains("dalam")) {
                prefix = "DD";
            }
        }
        return String.format("%s-%03d", prefix, no);
    }

    public int getNomor() {
        return antrianRef.getNomorAntrian();
    }

    public String getKodeAntrian() {
        return kodeAntrian;
    }

    public String getNik() {
        return antrianRef.getPasien().getNik();
    }

    public String getNama() {
        return antrianRef.getPasien().getNama();
    }

    public String getJenisKelamin() {
        return antrianRef.getPasien().getJenisKelamin();
    }

    public String getPoli() {
        return poli;
    }

    public String getKeluhan() {
        return antrianRef.getKeluhan();
    }

    /**
     * Mengambil teks label status untuk TableView dari objek Antrian inti.
     */
    public String getStatus() {
        return antrianRef.getStatus().getLabel();
    }

    /**
     * Mengambil enum StatusAntrian langsung dari objek Antrian inti.
     */
    public StatusAntrian getStatusEnum() {
        return antrianRef.getStatus();
    }

    /**
     * Mengubah status antrean langsung pada objek Antrian inti.
     *
     * @param status status antrean baru
     */
    public void setStatus(StatusAntrian status) {
        this.antrianRef.setStatus(status);
    }

    public Antrian getAntrianRef() {
        return antrianRef;
    }

    public Poli getPoliRef() {
        return poliRef;
    }
}
