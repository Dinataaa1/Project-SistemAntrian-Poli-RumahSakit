package antrian;

/**
 * Status siklus hidup antrean pasien di poliklinik.
 */
public enum StatusAntrian {
    /** Pasien menunggu dipanggil. */
    MENUNGGU("Menunggu"),
    /** Pasien sudah dipanggil dan sedang diperiksa. */
    SEDANG_DIPERIKSA("Sedang Diperiksa"),
    /** Pemeriksaan pasien telah selesai. */
    SELESAI("Selesai"),
    /** Tiket antrean telah dibatalkan. */
    BATAL("Batal");

    private final String label;

    StatusAntrian(String label) {
        this.label = label;
    }

    /**
     * Mengambil label status untuk ditampilkan kepada pengguna.
     *
     * @return label status berbahasa Indonesia
     */
    public String getLabel() {
        return label;
    }

    /**
     * Mengonversi teks status ke enum. Nilai null atau yang tidak dikenal
     * menggunakan status MENUNGGU.
     *
     * @param text string status
     * @return status yang sesuai, atau MENUNGGU sebagai fallback
     */
    public static StatusAntrian fromString(String text) {
        if (text != null) {
            String clean = text.trim();
            for (StatusAntrian s : StatusAntrian.values()) {
                if (s.label.equalsIgnoreCase(clean) || s.name().equalsIgnoreCase(clean)) {
                    return s;
                }
            }
            if (clean.equalsIgnoreCase("Sedang Dipanggil")) {
                return SEDANG_DIPERIKSA;
            }
        }
        return MENUNGGU;
    }

    /**
     * Mengambil label status sebagai representasi teks enum.
     *
     * @return label status berbahasa Indonesia
     */
    @Override
    public String toString() {
        return label;
    }
}
