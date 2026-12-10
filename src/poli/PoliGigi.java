package poli;

import antrian.Antrian;
import model.Dokter;

/**
 * Implementasi poli untuk layanan pemeriksaan gigi dan mulut.
 * Pengambilan tiket dan perubahan status mengikuti alur FIFO pada {@link Poli}.
 */
public class PoliGigi extends Poli {
    /**
     * Membuat poli gigi in-memory.
     *
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     */
    public PoliGigi(String namaPoli, Dokter dokter) {
        super(namaPoli, dokter);
    }

    /**
     * Membuat poli gigi dengan identitas database.
     *
     * @param idPoli ID poli
     * @param kodePoli kode stabil poli
     * @param namaPoli nama tampilan poli
     * @param dokter dokter penanggung jawab
     */
    public PoliGigi(int idPoli, String kodePoli, String namaPoli, Dokter dokter) {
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
        System.out.println("[" + namaPoli + "] Pasien masuk ruang periksa gigi");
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
        System.out.println("   -> " + dokter.getNamaDokter() + " menyelesaikan pemeriksaan gigi pada " + pasienSedangDiperiksa.getPasien().getNama() + " [Selesai]");
        pasienSedangDiperiksa = null;
    }
}
