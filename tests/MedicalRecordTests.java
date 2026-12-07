import antrian.Antrian;
import antrian.StatusAntrian;
import database.DatabaseConnection;
import model.Dokter;
import model.Gender;
import model.Pasien;
import model.RekamMedis;
import model.ResepItem;
import model.RiwayatKunjungan;
import poli.Poli;
import rumahsakit.RumahSakit;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Isolated database tests for Stage 5.1 medical records and atomic completion. */
public class MedicalRecordTests {
    private static int passed;
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "verify-restart".equals(args[0])) {
            verifyRecordVisibleAfterRestart();
            return;
        }
        RumahSakit rs = RumahSakit.getInstance();
        rs.inisialisasiSistem();
        check(schemaVersion() == 2, "additive schema migrations applied in test database");
        Poli poli = rs.getDaftarPoli().get(0);
        String assignedNip = poli.getDokter().getNip();
        Dokter pengganti = new Dokter("dr. Pengganti", "Dokter Umum", "199001012020011010", Gender.LAKI_LAKI);
        rs.tambahDokter(pengganti);
        Pasien pasien = new Pasien("9000000000000311", "Nadia Putri", Gender.PEREMPUAN);
        rs.tambahPasien(pasien);

        Antrian lama = rs.daftarkanPasien(pasien, poli.getIdPoli(), "Riwayat lama", java.time.LocalDate.now());
        check(rs.batalkanAntrian(lama.getIdDatabase(), poli.getIdPoli(), lama), "old visit may be cancelled and preserved");
        expectIllegalState(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), lama.getIdDatabase(), pengganti.getNip(), "Keluhan", null, null, "Diagnosis", null),
                "cancelled ticket cannot receive an examination record");
        Pasien pasienMenunggu = new Pasien("9000000000000312", "Bima Putra", Gender.LAKI_LAKI);
        rs.tambahPasien(pasienMenunggu);
        Antrian menunggu = rs.daftarkanPasien(pasienMenunggu, poli.getIdPoli(), "Keluhan", java.time.LocalDate.now());
        expectIllegalState(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), menunggu.getIdDatabase(), pengganti.getNip(), "Keluhan", null, null, "Diagnosis", null),
                "waiting ticket cannot receive an examination record");
        rs.batalkanAntrian(menunggu.getIdDatabase(), poli.getIdPoli(), menunggu);
        Antrian aktif = rs.daftarkanPasien(pasien, poli.getIdPoli(), "Demam saat daftar", java.time.LocalDate.now());
        check(rs.panggilPasienBerikutnya(poli.getIdPoli()) == aktif, "ticket transitions to active through queue service");
        expectInvalid(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), " ", null, null, "Diagnosis", null), "main complaint required");
        expectInvalid(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", 120, null, "Diagnosis", null), "tension fields are paired");
        expectInvalid(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), "invalid", "Keluhan", null, null, "Diagnosis", null), "doctor NIP validated");
        expectInvalid(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", null, null, " ", null), "diagnosis required");
        expectInvalid(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", 0, 80, "Diagnosis", null), "tension must be positive");
        check(aktif.getStatus() == StatusAntrian.SEDANG_DIPERIKSA, "validation failures leave ticket active");

        createTrigger("fail_medical_insert", "CREATE TRIGGER fail_medical_insert BEFORE INSERT ON rekam_medis "
                + "WHEN NEW.id_antrian=" + aktif.getIdDatabase() + " BEGIN SELECT RAISE(ABORT,'forced insert failure'); END");
        expectSql(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", 120, 80, "Diagnosis", null), "insert failure rejected");
        dropTrigger("fail_medical_insert");
        check(aktif.getStatus() == StatusAntrian.SEDANG_DIPERIKSA, "insert failure does not complete ticket");

        createTrigger("fail_medical_status", "CREATE TRIGGER fail_medical_status BEFORE UPDATE OF status ON antrian "
                + "WHEN OLD.id_antrian=" + aktif.getIdDatabase() + " BEGIN SELECT RAISE(ABORT,'forced status failure'); END");
        expectSql(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", 120, 80, "Diagnosis", null), "status failure rejects transaction");
        dropTrigger("fail_medical_status");
        check(history(rs, pasien.getNik()).stream().noneMatch(h -> h.getIdAntrian() == aktif.getIdDatabase() && h.memilikiRekamMedis()),
                "status-update failure rolls inserted medical record back");
        check(aktif.getStatus() == StatusAntrian.SEDANG_DIPERIKSA, "status-update failure leaves active state unchanged");

        RekamMedis saved = rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(),
                "Keluhan utama", 120, 80, "Diagnosis uji", "Catatan pemeriksaan");
        check(saved.getIdRekamMedis() > 0, "record saved with generated ID");
        check(aktif.getStatus() == StatusAntrian.SELESAI && poli.getPasienSedangDiperiksa() == null,
                "successful save atomically completes and clears active patient");
        check(assignedNip.equals(poli.getDokter().getNip()), "exam doctor selection does not change poli assignment");
        check(saved.getNipDokter().equals(pengganti.getNip()), "selected replacement doctor is stored on examination");
        try (var duplicate = DatabaseConnection.getConnection().prepareStatement("INSERT INTO rekam_medis "
                + "(id_antrian,nip_dokter,waktu_pemeriksaan,keluhan_utama,diagnosis) VALUES(?,?,?,?,?)")) {
            duplicate.setInt(1, aktif.getIdDatabase()); duplicate.setString(2, pengganti.getNip());
            duplicate.setString(3, java.time.LocalDateTime.now().toString()); duplicate.setString(4, "Duplikat"); duplicate.setString(5, "Duplikat");
            try { duplicate.executeUpdate(); throw new AssertionError("unique ticket constraint"); }
            catch (SQLException expected) { passed++; System.out.println("PASS: database unique constraint allows only one medical record per ticket"); }
        }
        List<RiwayatKunjungan> history = history(rs, pasien.getNik());
        check(history.size() == 2 && history.get(0).getIdAntrian() == aktif.getIdDatabase(), "patient history is newest visit first");
        check(history.stream().anyMatch(h -> h.getIdAntrian() == lama.getIdDatabase() && !h.memilikiRekamMedis()),
                "old ticket remains queue history without fabricated medical record");
        check(rs.ambilAntreanFarmasi(java.time.LocalDate.now()).isEmpty(), "examination without prescription creates no pharmacy ticket");
        expectIllegalState(() -> rs.simpanHasilPemeriksaan(poli.getIdPoli(), aktif.getIdDatabase(), pengganti.getNip(), "Keluhan", null, null, "Diagnosis", null),
                "completed ticket cannot be recorded twice");

        testPrescriptionAndPharmacy(rs,poli,pengganti);
        testPerPoliExaminationHistory(rs, poli, pengganti);

        verifyChildProcess();
        System.out.println("PASSED: " + passed + " medical record checks");
    }

    private static void testPerPoliExaminationHistory(RumahSakit rs, Poli poliPertama, Dokter pengganti) throws Exception {
        Poli poliKedua = rs.getDaftarPoli().get(1);
        Pasien pasienPoli2 = new Pasien("9000000000000319", "Hendra Wijaya", Gender.LAKI_LAKI);
        rs.tambahPasien(pasienPoli2);
        Antrian tiketPoli2 = rs.daftarkanPasien(pasienPoli2, poliKedua.getIdPoli(), "Gigi ngilu", java.time.LocalDate.now());
        rs.panggilPasienBerikutnya(poliKedua.getIdPoli());
        RekamMedis rmPoli2 = rs.simpanHasilPemeriksaan(poliKedua.getIdPoli(), tiketPoli2.getIdDatabase(),
                poliKedua.getDokter().getNip(), "Ngilu saat minum dingin", 118, 76, "Karies gigi", "Kontrol 1 minggu");

        List<model.RiwayatPemeriksaan> semua = rs.ambilRiwayatPemeriksaan(null, null);
        List<model.RiwayatPemeriksaan> hanyaPoli1 = rs.ambilRiwayatPemeriksaan(poliPertama.getIdPoli(), null);
        List<model.RiwayatPemeriksaan> hanyaPoli2 = rs.ambilRiwayatPemeriksaan(poliKedua.getIdPoli(), java.time.LocalDate.now());
        List<model.RiwayatPemeriksaan> tanggalKosong = rs.ambilRiwayatPemeriksaan(null, java.time.LocalDate.now().plusDays(10));

        check(semua.size() > hanyaPoli1.size() && !hanyaPoli1.isEmpty(),
                "all-poli examination history includes records across multiple polis");
        check(hanyaPoli1.stream().allMatch(r -> r.getIdPoli() == poliPertama.getIdPoli()),
                "per-poli history filter returns only records for the selected poli");
        check(hanyaPoli2.size() == 1 && hanyaPoli2.get(0).getIdRekamMedis() == rmPoli2.getIdRekamMedis()
                        && "Karies gigi".equals(hanyaPoli2.get(0).getDiagnosis()),
                "second poli has its own isolated examination history with date and diagnosis");
        check(tanggalKosong.isEmpty(), "date filter excludes dates without examinations");
        int rmDenganResep = hanyaPoli1.stream().filter(r -> r.getJumlahItemResep() > 0).findFirst()
                .map(model.RiwayatPemeriksaan::getIdRekamMedis).orElse(-1);
        check(rmDenganResep > 0 && !rs.ambilItemResepRekamMedis(rmDenganResep).isEmpty(),
                "prescription items can be loaded for an examination history entry");
    }

    private static void testPrescriptionAndPharmacy(RumahSakit rs,Poli poli,Dokter pengganti) throws Exception {
        Pasien pasien=new Pasien("9000000000000313","Citra Lestari",Gender.PEREMPUAN);rs.tambahPasien(pasien);
        Antrian active=rs.daftarkanPasien(pasien,poli.getIdPoli(),"Keluhan resep",java.time.LocalDate.now());rs.panggilPasienBerikutnya(poli.getIdPoli());
        List<ResepItem> items=List.of(new ResepItem("Parasetamol","500 mg","3 kali sehari",10,"Sesudah makan"));
        createTrigger("fail_rx_insert","CREATE TRIGGER fail_rx_insert BEFORE INSERT ON resep BEGIN SELECT RAISE(ABORT,'test'); END");
        expectSql(()->rs.simpanHasilPemeriksaan(poli.getIdPoli(),active.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items),"prescription insert failure rolls back exam");dropTrigger("fail_rx_insert");
        createTrigger("fail_item_insert","CREATE TRIGGER fail_item_insert BEFORE INSERT ON resep_item BEGIN SELECT RAISE(ABORT,'test'); END");
        expectSql(()->rs.simpanHasilPemeriksaan(poli.getIdPoli(),active.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items),"prescription item failure rolls back exam and prescription");dropTrigger("fail_item_insert");
        createTrigger("fail_pharmacy_insert","CREATE TRIGGER fail_pharmacy_insert BEFORE INSERT ON antrian_farmasi BEGIN SELECT RAISE(ABORT,'test'); END");
        expectSql(()->rs.simpanHasilPemeriksaan(poli.getIdPoli(),active.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items),"pharmacy ticket failure rolls back the whole clinical transaction");dropTrigger("fail_pharmacy_insert");
        check(active.getStatus()==StatusAntrian.SEDANG_DIPERIKSA,"prescription transaction failures leave patient active");
        check(rs.ambilRiwayatKunjunganPasien(pasien.getNik()).stream().noneMatch(RiwayatKunjungan::memilikiRekamMedis),"failed prescription writes leave no partial record");
        rs.simpanHasilPemeriksaan(poli.getIdPoli(),active.getIdDatabase(),pengganti.getNip(),"Keluhan utama",null,null,"Diagnosis",null,items);
        List<model.TiketFarmasi> queue=rs.ambilAntreanFarmasi(java.time.LocalDate.now());
        check(queue.size()==1&&queue.get(0).getNomor()==1&&queue.get(0).getStatus().equals("MENUNGGU"),"one-item prescription creates first waiting pharmacy ticket");
        check(rs.ambilItemResepFarmasi(queue.get(0).getIdTiket()).size()==1,"one prescription item is readable");
        expectInvalid(()->rs.lanjutkanStatusFarmasi(-99),"unknown pharmacy ticket rejected");
        int first=queue.get(0).getIdTiket();
        Pasien pasien2=new Pasien("9000000000000314","Danu Saputra",Gender.LAKI_LAKI);rs.tambahPasien(pasien2);
        Antrian active2=rs.daftarkanPasien(pasien2,poli.getIdPoli(),"Keluhan",java.time.LocalDate.now());rs.panggilPasienBerikutnya(poli.getIdPoli());
        List<ResepItem> multi=List.of(items.get(0),new ResepItem("Vitamin C","100 mg","1 kali sehari",5,"Pagi hari"));
        rs.simpanHasilPemeriksaan(poli.getIdPoli(),active2.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,multi);
        queue=rs.ambilAntreanFarmasi(java.time.LocalDate.now());
        check(queue.size()==2&&queue.get(1).getNomor()==2,"second pharmacy number continues sequence and tickets are FIFO ordered");
        check(rs.ambilItemResepFarmasi(queue.get(1).getIdTiket()).size()==2,"multi-item prescription remains together on one ticket");
        int second=queue.get(1).getIdTiket();
        expectSql(()->rs.lanjutkanStatusFarmasi(second),"second ticket blocked while first is waiting");
        check(rs.lanjutkanStatusFarmasi(first).equals("SEDANG_DIPERSIAPKAN"),"valid transition waiting to preparing");
        expectSql(()->rs.lanjutkanStatusFarmasi(second),"second ticket blocked while first is being prepared");
        check(rs.lanjutkanStatusFarmasi(first).equals("SIAP_DIAMBIL"),"valid transition preparing to ready");
        check(rs.lanjutkanStatusFarmasi(second).equals("SEDANG_DIPERSIAPKAN"),"second ticket may start after first is ready");
        Pasien pasien3=new Pasien("9000000000000315","Eka Pratama",Gender.LAKI_LAKI);rs.tambahPasien(pasien3);
        Antrian active3=rs.daftarkanPasien(pasien3,poli.getIdPoli(),"Keluhan",java.time.LocalDate.now());rs.panggilPasienBerikutnya(poli.getIdPoli());
        rs.simpanHasilPemeriksaan(poli.getIdPoli(),active3.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items);
        queue=rs.ambilAntreanFarmasi(java.time.LocalDate.now()); int laterId=queue.get(2).getIdTiket();
        expectSql(()->rs.lanjutkanStatusFarmasi(laterId),"third ticket blocked while second is being prepared");
        try(var move=DatabaseConnection.getConnection().prepareStatement("UPDATE antrian_farmasi SET tanggal=? WHERE id_tiket_farmasi=?")) {
            move.setString(1,java.time.LocalDate.now().plusDays(1).toString());move.setInt(2,laterId);move.executeUpdate();
        }
        check(rs.lanjutkanStatusFarmasi(laterId).equals("SEDANG_DIPERSIAPKAN"),"tickets from different dates do not block each other");
        Pasien pasien4=new Pasien("9000000000000316","Fajar Nugraha",Gender.LAKI_LAKI);rs.tambahPasien(pasien4);
        Antrian active4=rs.daftarkanPasien(pasien4,poli.getIdPoli(),"Keluhan",java.time.LocalDate.now());rs.panggilPasienBerikutnya(poli.getIdPoli());
        rs.simpanHasilPemeriksaan(poli.getIdPoli(),active4.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items);
        queue=rs.ambilAntreanFarmasi(java.time.LocalDate.now());int afterSecond=queue.get(2).getIdTiket();
        check(rs.lanjutkanStatusFarmasi(second).equals("SIAP_DIAMBIL"),"second ticket reaches ready");
        check(rs.lanjutkanStatusFarmasi(afterSecond).equals("SEDANG_DIPERSIAPKAN"),"next same-day ticket may start after second reaches ready");
        check(rs.lanjutkanStatusFarmasi(first).equals("SUDAH_DIAMBIL"),"first ticket may be collected after later tickets begin");
        expectSql(()->rs.lanjutkanStatusFarmasi(first),"collected pharmacy ticket cannot advance again");
        check(statusHistory(first)==4,"initial and three changed pharmacy statuses are retained");
        check(rs.lanjutkanStatusFarmasi(laterId).equals("SIAP_DIAMBIL"),"independent date ticket can reach ready");
        java.time.LocalDate tomorrow=java.time.LocalDate.now().plusDays(1);
        try(var move=DatabaseConnection.getConnection().prepareStatement("UPDATE antrian_farmasi SET tanggal=? WHERE id_tiket_farmasi=?")) {
            move.setString(1,tomorrow.plusDays(1).toString());move.setInt(2,laterId);move.executeUpdate();
        }
        Pasien pasien5=new Pasien("9000000000000317","Gita Maharani",Gender.PEREMPUAN);rs.tambahPasien(pasien5);
        Antrian active5=rs.daftarkanPasien(pasien5,poli.getIdPoli(),"Keluhan",java.time.LocalDate.now());rs.panggilPasienBerikutnya(poli.getIdPoli());
        rs.simpanHasilPemeriksaan(poli.getIdPoli(),active5.getIdDatabase(),pengganti.getNip(),"Keluhan",null,null,"Diagnosis",null,items);
        List<model.TiketFarmasi> todayQueue=rs.ambilAntreanFarmasi(java.time.LocalDate.now());int afterCollected=todayQueue.get(todayQueue.size()-1).getIdTiket();
        try(var move=DatabaseConnection.getConnection().prepareStatement("UPDATE antrian_farmasi SET tanggal=?,nomor=1 WHERE id_tiket_farmasi=?")) {
            move.setString(1,tomorrow.toString());move.setInt(2,first);move.executeUpdate();
        }
        try(var move=DatabaseConnection.getConnection().prepareStatement("UPDATE antrian_farmasi SET tanggal=?,nomor=2 WHERE id_tiket_farmasi=?")) {
            move.setString(1,tomorrow.toString());move.setInt(2,afterCollected);move.executeUpdate();
        }
        try(var seq=DatabaseConnection.getConnection().prepareStatement("INSERT OR IGNORE INTO urutan_farmasi(tanggal,nomor_terakhir) VALUES(?,0)")) {seq.setString(1,tomorrow.toString());seq.executeUpdate();}
        try(var seq=DatabaseConnection.getConnection().prepareStatement("UPDATE urutan_farmasi SET nomor_terakhir=2 WHERE tanggal=?")) {seq.setString(1,tomorrow.toString());seq.executeUpdate();}
        check(rs.lanjutkanStatusFarmasi(afterCollected).equals("SEDANG_DIPERSIAPKAN"),"next ticket may start when the preceding ticket is already collected");
        // Ensure uniqueness is protected by the database as a final guard.
        try(Statement s=DatabaseConnection.getConnection().createStatement();var q=s.executeQuery("SELECT COUNT(*) FROM antrian_farmasi")){q.next();check(q.getInt(1)==5,"one ticket exists per saved prescription");}
        try(Statement s=DatabaseConnection.getConnection().createStatement();var q=s.executeQuery("SELECT id_rekam_medis FROM rekam_medis WHERE id_antrian="+active.getIdDatabase())){
            q.next();int recordId=q.getInt(1);
            try(var duplicate=DatabaseConnection.getConnection().prepareStatement("INSERT INTO resep(id_rekam_medis,waktu_dibuat) VALUES(?,?)")){
                duplicate.setInt(1,recordId);duplicate.setString(2,java.time.LocalDateTime.now().toString());
                try{duplicate.executeUpdate();throw new AssertionError("one prescription per record");}catch(SQLException expected){passed++;System.out.println("PASS: unique constraint allows one prescription per medical record");}
            }
        }
        try(Statement s=DatabaseConnection.getConnection().createStatement();var q=s.executeQuery("SELECT id_resep FROM antrian_farmasi ORDER BY nomor LIMIT 1")){
            q.next();int prescriptionId=q.getInt(1);
            try(var duplicate=DatabaseConnection.getConnection().prepareStatement("INSERT INTO antrian_farmasi(id_resep,tanggal,nomor,status) VALUES(?,?,99,'MENUNGGU')")){
                duplicate.setInt(1,prescriptionId);duplicate.setString(2,java.time.LocalDate.now().toString());
                try{duplicate.executeUpdate();throw new AssertionError("one pharmacy ticket per prescription");}catch(SQLException expected){passed++;System.out.println("PASS: unique constraint allows one pharmacy ticket per prescription");}
            }
        }
    }
    private static int statusHistory(int id)throws SQLException{try(var ps=DatabaseConnection.getConnection().prepareStatement("SELECT COUNT(*) FROM riwayat_status_farmasi WHERE id_tiket_farmasi=?")){ps.setInt(1,id);try(var rs=ps.executeQuery()){rs.next();return rs.getInt(1);}}}

    private static List<RiwayatKunjungan> history(RumahSakit rs, String nik) throws SQLException {
        return rs.ambilRiwayatKunjunganPasien(nik);
    }
    private static int schemaVersion() throws SQLException {
        try (Statement s = DatabaseConnection.getConnection().createStatement(); var r = s.executeQuery("PRAGMA user_version")) { return r.next() ? r.getInt(1) : -1; }
    }
    private static void createTrigger(String name, String sql) throws SQLException {
        try (Statement s = DatabaseConnection.getConnection().createStatement()) { s.execute(sql); }
    }
    private static void dropTrigger(String name) throws SQLException {
        try (Statement s = DatabaseConnection.getConnection().createStatement()) { s.execute("DROP TRIGGER " + name); }
    }
    private static void verifyChildProcess() throws Exception {
        String javaExe = System.getProperty("java.home") + java.io.File.separator + "bin" + java.io.File.separator + "java.exe";
        if (!new java.io.File(javaExe).exists()) javaExe = System.getProperty("java.home") + java.io.File.separator + "bin" + java.io.File.separator + "java";
        Process process = new ProcessBuilder(javaExe, "-Drumahsakit.db.path=" + DatabaseConnection.getDatabaseAbsolutePath(),
                "-cp", System.getProperty("java.class.path"), "MedicalRecordTests", "verify-restart").inheritIO().start();
        check(process.waitFor() == 0, "saved record and completed status visible after fresh JVM restart");
    }
    private static void verifyRecordVisibleAfterRestart() throws Exception {
        RumahSakit rs = RumahSakit.getInstance(); rs.inisialisasiSistem();
        List<RiwayatKunjungan> history = rs.ambilRiwayatKunjunganPasien("9000000000000311");
        if (history.stream().noneMatch(h -> h.memilikiRekamMedis() && "Diagnosis uji".equals(h.getDiagnosis())
                && h.getStatus() == StatusAntrian.SELESAI)) throw new AssertionError("saved medical record not visible after restart");
        System.out.println("PASS: persisted medical record visible after fresh JVM restart");
        List<model.TiketFarmasi> pharmacy=rs.ambilAntreanFarmasi(java.time.LocalDate.now().plusDays(1));
        if(pharmacy.size()!=2 || !pharmacy.get(0).getStatus().equals("SUDAH_DIAMBIL")
                || rs.ambilItemResepFarmasi(pharmacy.get(0).getIdTiket()).isEmpty())
            throw new AssertionError("prescription or pharmacy ticket not visible after restart");
        System.out.println("PASS: prescription items and pharmacy tickets visible after fresh JVM restart");
    }
    private static void expectInvalid(Throwing action, String label) throws Exception {
        try { action.run(); throw new AssertionError(label); } catch (IllegalArgumentException e) { passed++; System.out.println("PASS: " + label); }
    }
    private static void expectIllegalState(Throwing action, String label) throws Exception {
        try { action.run(); throw new AssertionError(label); } catch (IllegalStateException e) { passed++; System.out.println("PASS: " + label); }
    }
    private static void expectSql(Throwing action, String label) throws Exception {
        try { action.run(); throw new AssertionError(label); } catch (SQLException e) { passed++; System.out.println("PASS: " + label); }
    }
    private static void check(boolean ok, String label) { if (!ok) throw new AssertionError(label); passed++; System.out.println("PASS: " + label); }
    private interface Throwing { void run() throws Exception; }
}
