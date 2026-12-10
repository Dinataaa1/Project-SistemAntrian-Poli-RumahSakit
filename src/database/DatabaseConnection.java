package database;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pengelola koneksi dan skema basis data SQLite (Database Manager).
 * <p>
 * Menggunakan pola Singleton untuk mengelola satu koneksi bersama (Single Shared Connection).
 * Lokasi database ditentukan secara stabil dan deterministik pada direktori akar (root) proyek,
 * sehingga tidak terpengaruh oleh working directory saat aplikasi dijalankan.
 * Setiap kali koneksi baru dibuka, 'PRAGMA foreign_keys = ON' dieksekusi secara otomatis.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.3
 */
public class DatabaseConnection {

    private static final String DB_FILE_NAME = "rumahsakit.db";
    private static String resolvedDbPath = null;
    private static Connection connection = null;

    /** Constructor private untuk mencegah instansiasi dari luar. */
    private DatabaseConnection() { }

    /**
     * Menentukan path absolut berkas database secara stabil di root proyek.
     * Menguji keberadaan src/ atau bin/ untuk mendeteksi root proyek tanpa hardcoded absolute path.
     *
     * @return path absolut berkas database
     */
    public static synchronized String getDatabaseAbsolutePath() {
        if (resolvedDbPath == null) {
            String configuredPath = System.getProperty("rumahsakit.db.path");
            if (configuredPath != null && !configuredPath.trim().isEmpty()) {
                resolvedDbPath = new File(configuredPath.trim()).getAbsolutePath();
                return resolvedDbPath;
            }
            try {
                // Lokasi kelas terkompilasi (bin/database/DatabaseConnection.class)
                File codeLocation = new File(DatabaseConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI());
                File projectRoot = codeLocation.isDirectory() && codeLocation.getName().equalsIgnoreCase("bin")
                        ? codeLocation.getParentFile()
                        : codeLocation.getParentFile();

                File targetDb = new File(projectRoot, DB_FILE_NAME);
                resolvedDbPath = targetDb.getAbsolutePath();
            } catch (Exception e) {
                // Fallback aman ke direktori kerja standar jika reflection URI gagal
                resolvedDbPath = new File(DB_FILE_NAME).getAbsolutePath();
            }
        }
        return resolvedDbPath;
    }

    /**
     * Mengambil URL koneksi JDBC SQLite.
     *
     * @return URL JDBC untuk berkas database yang dikonfigurasi
     */
    public static String getDatabaseUrl() {
        return "jdbc:sqlite:" + getDatabaseAbsolutePath();
    }

