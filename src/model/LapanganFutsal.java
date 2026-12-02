package model;

public final class LapanganFutsal extends Lapangan {
    public LapanganFutsal(String id, String nama, int tarif) { super(id, nama, tarif); }
    @Override public long hitungTarif(int durasi) { return (long) getTarif() * durasi; }
    @Override public String jenis() { return "Futsal"; }
}
