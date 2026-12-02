package model;

import java.time.LocalDate;

public final class Reservasi {
    private final String id, pemilik, idLapangan, namaLapangan;
    private final LocalDate tanggal;
    private final int mulai, durasi, tarif;
    private final long diskonDurasi, diskonMember;
    private Status status;

    public Reservasi(String id, String pemilik, String idLapangan, String namaLapangan,
                    LocalDate tanggal, int mulai, int durasi, int tarif,
                    long diskonDurasi, long diskonMember, Status status) {
        this.id = id;
        this.pemilik = pemilik;
        this.idLapangan = idLapangan;
        this.namaLapangan = namaLapangan;
        this.tanggal = tanggal;
        this.mulai = mulai;
        this.durasi = durasi;
        this.tarif = tarif;
        this.diskonDurasi = diskonDurasi;
        this.diskonMember = diskonMember;
        setStatus(status);
    }
    public String getId() { return id; }
    public String getPemilik() { return pemilik; }
    public String getIdLapangan() { return idLapangan; }
    public String getNamaLapangan() { return namaLapangan; }
    public LocalDate getTanggal() { return tanggal; }
    public int getMulai() { return mulai; }
    public int getDurasi() { return durasi; }
    public int getTarif() { return tarif; }
    public long getDiskonDurasi() { return diskonDurasi; }
    public long getDiskonMember() { return diskonMember; }
    public long getTotal() { return (long) tarif * durasi - diskonDurasi - diskonMember; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = java.util.Objects.requireNonNull(status); }
}
