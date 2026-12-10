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
     *
     * @param antrian tiket antrean yang ditampilkan
     * @param namaPoli nama poli tujuan
     * @param poli referensi objek poli
     * @param status status baru yang diterapkan jika tidak null
     */
    public AntrianRow(Antrian antrian, String namaPoli, Poli poli, StatusAntrian status) {
        this(antrian, namaPoli, poli);
        if (status != null) {
            this.antrianRef.setStatus(status);
        }
    }

    /**
     * Menghasilkan kode antrean dengan prefix poli (AA untuk umum, BB untuk gigi,
     * CC untuk anak, dan DD untuk penyakit dalam). Nama poli yang tidak dikenali
     * menggunakan prefix AA.
     *
     * @param namaPoli nama poli yang menentukan prefix
     * @param no nomor urut antrean
     * @return kode antrean dengan nomor minimal tiga digit, misalnya AA-001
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

    /**
     * Mengambil nomor urut tiket.
     *
     * @return nomor antrean
     */
    public int getNomor() {
        return antrianRef.getNomorAntrian();
    }

    /**
     * Mengambil kode antrean yang sudah diformat untuk ditampilkan.
     *
     * @return kode antrean
     */
    public String getKodeAntrian() {
        return kodeAntrian;
    }

    /**
     * Mengambil NIK pasien pemilik tiket.
     *
     * @return NIK pasien
     */
    public String getNik() {
        return antrianRef.getPasien().getNik();
    }

    /**
     * Mengambil nama pasien pemilik tiket.
     *
     * @return nama pasien
     */
    public String getNama() {
        return antrianRef.getPasien().getNama();
    }

    /**
     * Mengambil jenis kelamin pasien dalam bentuk teks.
     *
     * @return label jenis kelamin
     */
    public String getJenisKelamin() {
        return antrianRef.getPasien().getJenisKelamin();
    }

    /**
     * Mengambil nama poli tujuan.
     *
     * @return nama poli
     */
    public String getPoli() {
        return poli;
    }

    /**
     * Mengambil keluhan yang tercatat pada tiket.
     *
     * @return keluhan pasien
     */
    public String getKeluhan() {
        return antrianRef.getKeluhan();
    }

    /**
     * Mengambil teks label status untuk TableView dari objek Antrian inti.
     *
     * @return label status antrean
     */
    public String getStatus() {
        return antrianRef.getStatus().getLabel();
    }

    /**
     * Mengambil enum StatusAntrian langsung dari objek Antrian inti.
     *
     * @return status antrean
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

    /**
     * Mengambil tiket antrean yang menjadi sumber data baris ini.
     *
     * @return objek antrean asli
     */
    public Antrian getAntrianRef() {
        return antrianRef;
    }

    /**
     * Mengambil objek poli yang menjadi referensi baris ini.
     *
     * @return objek poli, atau null jika tidak diberikan saat pembuatan
     */
    public Poli getPoliRef() {
        return poliRef;
    }
}
