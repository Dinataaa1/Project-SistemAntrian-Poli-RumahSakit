import model.Dokter;
import model.Gender;
import model.Pasien;
import poli.Poli;
import poli.PoliAnak;
import poli.PoliGigi;
import poli.PoliPenyakitDalam;
import poli.PoliUmum;
import rumahsakit.RumahSakit;
import view.App;

/**
 * Program utama: Titik masuk aplikasi Sistem Antrian Poliklinik Rumah Sakit.
 * Meluncurkan antarmuka grafis (JavaFX UI) yang terintegrasi dengan logika rumah sakit.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 1.0
 */
public class Main {
    /** Membuat objek Main (tidak dipakai; program dimulai dari main). */
    public Main() { }

    /**
     * Titik masuk program.
     * Meluncurkan UI JavaFX secara default (atau mode CLI jika argumen "--cli" diberikan).
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        if (args != null && args.length > 0 && args[0].equalsIgnoreCase("--cli")) {
            runCliDemo();
            return;
        }

        // Luncurkan antarmuka JavaFX
        App.main(args);
    }

    /**
     * Menjalankan demonstrasi berbasis teks konsol (CLI) asli.
     */
    public static void runCliDemo() {
        RumahSakit rs = RumahSakit.getInstance();

        // Dokter dan Pasien dibuat terpisah (berdiri sendiri)
        Dokter dokterUmum = new Dokter("dr. Budi", "Dokter Umum", "198501012010011001", Gender.LAKI_LAKI);
        Dokter dokterGigi = new Dokter("drg. Sari", "Dokter Gigi", "198703152012022002", Gender.PEREMPUAN);
        Dokter dokterAnak = new Dokter("dr. Rina, Sp.A", "Spesialis Anak", "198906202014032003", Gender.PEREMPUAN);
        Dokter dokterDalam = new Dokter("dr. Hendra, Sp.PD", "Spesialis Penyakit Dalam", "198205122008011004", Gender.LAKI_LAKI);

        Pasien andi  = new Pasien("3578010101900001", "Andi", Gender.LAKI_LAKI);
        Pasien bunga = new Pasien("3578015505920002", "Bunga", Gender.PEREMPUAN);
        Pasien cahyo = new Pasien("3578010202850003", "Cahyo", Gender.LAKI_LAKI);
        Pasien dita  = new Pasien("3578014404180004", "Dita", Gender.PEREMPUAN);
        Pasien eko   = new Pasien("3578011212800005", "Eko", Gender.LAKI_LAKI);

        PoliUmum poliUmum = new PoliUmum("Poli Umum", dokterUmum);
        PoliGigi poliGigi = new PoliGigi("Poli Gigi", dokterGigi);
        PoliAnak poliAnak = new PoliAnak("Poli Anak", dokterAnak);
        PoliPenyakitDalam poliDalam = new PoliPenyakitDalam("Poli Penyakit Dalam", dokterDalam);

        rs.tambahPoli(poliUmum);
        rs.tambahPoli(poliGigi);
        rs.tambahPoli(poliAnak);
        rs.tambahPoli(poliDalam);

        // Keluhan diinput saat mendaftar, hari diisi otomatis dari tanggal sistem
        rs.tambahPasienKeAntrian(andi,  poliUmum, "Demam");
        rs.tambahPasienKeAntrian(bunga, poliUmum, "Batuk");
        rs.tambahPasienKeAntrian(cahyo, poliGigi, "Sakit gigi");
        rs.tambahPasienKeAntrian(andi,  poliGigi, "Gusi bengkak");  // Andi yang sama, poli lain
        rs.tambahPasienKeAntrian(dita,  poliAnak, "Demam");
        rs.tambahPasienKeAntrian(eko,   poliDalam, "Nyeri Lambung Kronis");

        rs.tampilkanAntrian();

        // Polymorphism: tipe sama (Poli), perilaku berbeda tiap poli
        System.out.println("\n=== Pasien Masuk Ruangan ===");
        Poli[] semuaPoli = { poliUmum, poliGigi, poliAnak, poliDalam };
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        java.util.Map<Poli, java.util.List<String>> riwayatPerPoli = new java.util.LinkedHashMap<>();
        for (Poli poli : semuaPoli) {
            riwayatPerPoli.put(poli, new java.util.ArrayList<>());
            poli.panggilAntrian();
            antrian.Antrian aktif = poli.getPasienSedangDiperiksa();
            poli.prosesPemeriksaan();
            if (aktif != null) {
                riwayatPerPoli.get(poli).add(
                        "   - No. " + aktif.getNomorAntrian()
                                + " | Waktu: " + java.time.LocalDateTime.now().format(fmt)
                                + " | Pasien: " + aktif.getPasien().getNama()
                                + " | Keluhan: " + aktif.getKeluhan()
                                + " | Dokter: " + poli.getDokter().getNamaDokter()
                                + " | Status: " + aktif.getStatus().getLabel());
            }
            System.out.println();
        }

        rs.tampilkanAntrian();

        System.out.println("\n=== Riwayat Pemeriksaan Per Poli ===");
        for (Poli poli : semuaPoli) {
            System.out.println("[" + poli.getNamaPoli() + "] Dokter PJ: " + poli.getDokter().getNamaDokter());
            java.util.List<String> catatan = riwayatPerPoli.get(poli);
            if (catatan == null || catatan.isEmpty()) {
                System.out.println("   (belum ada riwayat pemeriksaan)");
            } else {
                for (String baris : catatan) {
                    System.out.println(baris);
                }
            }
        }
    }
}
