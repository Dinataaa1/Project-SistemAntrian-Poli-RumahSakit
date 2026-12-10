package model;

/**
 * Menyimpan data identitas pasien.
 * Merupakan subclass dari {@link Person} (Inheritance).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public class Pasien extends Person {

    /**
     * Membuat objek pasien baru dengan enum Gender.
     *
     * @param nik    Nomor Induk Kependudukan pasien
     * @param nama   nama lengkap pasien
     * @param gender jenis kelamin pasien (Gender)
     */
    public Pasien(String nik, String nama, Gender gender) {
        super(nik, nama, gender);
    }

    /**
     * Overload constructor untuk kompatibilitas input berbasis String jenis kelamin.
     *
     * @param nik          Nomor Induk Kependudukan pasien
     * @param nama         nama lengkap pasien
     * @param jenisKelamin jenis kelamin pasien ("Laki-laki" atau "Perempuan")
     */
    public Pasien(String nik, String nama, String jenisKelamin) {
        this(nik, nama, Gender.fromString(jenisKelamin));
    }

    /**
     * Memastikan NIK berisi tepat 16 digit ASCII; validasi ini tidak memeriksa data Dukcapil.
     *
     * @param nik NIK yang akan divalidasi
     * @throws IllegalArgumentException jika NIK tidak terdiri dari 16 digit
     */
    public static void validasiNik(String nik) {
        if (nik == null || !nik.matches("[0-9]{16}")) {
            throw new IllegalArgumentException("NIK harus terdiri dari tepat 16 digit angka (0-9)!");
        }
    }

    /**
     * Mengambil NIK pasien (alias untuk getId()).
     *
     * @return NIK pasien
     */
    public String getNik() {
        return getId();
    }

    /**
     * Mengambil jenis kelamin pasien dalam bentuk teks.
     *
     * @return string jenis kelamin
     */
    public String getJenisKelamin() {
        return gender != null ? gender.getLabel() : "";
    }

    @Override
    public String getDeskripsiPeran() {
        return "Pasien Rumah Sakit [NIK: " + getId() + ", Nama: " + getNama() + "]";
    }
}
