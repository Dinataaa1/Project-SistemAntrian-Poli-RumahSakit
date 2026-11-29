package poli;

import antrian.Antrian;
import antrian.StatusAntrian;
import model.Dokter;

/**
 * Poli Penyakit Dalam (Spesialis Penyakit Dalam / Internist).
 * Subclass dari {@link Poli} (Inheritance & Polymorphism).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public class PoliPenyakitDalam extends Poli {

    public PoliPenyakitDalam(String namaPoli, Dokter dokter) {
        super(namaPoli, dokter);
    }

    /** {@inheritDoc} Pasien masuk ruang periksa dokter spesialis penyakit dalam. */
    @Override
    public void panggilAntrian() {
        Antrian a = daftarAntrian.peek();
        if (a == null) {
            System.out.println("[" + namaPoli + "] Tidak ada antrian.");
            return;
        }
        a.setStatus(StatusAntrian.SEDANG_DIPERIKSA);
        System.out.println("[" + namaPoli + "] Pasien masuk ruang dokter penyakit dalam");
        System.out.println("   Nomor antrian : " + a.getNomorAntrian());
        System.out.println("   Nama          : " + a.getPasien().getNama());
        System.out.println("   NIK           : " + a.getPasien().getNik());
        System.out.println("   Jenis kelamin : " + a.getPasien().getJenisKelamin());
        System.out.println("   Keluhan       : " + a.getKeluhan());
        System.out.println("   Status        : " + a.getStatus().getLabel());
        System.out.println("   Dokter        : " + dokter.getNamaDokter() + " (" + dokter.getSpesialis() + ") " + dokter.getNip());
        System.out.println("   Hari          : " + a.getHari());
    }

    /** {@inheritDoc} Pemeriksaan khas: anamnesis organ dalam, tensi, dan evaluasi lab. */
    @Override
    public void prosesPemeriksaan() {
        Antrian a = daftarAntrian.poll();
        if (a == null) return;
        a.setStatus(StatusAntrian.SELESAI);
        System.out.println("   -> " + dokter.getNamaDokter() + " memeriksa kondisi organ dalam dan lab pada " + a.getPasien().getNama() + " [Selesai]");
    }
}
