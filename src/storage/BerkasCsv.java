package storage;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import model.*;

public final class BerkasCsv implements Penyimpanan {
    private final Path folder;

    public BerkasCsv(Path folder) { this.folder = folder; }

    private List<String[]> baca(String nama) {
        Path berkas = folder.resolve(nama);
        try {
            return Files.readAllLines(berkas).stream().map(baris -> baris.split(";", -1)).toList();
        } catch (NoSuchFileException kosong) {
            return List.of();
        } catch (IOException gagal) { throw new UncheckedIOException(gagal); }
    }
    private void tulis(String nama, List<String> baris) {
        try {
            Files.createDirectories(folder);
            Path sementara = Files.createTempFile(folder, "simpan", ".tmp");
            try {
                Files.write(sementara, baris);
                Files.move(sementara, folder.resolve(nama), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(sementara); }
        } catch (IOException gagal) { throw new UncheckedIOException(gagal); }
    }
    public Map<String,Sandi> bacaAkun() {
        Map<String,Sandi> akun = new LinkedHashMap<>();
        for (String[] baris : baca("akun.csv")) akun.put(baris[0], Sandi.baca(baris[1]));
        return akun;
    }
    public void simpanAkun(Map<String,Sandi> akun) {
        tulis("akun.csv", akun.entrySet().stream()
            .map(entri -> entri.getKey() + ";" + entri.getValue().enkode()).toList());
    }
    public List<Lapangan> bacaLapangan() {
        if (Files.notExists(folder.resolve("lapangan.csv"))) {
            List<Lapangan> awal = List.of(new LapanganFutsal("F1","Arena Futsal",100000),
                new LapanganBasket("B1","Arena Basket",80000), new LapanganBadminton("T1","Arena Badminton",50000));
            simpanLapangan(awal);
        }
        return baca("lapangan.csv").stream().map(b -> Lapangan.buat(b[0], b[1], b[2], Integer.parseInt(b[3]))).toList();
    }
    public List<Reservasi> bacaReservasi() {
        return baca("reservasi.csv").stream().map(b -> new Reservasi(b[0], b[1], b[2], b[3], LocalDate.parse(b[4]),
            Integer.parseInt(b[5]), Integer.parseInt(b[6]), Integer.parseInt(b[7]), Long.parseLong(b[8]),
            Long.parseLong(b[9]), Status.valueOf(b[10]))).toList();
    }
    public void simpanLapangan(Collection<Lapangan> daftar) {
        tulis("lapangan.csv", daftar.stream().map(l -> String.join(";", l.getId(), l.getNama(), l.jenis(), ""+l.getTarif())).toList());
    }
    public void simpanReservasi(Collection<Reservasi> daftar) {
        tulis("reservasi.csv", daftar.stream().map(r -> String.join(";", r.getId(), r.getPemilik(), r.getIdLapangan(),
            r.getNamaLapangan(), r.getTanggal().toString(), ""+r.getMulai(), ""+r.getDurasi(), ""+r.getTarif(),
            ""+r.getDiskonDurasi(), ""+r.getDiskonMember(), r.getStatus().name())).toList());
    }
}
