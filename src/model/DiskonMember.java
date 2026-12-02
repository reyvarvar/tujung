package model;

public final class DiskonMember implements Diskon {
    @Override public long potongan(long bruto, int durasi, User pengguna) {
        return pengguna.member() ? bruto * 5 / 100 : 0;
    }
}
