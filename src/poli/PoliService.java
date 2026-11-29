package poli;

import antrian.Antrian;
import model.Dokter;
import model.Pasien;

/**
 * Interface yang mendefinisikan layanan dasar sebuah poli.
 *
 * <p>Berisi method yang harus diimplementasikan oleh setiap kelas poli
 * (misalnya {@link PoliUmum}, {@link PoliGigi}, {@link PoliAnak}).
 * Dengan demikian, kode yang menggunakan poli dapat berinteraksi melalui
 * tipe {@code PoliService} tanpa bergantung pada implementasi spesifik.
 * </p>
 */
public interface PoliService {
    /**
     * Memanggil pasien terdepan untuk masuk ruangan.
     * Implementasi biasanya menampilkan data pasien di console atau UI.
     */
    void panggilAntrian();

    /**
     * Melakukan pemeriksaan terhadap pasien yang sedang dipanggil.
     * Implementasi biasanya mengeluarkan pasien dari antrean.
     */
    void prosesPemeriksaan();

    /**
     * Mendaftarkan pasien baru ke antrean poli.
     *
     * @param pasien   pasien yang akan ditambahkan
     * @param keluhan  keluhan yang dirasakan pasien
     */
    void tambahPasienKeAntrian(Pasien pasien, String keluhan);

    /**
     * Mengembalikan nama poli (misalnya "Poli Umum").
     */
    String getNamaPoli();

    /**
     * Mengembalikan dokter penanggung jawab poli.
     */
    Dokter getDokter();
}