    /**
     * Mengambil koneksi aktif ke database SQLite.
     * Jika koneksi belum dibuat atau sudah ditutup, koneksi baru akan dibuka kembali.
     *
     * @return objek {@link Connection} yang siap digunakan
     * @throws SQLException jika gagal membuka koneksi atau driver tidak ditemukan
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Memastikan driver SQLite JDBC terdaftar
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver SQLite JDBC tidak ditemukan pada classpath!", e);
            }

            connection = DriverManager.getConnection(getDatabaseUrl());

            // Selalu aktifkan penegakan Foreign Key di SQLite
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
        }
        return connection;
    }

    /**
     * Menginisialisasi skema tabel dasar sistem rumah sakit jika belum ada:
     * 1. pasien
     * 2. dokter
     * 3. poli
     * 4. antrian
     * beserta constraint Partial Unique Index untuk antrean harian.
     *
     * @throws SQLException jika terjadi kesalahan pembuatan tabel
     */
    public static synchronized void inisialisasiDatabase() throws SQLException {
        Connection conn = getConnection();

        try (Statement versionStatement = conn.createStatement();
             var versionResult = versionStatement.executeQuery("PRAGMA user_version;")) {
            if (versionResult.next() && versionResult.getInt(1) > 2) {
                throw new SQLException("Versi database lebih baru daripada yang didukung aplikasi ini.");
            }
        }

        String sqlPasien = "CREATE TABLE IF NOT EXISTS pasien ("
                + "nik TEXT PRIMARY KEY, "
                + "nama TEXT NOT NULL, "
                + "jenis_kelamin TEXT NOT NULL CHECK(jenis_kelamin IN ('Laki-laki', 'Perempuan'))"
                + ");";

        String sqlDokter = "CREATE TABLE IF NOT EXISTS dokter ("
                + "nip TEXT PRIMARY KEY, "
                + "nama_dokter TEXT NOT NULL, "
                + "spesialis TEXT NOT NULL, "
                + "jenis_kelamin TEXT NOT NULL CHECK(jenis_kelamin IN ('Laki-laki', 'Perempuan'))"
                + ");";

        String sqlPoli = "CREATE TABLE IF NOT EXISTS poli ("
                + "id_poli INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "kode_poli TEXT NOT NULL UNIQUE, "
                + "nama_poli TEXT NOT NULL UNIQUE, "
                + "nip_dokter TEXT NOT NULL, "
                + "FOREIGN KEY (nip_dokter) REFERENCES dokter(nip) ON UPDATE CASCADE"
                + ");";

        String sqlAntrian = "CREATE TABLE IF NOT EXISTS antrian ("
                + "id_antrian INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_poli INTEGER NOT NULL, "
                + "nik_pasien TEXT NOT NULL, "
                + "nomor_antrian INTEGER NOT NULL, "
                + "keluhan TEXT NOT NULL, "
                + "tanggal TEXT NOT NULL, "
                + "status TEXT NOT NULL CHECK(status IN ('MENUNGGU', 'SEDANG_DIPERIKSA', 'SELESAI', 'BATAL')), "
                + "FOREIGN KEY (id_poli) REFERENCES poli(id_poli) ON UPDATE CASCADE, "
                + "FOREIGN KEY (nik_pasien) REFERENCES pasien(nik) ON UPDATE CASCADE, "
                + "CONSTRAINT uq_nomor_per_poli_hari UNIQUE(id_poli, tanggal, nomor_antrian)"
                + ");";

        String sqlPartialIndex = "CREATE UNIQUE INDEX IF NOT EXISTS idx_antrian_unik_harian "
                + "ON antrian(nik_pasien, id_poli, tanggal) "
                + "WHERE status <> 'BATAL';";

        // Additive guards: existing legacy rows remain intact; future invalid NIK writes are rejected.
        String sqlNikInsertGuard = "CREATE TRIGGER IF NOT EXISTS trg_pasien_nik_insert "
                + "BEFORE INSERT ON pasien WHEN length(NEW.nik) <> 16 OR NEW.nik GLOB '*[^0-9]*' "
                + "BEGIN SELECT RAISE(ABORT, 'NIK harus terdiri dari tepat 16 digit angka'); END;";
        String sqlNikUpdateGuard = "CREATE TRIGGER IF NOT EXISTS trg_pasien_nik_update "
                + "BEFORE UPDATE OF nik ON pasien WHEN length(NEW.nik) <> 16 OR NEW.nik GLOB '*[^0-9]*' "
                + "BEGIN SELECT RAISE(ABORT, 'NIK harus terdiri dari tepat 16 digit angka'); END;";

        String sqlNipInsertGuard = "CREATE TRIGGER IF NOT EXISTS trg_dokter_nip_insert "
                + "BEFORE INSERT ON dokter WHEN length(NEW.nip) <> 18 OR NEW.nip GLOB '*[^0-9]*' "
                + "BEGIN SELECT RAISE(ABORT, 'NIP harus terdiri dari tepat 18 digit angka'); END;";
        String sqlNipUpdateGuard = "CREATE TRIGGER IF NOT EXISTS trg_dokter_nip_update "
                + "BEFORE UPDATE OF nip ON dokter WHEN length(NEW.nip) <> 18 OR NEW.nip GLOB '*[^0-9]*' "
                + "BEGIN SELECT RAISE(ABORT, 'NIP harus terdiri dari tepat 18 digit angka'); END;";

        String sqlPoliCodeInsertGuard = "CREATE TRIGGER IF NOT EXISTS trg_poli_kode_insert "
                + "BEFORE INSERT ON poli WHEN NEW.kode_poli NOT IN ('UMUM', 'GIGI', 'ANAK', 'PENYAKIT_DALAM') "
                + "BEGIN SELECT RAISE(ABORT, 'Kode poli tidak didukung'); END;";
        String sqlPoliCodeUpdateGuard = "CREATE TRIGGER IF NOT EXISTS trg_poli_kode_update "
                + "BEFORE UPDATE OF kode_poli ON poli WHEN NEW.kode_poli NOT IN ('UMUM', 'GIGI', 'ANAK', 'PENYAKIT_DALAM') "
                + "BEGIN SELECT RAISE(ABORT, 'Kode poli tidak didukung'); END;";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlPasien);
            stmt.execute(sqlDokter);
            stmt.execute(sqlPoli);
            stmt.execute(sqlAntrian);
            stmt.execute(sqlPartialIndex);
            stmt.execute(sqlNikInsertGuard);
            stmt.execute(sqlNikUpdateGuard);
            stmt.execute(sqlNipInsertGuard);
            stmt.execute(sqlNipUpdateGuard);
            stmt.execute(sqlPoliCodeInsertGuard);
            stmt.execute(sqlPoliCodeUpdateGuard);
        }

        // Jalankan seed data dokter dan poli resmi jika tabel masih kosong
        seedDataAwalJikaKosong(conn);
        migrasikanSkemaMedis(conn);
        migrasikanSkemaFarmasi(conn);
    }

    /** Migrasi aditif v1; tidak membuat rekam medis palsu untuk tiket lama. */
    private static void migrasikanSkemaMedis(Connection conn) throws SQLException {
        int versi;
        try (Statement statement = conn.createStatement();
             var result = statement.executeQuery("PRAGMA user_version;")) {
            versi = result.next() ? result.getInt(1) : 0;
        }
        if (versi >= 1) return;

        boolean autoCommitSebelumnya = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (Statement statement = conn.createStatement()) {
                statement.execute("CREATE TABLE IF NOT EXISTS rekam_medis ("
                        + "id_rekam_medis INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_antrian INTEGER NOT NULL UNIQUE, "
                        + "nip_dokter TEXT NOT NULL, "
                        + "waktu_pemeriksaan TEXT NOT NULL, "
                        + "keluhan_utama TEXT NOT NULL CHECK(length(trim(keluhan_utama)) > 0), "
                        + "tekanan_sistolik INTEGER, tekanan_diastolik INTEGER, "
                        + "diagnosis TEXT NOT NULL CHECK(length(trim(diagnosis)) > 0), catatan TEXT, "
                        + "CHECK((tekanan_sistolik IS NULL AND tekanan_diastolik IS NULL) OR "
                        + "(tekanan_sistolik > 0 AND tekanan_diastolik > 0)), "
                        + "FOREIGN KEY(id_antrian) REFERENCES antrian(id_antrian) ON DELETE RESTRICT, "
                        + "FOREIGN KEY(nip_dokter) REFERENCES dokter(nip) ON DELETE RESTRICT"
                        + ");");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_rekam_medis_waktu "
                        + "ON rekam_medis(waktu_pemeriksaan DESC);");
                statement.execute("PRAGMA user_version = 1;");
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitSebelumnya);
        }
    }

    /** Migrasi aditif v2 untuk resep dan antrean farmasi. */
    private static void migrasikanSkemaFarmasi(Connection conn) throws SQLException {
        int versi;
        try (Statement statement = conn.createStatement(); var result = statement.executeQuery("PRAGMA user_version;")) {
            versi = result.next() ? result.getInt(1) : 0;
        }
        if (versi >= 2) return;
        boolean autoCommitSebelumnya = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (Statement s = conn.createStatement()) {
                s.execute("CREATE TABLE IF NOT EXISTS resep (id_resep INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_rekam_medis INTEGER NOT NULL UNIQUE, waktu_dibuat TEXT NOT NULL, "
                        + "FOREIGN KEY(id_rekam_medis) REFERENCES rekam_medis(id_rekam_medis) ON DELETE RESTRICT)");
                s.execute("CREATE TABLE IF NOT EXISTS resep_item (id_item INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_resep INTEGER NOT NULL, nama_obat TEXT NOT NULL CHECK(length(trim(nama_obat))>0), "
                        + "dosis TEXT NOT NULL CHECK(length(trim(dosis))>0), frekuensi TEXT NOT NULL CHECK(length(trim(frekuensi))>0), "
                        + "jumlah INTEGER NOT NULL CHECK(jumlah BETWEEN 1 AND 1000), "
                        + "instruksi TEXT NOT NULL CHECK(length(trim(instruksi))>0), "
                        + "FOREIGN KEY(id_resep) REFERENCES resep(id_resep) ON DELETE RESTRICT)");
                s.execute("CREATE INDEX IF NOT EXISTS idx_resep_item_parent ON resep_item(id_resep,id_item)");
                s.execute("CREATE TABLE IF NOT EXISTS antrian_farmasi (id_tiket_farmasi INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_resep INTEGER NOT NULL UNIQUE, tanggal TEXT NOT NULL, nomor INTEGER NOT NULL CHECK(nomor>0), "
                        + "status TEXT NOT NULL CHECK(status IN ('MENUNGGU','SEDANG_DIPERSIAPKAN','SIAP_DIAMBIL','SUDAH_DIAMBIL')), "
                        + "UNIQUE(tanggal,nomor), FOREIGN KEY(id_resep) REFERENCES resep(id_resep) ON DELETE RESTRICT)");
                s.execute("CREATE INDEX IF NOT EXISTS idx_farmasi_tanggal_nomor ON antrian_farmasi(tanggal,nomor)");
                s.execute("CREATE TABLE IF NOT EXISTS urutan_farmasi (tanggal TEXT PRIMARY KEY, nomor_terakhir INTEGER NOT NULL CHECK(nomor_terakhir>=0))");
                s.execute("CREATE TABLE IF NOT EXISTS riwayat_status_farmasi (id_riwayat INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "id_tiket_farmasi INTEGER NOT NULL, status TEXT NOT NULL CHECK(status IN ('MENUNGGU','SEDANG_DIPERSIAPKAN','SIAP_DIAMBIL','SUDAH_DIAMBIL')), "
                        + "waktu_perubahan TEXT NOT NULL, FOREIGN KEY(id_tiket_farmasi) REFERENCES antrian_farmasi(id_tiket_farmasi) ON DELETE RESTRICT)");
                s.execute("CREATE INDEX IF NOT EXISTS idx_riwayat_farmasi_tiket ON riwayat_status_farmasi(id_tiket_farmasi,id_riwayat)");
                s.execute("PRAGMA user_version = 2");
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback(); throw e;
        } finally { conn.setAutoCommit(autoCommitSebelumnya); }
    }

    /**
     * Memasukkan data master resmi dokter dan poli jika tabel poli masih kosong.
     * Menggunakan data dokter dan poli yang sudah ada di proyek (bukan data fiktif).
     */
    private static void seedDataAwalJikaKosong(Connection conn) throws SQLException {
        // Cek apakah data poli sudah ada
        try (Statement checkStmt = conn.createStatement();
             var rs = checkStmt.executeQuery("SELECT COUNT(*) AS total FROM poli;")) {
            if (rs.next() && rs.getInt("total") > 0) {
                return; // Data master sudah tersedia
            }
        }

        boolean previousAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            // 1. Seed Dokter Resmi
            String insertDokter = "INSERT OR IGNORE INTO dokter (nip, nama_dokter, spesialis, jenis_kelamin) VALUES "
                    + "('198501012010011001', 'dr. Budi', 'Dokter Umum', 'Laki-laki'), "
                    + "('198703152012022002', 'drg. Sari', 'Dokter Gigi', 'Perempuan'), "
                    + "('198906202014032003', 'dr. Rina, Sp.A', 'Spesialis Anak', 'Perempuan'), "
                    + "('198205122008011004', 'dr. Hendra, Sp.PD', 'Spesialis Penyakit Dalam', 'Laki-laki');";

            // 2. Seed Poli Resmi
            String insertPoli = "INSERT OR IGNORE INTO poli (id_poli, kode_poli, nama_poli, nip_dokter) VALUES "
                    + "(1, 'UMUM', 'Poli Umum', '198501012010011001'), "
                    + "(2, 'GIGI', 'Poli Gigi', '198703152012022002'), "
                    + "(3, 'ANAK', 'Poli Anak', '198906202014032003'), "
                    + "(4, 'PENYAKIT_DALAM', 'Poli Penyakit Dalam', '198205122008011004');";

            try (Statement seedStmt = conn.createStatement()) {
                seedStmt.execute(insertDokter);
                seedStmt.execute(insertPoli);
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }

    /**
     * Menutup koneksi database utama secara aman jika sedang terbuka.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi database: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}
