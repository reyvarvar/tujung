package model;

public final class LapanganBadminton extends Lapangan {
    public LapanganBadminton(String id, String nama, int tarif) { super(id, nama, tarif); }
    @Override public long hitungTarif(int durasi) { return (long) getTarif() * durasi; }
    @Override public String jenis() { return "Badminton"; }
}
