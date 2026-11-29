package antrian;

/**
 * Status siklus hidup antrean pasien di poliklinik.
 */
public enum StatusAntrian {
    MENUNGGU("Menunggu"),
    SEDANG_DIPERIKSA("Sedang Diperiksa"),
    SELESAI("Selesai"),
    BATAL("Batal");

    private final String label;

    StatusAntrian(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Konversi teks status ke Enum StatusAntrian.
     *
     * @param text string status
     * @return StatusAntrian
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

    @Override
    public String toString() {
        return label;
    }
}
