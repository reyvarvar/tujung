package model;

public final class DiskonDurasi implements Diskon {
    @Override public long potongan(long bruto, int durasi, User pengguna) {
        return durasi >= 2 ? bruto * 10 / 100 : 0;
    }
}
