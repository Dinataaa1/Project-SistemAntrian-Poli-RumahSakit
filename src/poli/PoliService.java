package poli;

import model.Dokter;
import model.Pasien;

/**
 * Interface yang mendefinisikan layanan dasar sebuah poli.
 *
 * <p>Berisi method yang harus diimplementasikan oleh setiap kelas poli
 * (misalnya {@link PoliUmum}, {@link PoliGigi}, {@link PoliAnak}, {@link PoliPenyakitDalam}).
 * Dengan demikian, kode yang menggunakan poli dapat berinteraksi melalui
 * tipe {@code PoliService} tanpa bergantung pada implementasi spesifik.
 * </p>
 */
public interface PoliService {
    /**
     * Memanggil pasien terdepan untuk masuk ruangan.
     * Mengembalikan objek antrean yang dipanggil, atau null jika antrean kosong.
     */
    void panggilAntrian();

    /**
     * Melakukan pemeriksaan terhadap pasien yang sedang dipanggil.
     * Mengeluarkan pasien dari antrean.
     */
    void prosesPemeriksaan();

    /**
     * Mendaftarkan pasien baru ke antrean poli dan mengembalikan tiket antrean yang dibuat.
     *
     * @param pasien   pasien yang akan ditambahkan
     * @param keluhan  keluhan yang dirasakan pasien
     * @return objek {@link antrian.Antrian} yang baru dimasukkan ke antrean
     */
    antrian.Antrian tambahPasienKeAntrian(Pasien pasien, String keluhan);

    /**
     * Mengembalikan nama poli (misalnya "Poli Umum").
     */
    String getNamaPoli();

    /**
     * Mengembalikan dokter penanggung jawab poli.
     */
    Dokter getDokter();
}
