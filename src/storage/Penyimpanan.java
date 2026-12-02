package storage;

import java.util.Collection;
import java.util.List;
import model.*;

public interface Penyimpanan {
    List<Lapangan> bacaLapangan();
    List<Reservasi> bacaReservasi();
    void simpanLapangan(Collection<Lapangan> daftar);
    void simpanReservasi(Collection<Reservasi> daftar);
}
