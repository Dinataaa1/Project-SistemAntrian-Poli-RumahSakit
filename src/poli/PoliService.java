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
     * Jika antrean kosong, implementasi tidak memanggil pasien.
     */
    void panggilAntrian();

    /**
     * Menyelesaikan pemeriksaan pasien aktif dan membersihkan state pasien yang sedang diperiksa.
     * Tiket sudah dikeluarkan dari antrean MENUNGGU saat pasien dipanggil.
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
     *
     * @return nama poli
     */
    String getNamaPoli();

    /**
     * Mengembalikan dokter penanggung jawab poli.
     *
     * @return dokter penanggung jawab
     */
    Dokter getDokter();
}
