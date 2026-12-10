package model;

/**
 * Menyimpan data dokter penanggung jawab sebuah poli.
 * Merupakan subclass dari {@link Person} (Inheritance).
 *
 * @author Ragil Rohmat Dinata, Irtadho Zainul Falah, Prinsa Daffa Nanda A
 * @version 2.1
 */
public class Dokter extends Person {
    private String spesialis;

    /**
     * Membuat objek dokter baru lengkap dengan enum Gender.
     *
     * @param namaDokter nama dokter beserta gelar
     * @param spesialis  bidang spesialisasi dokter
     * @param nip        Nomor Induk Pegawai dokter
     * @param gender     jenis kelamin dokter
     */
    public Dokter(String namaDokter, String spesialis, String nip, Gender gender) {
        super(nip, namaDokter, gender);
        validasiNip(nip);
        setSpesialis(spesialis);
    }

    /**
     * Memvalidasi bahwa NIP dokter berisi tepat 18 digit ASCII.
     *
     * @param nip NIP yang akan divalidasi
     * @throws IllegalArgumentException jika NIP tidak terdiri dari 18 digit
     */
    public static void validasiNip(String nip) {
        if (nip == null || !nip.matches("[0-9]{18}")) {
            throw new IllegalArgumentException("NIP harus terdiri dari tepat 18 digit angka (0-9)!");
        }
    }

    /**
     * Constructor praktis dokter tanpa parameter gender eksplisit (default Laki-laki).
     *
     * @param namaDokter nama dokter beserta gelar
     * @param spesialis  bidang spesialisasi dokter
     * @param nip        Nomor Induk Pegawai dokter
     */
    public Dokter(String namaDokter, String spesialis, String nip) {
        this(namaDokter, spesialis, nip, Gender.LAKI_LAKI);
    }

    /**
     * Mengambil nama dokter (alias getNama()).
     *
     * @return nama dokter
     */
    public String getNamaDokter() {
        return getNama();
    }

    /**
     * Mengambil spesialisasi dokter.
     *
     * @return spesialisasi dokter
     */
    public String getSpesialis() {
        return spesialis;
    }

    /**
     * Mengubah bidang spesialisasi dokter.
     *
     * @param spesialis spesialisasi baru yang tidak null atau kosong
     * @throws IllegalArgumentException jika spesialisasi null atau kosong
     */
    public void setSpesialis(String spesialis) {
        if (spesialis == null || spesialis.trim().isEmpty()) {
            throw new IllegalArgumentException("Bidang spesialis dokter wajib diisi!");
        }
        this.spesialis = spesialis.trim();
    }

    /**
     * Mengambil NIP dokter (alias getId()).
     *
     * @return NIP dokter
     */
    public String getNip() {
        return getId();
    }

    @Override
    public String getDeskripsiPeran() {
        return "Dokter Penanggung Jawab [" + getSpesialis() + ", NIP: " + getNip() + "]";
    }
}
