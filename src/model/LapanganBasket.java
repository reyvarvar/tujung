package model;

public final class LapanganBasket extends Lapangan {
    public LapanganBasket(String id, String nama, int tarif) { super(id, nama, tarif); }
    @Override public long hitungTarif(int durasi) { return (long) getTarif() * durasi; }
    @Override public String jenis() { return "Basket"; }
}
