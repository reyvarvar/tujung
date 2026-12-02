package model;

public abstract class User {
    private final String nama;
    private final Sandi sandi;
    protected User(String nama, String sandi) { this(nama, Sandi.buat(sandi)); }
    protected User(String nama, Sandi sandi) { this.nama = nama; this.sandi = sandi; }
    public String getNama() { return nama; }
    public boolean cocok(String masukan) { return sandi.cocok(masukan); }
    public boolean member() { return false; }
}
