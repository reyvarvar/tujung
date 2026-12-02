package model;

public abstract class Lapangan {
    private final String id;
    private String nama;
    private int tarif;
    protected Lapangan(String id, String nama, int tarif) {
        this.id = id;
        setNama(nama);
        setTarif(tarif);
    }
    public String getId() { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank() || nama.matches("(?s).*[;\\r\\n].*"))
            throw new IllegalArgumentException("Nama lapangan wajib diisi tanpa titik koma atau baris baru.");
        this.nama = nama.strip();
    }
    public int getTarif() { return tarif; }
    public void setTarif(int tarif) {
        if (tarif < 1) throw new IllegalArgumentException("Tarif harus lebih dari nol.");
        this.tarif = tarif;
    }
    public abstract long hitungTarif(int durasi);
    public abstract String jenis();
    public String toString() { return nama + " (" + jenis() + ")"; }
    public static Lapangan buat(String id, String nama, String jenis, int tarif) {
        return switch (jenis) {
            case "Futsal" -> new LapanganFutsal(id, nama, tarif);
            case "Badminton" -> new LapanganBadminton(id, nama, tarif);
            case "Basket" -> new LapanganBasket(id, nama, tarif);
            default -> throw new IllegalArgumentException("Jenis lapangan tidak dikenal.");
        };
    }
}
