package poli;

import antrian.Antrian;
import model.Dokter;

/**
 * Implementasi poli untuk layanan pemeriksaan umum.
 * Pengambilan tiket dan perubahan status mengikuti alur FIFO pada {@link Poli}.
 */
public class PoliUmum extends Poli {
    /**
     * Membuat poli umum in-memory.
     *
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     */
    public PoliUmum(String namaPoli, Dokter dokter) {
        super(namaPoli, dokter);
    }

    /**
     * Membuat poli umum dengan identitas database.
     *
     * @param idPoli ID poli
     * @param kodePoli kode stabil poli
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     */
    public PoliUmum(int idPoli, String kodePoli, String namaPoli, Dokter dokter) {
        super(idPoli, kodePoli, namaPoli, dokter);
    }

    @Override
    public void panggilAntrian() {
        if (pasienSedangDiperiksa != null) {
            System.out.println("[" + namaPoli + "] Masih ada pasien dalam pemeriksaan: " + pasienSedangDiperiksa.getPasien().getNama());
            return;
        }
        Antrian a = daftarAntrian.poll();
        if (a == null) {
            System.out.println("[" + namaPoli + "] Tidak ada antrian.");
            return;
        }
        a.setStatus(antrian.StatusAntrian.SEDANG_DIPERIKSA);
        pasienSedangDiperiksa = a;
        System.out.println("[" + namaPoli + "] Pasien masuk ruang dokter umum");
        System.out.println("   Nomor antrian : " + a.getNomorAntrian());
        System.out.println("   Nama          : " + a.getPasien().getNama());
        System.out.println("   Dokter        : " + dokter.getNamaDokter() + " (" + dokter.getSpesialis() + ")");
    }

    @Override
    public void prosesPemeriksaan() {
        if (pasienSedangDiperiksa == null) {
            System.out.println("[" + namaPoli + "] Tidak ada pasien yang sedang diperiksa.");
            return;
        }
        pasienSedangDiperiksa.setStatus(antrian.StatusAntrian.SELESAI);
        System.out.println("   -> " + dokter.getNamaDokter() + " menyelesaikan pemeriksaan umum pada " + pasienSedangDiperiksa.getPasien().getNama() + " [Selesai]");
        pasienSedangDiperiksa = null;
    }
}
