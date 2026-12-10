package model;

/**
 * Superclass abstrak yang merepresentasikan entitas individu (orang) di lingkungan rumah sakit.
 * Menerapkan prinsip Abstraction, Inheritance, dan Encapsulation dalam OOP.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public abstract class Person {
    /** NIK pasien atau NIP dokter; nilainya tidak dapat diubah setelah objek dibuat. */
    protected String id; // NIK untuk Pasien, NIP untuk Dokter
    /** Nama lengkap individu. */
    protected String nama;
    /** Jenis kelamin individu. */
    protected Gender gender;

    /**
     * Constructor Person dengan validasi ketat untuk menjaga integritas data (Encapsulation).
     *
     * @param id     identifikasi unik (NIK/NIP), tidak boleh null atau kosong
     * @param nama   nama lengkap, tidak boleh null atau kosong
     * @param gender jenis kelamin (Gender), tidak boleh null
     */
    public Person(String id, String nama, Gender gender) {
        setId(id);
        setNama(nama);
        setGender(gender);
    }

    /**
     * Mengambil NIK atau NIP individu.
     *
     * @return identitas unik
     */
    public String getId() {
        return id;
    }

    /**
     * Mengatur identitas saat objek dibuat; identitas yang sudah ditetapkan tidak dapat diganti.
     *
     * @param id NIK atau NIP
     * @throws IllegalArgumentException jika identitas null atau kosong
     * @throws IllegalStateException jika mencoba mengganti identitas yang sudah ditetapkan
     */
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID/Nomor identitas tidak boleh kosong!");
        }
        String idBersih = id.trim();
        if (this.id != null && !this.id.equals(idBersih)) {
            throw new IllegalStateException("NIK/NIP tidak dapat diubah setelah objek dibuat.");
        }
        this.id = idBersih;
    }

    /**
     * Mengambil nama individu.
     *
     * @return nama lengkap
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengatur nama individu.
     *
     * @param nama nama lengkap yang tidak null atau kosong
     * @throws IllegalArgumentException jika nama null atau kosong
     */
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    /**
     * Mengambil jenis kelamin individu.
     *
     * @return jenis kelamin
     */
    public Gender getGender() {
        return gender;
    }

    /**
     * Mengatur jenis kelamin individu.
     *
     * @param gender jenis kelamin yang tidak null
     * @throws IllegalArgumentException jika gender null
     */
    public void setGender(Gender gender) {
        if (gender == null) {
            throw new IllegalArgumentException("Gender tidak boleh null!");
        }
        this.gender = gender;
    }

    /**
     * Metode abstrak untuk mendeskripsikan peran/identitas orang dalam sistem.
     * Menerapkan prinsip Polymorphism.
     *
     * @return deskripsi peran sesuai jenis individu
     */
    public abstract String getDeskripsiPeran();
}
