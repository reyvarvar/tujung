package model;

public abstract class User {
    private final String nama;
    private final String sandi;
    protected User(String nama, String sandi) { this.nama = nama; this.sandi = sandi; }
    public String getNama() { return nama; }
    public boolean cocok(String masukan) { return sandi.equals(masukan); }
    public boolean member() { return false; }
}
