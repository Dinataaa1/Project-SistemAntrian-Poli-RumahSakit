package model;

/** Satu item yang ditulis pada resep; bukan catatan stok/inventaris. */
public final class ResepItem {
    private final String namaObat, dosis, frekuensi, instruksi;
    private final int jumlah;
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
    public String getNamaObat() { return namaObat; }
    public String getDosis() { return dosis; }
    public String getFrekuensi() { return frekuensi; }
    public int getJumlah() { return jumlah; }
    public String getInstruksi() { return instruksi; }
}
