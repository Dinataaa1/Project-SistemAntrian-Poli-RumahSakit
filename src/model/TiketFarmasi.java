package model;

import java.time.LocalDate;

/** Ringkasan tiket antrean apotek untuk daftar pelayanan. */
public final class TiketFarmasi {
    private final int idTiket, idResep, nomor;
    private final LocalDate tanggal;
    private final String status, namaPasien, nik;
    public TiketFarmasi(int idTiket,int idResep,int nomor,LocalDate tanggal,String status,String namaPasien,String nik) {
        this.idTiket=idTiket; this.idResep=idResep; this.nomor=nomor; this.tanggal=tanggal;
        this.status=status; this.namaPasien=namaPasien; this.nik=nik;
    }
    public int getIdTiket(){return idTiket;} public int getIdResep(){return idResep;}
    public int getNomor(){return nomor;} public LocalDate getTanggal(){return tanggal;}
    public String getStatus(){return status;} public String getNamaPasien(){return namaPasien;}
    public String getNik(){return nik;} public String getKode(){return String.format("F-%03d",nomor);}
}
