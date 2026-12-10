package view;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Utilitas pemanggil audio pengumuman nomor antrean.
 * Menghasilkan suara pemanggilan otomatis menggunakan Windows Speech API (SAPI)
 * tanpa memerlukan dependensi library eksternal.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 1.0
 */
public class AudioAnnouncer {

    /** Membuat utilitas pengumuman audio; pemanggilan tersedia melalui metode statis. */
    public AudioAnnouncer() { }

    private static final long PROCESS_TIMEOUT_SECONDS = 45;
    private static final int MAX_PROCESS_OUTPUT_LENGTH = 4000;

    @FunctionalInterface
    interface AnnouncementHandler {
        void panggil(String kodeAntrian, String namaPoli, String namaPasien);
    }

    @FunctionalInterface
    interface SpeechBackend {
        void speak(String text) throws Exception;
    }

    /**
     * Memanggil antrean secara asinkron di latar belakang (background thread)
     * agar UI JavaFX tetap responsif dan tidak membeku.
     *
     * @param kodeAntrian kode nomor antrean, misalnya "AA-001"
     * @param namaPoli    nama poliklinik tujuan
     * @param namaPasien  nama pasien yang dipanggil
     */
    public static void panggil(String kodeAntrian, String namaPoli, String namaPasien) {
        panggil(kodeAntrian, namaPoli, namaPasien, AudioAnnouncer::putarSuara);
    }

    static void panggil(String kodeAntrian, String namaPoli, String namaPasien, SpeechBackend backend) {
        Objects.requireNonNull(backend, "Speech backend tidak boleh null.");
        String nomorPengumuman = formatNomorAntrian(kodeAntrian);
        String pesan = "Nomor antrean " + nomorPengumuman + ". " + namaPasien + ".";

        DiagnosticLog.info("AudioAnnouncer",
                "Permintaan masuk; kode=" + kodeAntrian + "; worker=AudioAnnouncer-Thread.");
        Thread worker = new Thread(() -> {
            DiagnosticLog.info("AudioAnnouncer",
                    "Worker mulai; thread=" + Thread.currentThread().getName()
                            + "; daemon=" + Thread.currentThread().isDaemon() + ".");
            try {
                backend.speak(pesan);
                DiagnosticLog.info("AudioAnnouncer", "Backend ucapan selesai; kode=" + kodeAntrian + ".");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                DiagnosticLog.error("AudioAnnouncer", "Worker terinterupsi; kode=" + kodeAntrian + ".", e);
            } catch (Exception e) {
                DiagnosticLog.error("AudioAnnouncer", "Backend ucapan gagal; kode=" + kodeAntrian + ".", e);
            }
        }, "AudioAnnouncer-Thread");
        worker.setDaemon(false);
        worker.start();
        DiagnosticLog.info("AudioAnnouncer", "Worker berhasil dimulai; kode=" + kodeAntrian + ".");
    }

    private static String formatNomorAntrian(String kodeAntrian) {
        if (kodeAntrian == null) return "";

        String kode = kodeAntrian.trim();
        if (kode.length() > 3 && kode.charAt(2) == '-'
                && Character.toUpperCase(kode.charAt(0)) == Character.toUpperCase(kode.charAt(1))) {
            return kode.substring(0, 1) + " " + kode.substring(3);
        }
        return kode.replace('-', ' ');
    }

    /**
     * Menjalankan sintesis ucapan via Windows VBScript SAPI.SpVoice sementara.
     */
    private static void putarSuara(String teks) throws Exception {
        File tempVbs = null;
        try {
            tempVbs = File.createTempFile("rs_audio_call_", ".vbs");
            Files.write(tempVbs.toPath(), encodeVbScript(teks));
            DiagnosticLog.info("AudioAnnouncer", "VBScript SAPI dibuat: " + tempVbs.getAbsolutePath() + ".");

            String cscriptPath = resolveCscriptPath();
            ProcessBuilder processBuilder = new ProcessBuilder(
                    cscriptPath, "//nologo", tempVbs.getAbsolutePath());
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            DiagnosticLog.info("AudioAnnouncer", "cscript dimulai; executable=" + cscriptPath
                    + "; pid=" + process.pid() + ".");

            StringBuilder output = new StringBuilder();
            AtomicReference<IOException> readError = new AtomicReference<>();
            Thread outputReader = new Thread(() -> bacaOutputProses(process, output, readError),
                    "AudioAnnouncer-OutputReader");
            outputReader.setDaemon(true);
            outputReader.start();

            boolean selesai = process.waitFor(PROCESS_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!selesai) {
                process.destroyForcibly();
                process.waitFor();
                outputReader.join(1000);
                throw new IOException("cscript melewati batas waktu " + PROCESS_TIMEOUT_SECONDS
                        + " detik. Output: " + isiOutput(output));
            }
            outputReader.join(1000);

            String hasil = isiOutput(output);
            DiagnosticLog.info("AudioAnnouncer", "cscript selesai; exitCode=" + process.exitValue()
                    + (hasil.isEmpty() ? "." : "; output=" + hasil));
            if (readError.get() != null) {
                DiagnosticLog.error("AudioAnnouncer", "Gagal membaca output cscript.", readError.get());
            }
            if (process.exitValue() != 0) {
                throw new IOException("cscript exit code " + process.exitValue()
                        + (hasil.isEmpty() ? "." : "; output: " + hasil));
            }
        } finally {
            if (tempVbs != null && tempVbs.exists() && !tempVbs.delete()) {
                DiagnosticLog.warn("AudioAnnouncer",
                        "File VBScript sementara tidak dapat dihapus: " + tempVbs.getAbsolutePath() + ".");
            }
        }
    }

    private static String isiOutput(StringBuilder output) {
        synchronized (output) {
            return output.toString().trim();
        }
    }

    static byte[] encodeVbScript(String teks) {
        String vbsCode = "Set sapi = CreateObject(\"SAPI.SpVoice\")\r\n"
                       + "sapi.Rate = -1\r\n"
                       + "sapi.Volume = 100\r\n"
                       + "sapi.Speak \"" + escapeVbs(teks) + "\"\r\n";
        return (Character.toString((char) 0xFEFF) + vbsCode).getBytes(StandardCharsets.UTF_16LE);
    }

    private static void bacaOutputProses(Process process, StringBuilder output,
                                         AtomicReference<IOException> readError) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                synchronized (output) {
                    if (output.length() < MAX_PROCESS_OUTPUT_LENGTH) {
                        output.append(line).append(System.lineSeparator());
                    }
                }
            }
        } catch (IOException e) {
            readError.set(e);
        }
    }

    private static String resolveCscriptPath() {
        String windowsDirectory = System.getenv("WINDIR");
        if (windowsDirectory != null && !windowsDirectory.trim().isEmpty()) {
            Path cscript = Path.of(windowsDirectory, "System32", "cscript.exe");
            if (Files.isRegularFile(cscript)) {
                return cscript.toString();
            }
        }
        return "cscript.exe";
    }

    private static String escapeVbs(String str) {
        if (str == null) return "";
        return str.replace("\"", "\"\"");
    }
}
