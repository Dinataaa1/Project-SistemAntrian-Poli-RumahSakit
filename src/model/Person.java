package model;

/**
 * Superclass abstrak yang merepresentasikan entitas individu (orang) di lingkungan rumah sakit.
 * Menerapkan prinsip Abstraction, Inheritance, dan Encapsulation dalam OOP.
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public abstract class Person {
    protected String id; // NIK untuk Pasien, NIP untuk Dokter
    protected String nama;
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

    public String getId() {
        return id;
    }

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

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        if (gender == null) {
            throw new IllegalArgumentException("Gender tidak boleh null!");
        }
        this.gender = gender;
    }

    /**
     * Metode abstrak untuk mendeskripsikan peran/identitas orang dalam sistem.
     * Menerapkan prinsip Polymorphism.
     */
    public abstract String getDeskripsiPeran();
}
