package model;

/**
 * Representasi jenis kelamin.
 */
public enum Gender {
    /** Jenis kelamin laki-laki. */
    LAKI_LAKI("Laki-laki"),
    /** Jenis kelamin perempuan. */
    PEREMPUAN("Perempuan");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    /**
     * Mengambil label jenis kelamin untuk tampilan.
     *
     * @return label berbahasa Indonesia
     */
    public String getLabel() {
        return label;
    }

    /**
     * Konversi string ke Gender.
     * Tidak lagi menggunakan default fallback ke LAKI_LAKI untuk input tidak valid.
     *
     * @param text string input ("Laki-laki", "Perempuan", "L", "P", "LAKI_LAKI", "PEREMPUAN")
     * @return Gender yang sesuai
     * @throws IllegalArgumentException jika input null, kosong, atau tidak dikenali
     */
    public static Gender fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis kelamin tidak boleh kosong!");
        }
        String clean = text.trim();
        for (Gender g : Gender.values()) {
            if (g.label.equalsIgnoreCase(clean) || g.name().equalsIgnoreCase(clean)) {
                return g;
            }
        }
        if (clean.equalsIgnoreCase("L")) return LAKI_LAKI;
        if (clean.equalsIgnoreCase("P")) return PEREMPUAN;

        throw new IllegalArgumentException("Jenis kelamin tidak valid: '" + text + "'. Pilihan yang valid: Laki-laki atau Perempuan.");
    }

    @Override
    public String toString() {
        return label;
    }
}
