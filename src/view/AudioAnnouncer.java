package view;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Utilitas pemanggil audio pengumuman nomor antrean.
 * Menghasilkan suara pemanggilan otomatis menggunakan Windows Speech API (SAPI)
 * tanpa memerlukan dependensi library eksternal.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 1.0
 */
public class AudioAnnouncer {

    /**
     * Memanggil antrean secara asinkron di latar belakang (background thread)
     * agar UI JavaFX tetap responsif dan tidak membeku.
     *
     * @param kodeAntrian kode nomor antrean, misalnya "AA-001"
     * @param namaPoli    nama poliklinik tujuan, misalnya "Poli Umum"
     * @param namaPasien  nama pasien yang dipanggil
     */
    public static void panggil(String kodeAntrian, String namaPoli, String namaPasien) {
        new Thread(() -> {
            try {
                String ejaanKode = ejaKode(kodeAntrian);
                String pesan = "Perhatian. Nomor antrean, " + ejaanKode + ", atas nama, " + namaPasien 
                             + ", silakan menuju ke, " + namaPoli;
                putarSuara(pesan);
            } catch (Exception e) {
                System.err.println("[AudioAnnouncer] Gagal memutar audio panggilan: " + e.getMessage());
            }
        }, "AudioAnnouncer-Thread").start();
    }

    /**
     * Mengeja kode antrean agar terdengar jelas dan natural.
     * Contoh: "AA-001" menjadi "A, A, 0, 0, 1".
     */
    private static String ejaKode(String kode) {
        if (kode == null || kode.trim().isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : kode.toCharArray()) {
            if (c == '-') {
                sb.append(" ");
            } else {
                sb.append(c).append(" ");
            }
        }
        return sb.toString().trim();
    }

    /**
     * Menjalankan sintesis ucapan via Windows VBScript SAPI.SpVoice sementara.
     */
    private static void putarSuara(String teks) {
        File tempVbs = null;
        try {
            tempVbs = File.createTempFile("rs_audio_call_", ".vbs");
            tempVbs.deleteOnExit();

            // Script VBScript pemanggil Windows SAPI voice
            String vbsCode = "Set sapi = CreateObject(\"SAPI.SpVoice\")\n"
                           + "sapi.Rate = -1\n"
                           + "sapi.Volume = 100\n"
                           + "sapi.Speak \"" + escapeVbs(teks) + "\"\n";

            try (FileWriter writer = new FileWriter(tempVbs)) {
                writer.write(vbsCode);
            }

            ProcessBuilder pb = new ProcessBuilder("cscript", "//nologo", tempVbs.getAbsolutePath());
            Process p = pb.start();
            p.waitFor();
        } catch (Exception e) {
            System.err.println("[AudioAnnouncer] Error: " + e.getMessage());
        } finally {
            if (tempVbs != null && tempVbs.exists()) {
                tempVbs.delete();
            }
        }
    }

    private static String escapeVbs(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }
}
