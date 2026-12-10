package model;

/** Satu item yang ditulis pada resep; bukan catatan stok/inventaris. */
public final class ResepItem {
    private final String namaObat, dosis, frekuensi, instruksi;
    private final int jumlah;

    /**
     * Membuat item resep obat.
     *
     * @param namaObat nama obat
     * @param dosis dosis obat
     * @param frekuensi aturan/frekuensi penggunaan
     * @param jumlah jumlah obat, antara 1 dan 1000
     * @param instruksi instruksi penggunaan
     * @throws IllegalArgumentException jika teks wajib kosong atau jumlah di luar batas
     */
    public ResepItem(String namaObat, String dosis, String frekuensi, int jumlah, String instruksi) {
        this.namaObat = wajib(namaObat, "Nama obat");
        this.dosis = wajib(dosis, "Dosis");
        this.frekuensi = wajib(frekuensi, "Aturan/frekuensi");
        this.instruksi = wajib(instruksi, "Instruksi penggunaan");
        if (jumlah < 1 || jumlah > 1000) throw new IllegalArgumentException("Jumlah obat harus antara 1 dan 1000.");
        this.jumlah = jumlah;
    }
    private static String wajib(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " wajib diisi.");
        return value.trim();
    }
    /**
     * Mengambil nama obat.
     * @return nama obat
     */
    public String getNamaObat() { return namaObat; }
    /**
     * Mengambil dosis obat.
     * @return dosis
     */
    public String getDosis() { return dosis; }
    /**
     * Mengambil frekuensi penggunaan.
     * @return aturan/frekuensi
     */
    public String getFrekuensi() { return frekuensi; }
    /**
     * Mengambil jumlah obat.
     * @return jumlah
     */
    public int getJumlah() { return jumlah; }
    /**
     * Mengambil instruksi penggunaan.
     * @return instruksi
     */
    public String getInstruksi() { return instruksi; }
}
