package model;

import java.time.LocalDate;

/** Ringkasan tiket antrean apotek untuk daftar pelayanan. */
public final class TiketFarmasi {
    private final int idTiket, idResep, nomor;
    private final LocalDate tanggal;
    private final String status, namaPasien, nik;

    /**
     * Membuat ringkasan tiket farmasi dari data antrean dan pasien.
     *
     * @param idTiket ID tiket farmasi
     * @param idResep ID resep terkait
     * @param nomor nomor antrean farmasi
     * @param tanggal tanggal antrean
     * @param status status tiket farmasi
     * @param namaPasien nama pasien
     * @param nik NIK pasien
     */
    public TiketFarmasi(int idTiket,int idResep,int nomor,LocalDate tanggal,String status,String namaPasien,String nik) {
        this.idTiket=idTiket; this.idResep=idResep; this.nomor=nomor; this.tanggal=tanggal;
        this.status=status; this.namaPasien=namaPasien; this.nik=nik;
    }
    /**
     * Mengambil ID tiket farmasi.
     * @return ID tiket
     */
    public int getIdTiket(){return idTiket;}
    /**
     * Mengambil ID resep terkait.
     * @return ID resep
     */
    public int getIdResep(){return idResep;}
    /**
     * Mengambil nomor antrean farmasi.
     * @return nomor tiket
     */
    public int getNomor(){return nomor;}
    /**
     * Mengambil tanggal antrean.
     * @return tanggal tiket
     */
    public LocalDate getTanggal(){return tanggal;}
    /**
     * Mengambil status tiket.
     * @return status farmasi
     */
    public String getStatus(){return status;}
    /**
     * Mengambil nama pasien.
     * @return nama pasien
     */
    public String getNamaPasien(){return namaPasien;}
    /**
     * Mengambil NIK pasien.
     * @return NIK pasien
     */
    public String getNik(){return nik;}
    /**
     * Membuat kode tampilan tiket farmasi.
     * @return kode format F-xxx
     */
    public String getKode(){return String.format("F-%03d",nomor);}
}
