package model;

public final class Mahasiswa extends User {
    private boolean member;
    public Mahasiswa(String nama, String sandi, boolean member) {
        super(nama, sandi);
        setMember(member);
    }
    public Mahasiswa(String nama, Sandi sandi) { super(nama, sandi); }
    public void setMember(boolean member) { this.member = member; }
    @Override public boolean member() { return member; }
}
