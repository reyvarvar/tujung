package storage;

import java.util.Collection;
import java.util.List;
import model.*;

public interface Penyimpanan {
    java.util.Map<String,Sandi> bacaAkun();
    void simpanAkun(java.util.Map<String,Sandi> akun);
    List<Lapangan> bacaLapangan();
    List<Reservasi> bacaReservasi();
    void simpanLapangan(Collection<Lapangan> daftar);
    void simpanReservasi(Collection<Reservasi> daftar);
}
