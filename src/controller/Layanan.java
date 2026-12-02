package controller;

import java.time.*;
import java.util.*;
import model.*;
import storage.Penyimpanan;

public final class Layanan {
    private final Penyimpanan penyimpanan;
    private final HashMap<String,Lapangan> lapangan = new HashMap<>();
    private final ArrayList<Reservasi> pesanan;
    private final Map<String,Sandi> terdaftar;
    private final List<User> akun = new ArrayList<>(List.of(new Mahasiswa("mahasiswa","kampus123",false),
        new Mahasiswa("member","kampus123",true), new Admin("admin","admin123")));
    private User pengguna;

    public Layanan(Penyimpanan penyimpanan) {
        this.penyimpanan = penyimpanan;
        terdaftar = penyimpanan.bacaAkun();
        terdaftar.forEach((nama, sandi) -> akun.add(new Mahasiswa(nama, sandi)));
        for (Lapangan l : penyimpanan.bacaLapangan()) lapangan.put(l.getId(), l);
        pesanan = new ArrayList<>(penyimpanan.bacaReservasi());
    }
    public void daftar(String nama, String sandi, String konfirmasi) {
        String username = nama.strip();
        if (!username.matches("[A-Za-z0-9_.-]{1,40}"))
            throw new IllegalArgumentException("Gunakan 1–40 huruf, angka, titik, garis bawah, atau tanda hubung untuk username.");
        if (sandi.isBlank()) throw new IllegalArgumentException("Isi kata sandi.");
        if (!sandi.equals(konfirmasi)) throw new IllegalArgumentException("Konfirmasi kata sandi berbeda.");
        if (akun.stream().anyMatch(u -> u.getNama().equalsIgnoreCase(username)))
            throw new IllegalArgumentException("Username sudah digunakan.");
        Sandi sidik = Sandi.buat(sandi);
        Map<String,Sandi> salinan = new LinkedHashMap<>(terdaftar);
        salinan.put(username, sidik);
        penyimpanan.simpanAkun(salinan);
        terdaftar.put(username, sidik);
        akun.add(new Mahasiswa(username, sidik));
    }
    public User masuk(String nama, String sandi, String peran) {
        pengguna = akun.stream().filter(u -> u.getNama().equals(nama) && u.cocok(sandi)
            && u.getClass().getSimpleName().equals(peran)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Username, kata sandi, atau peran salah."));
        return pengguna;
    }
    public void keluar() { pengguna = null; }
    public User pengguna() {
        if (pengguna == null) throw new IllegalStateException("Silakan masuk dahulu.");
        return pengguna;
    }
    private void wajibAdmin() {
        if (!(pengguna() instanceof Admin)) throw new IllegalStateException("Akses khusus admin.");
    }
    public List<Lapangan> lapangan() {
        return lapangan.values().stream().sorted(Comparator.comparing(Lapangan::getNama)).toList();
    }
    public void simpan(Lapangan baru) {
        wajibAdmin();
        HashMap<String,Lapangan> salinan = new HashMap<>(lapangan);
        salinan.put(baru.getId(), baru);
        penyimpanan.simpanLapangan(salinan.values());
        lapangan.put(baru.getId(), baru);
    }
    public void hapus(Lapangan l) {
        wajibAdmin();
        if (pesanan.stream().anyMatch(r -> r.getIdLapangan().equals(l.getId()) && r.getStatus()!=Status.Dibatalkan
                && !r.getTanggal().isBefore(LocalDate.now())))
            throw new IllegalArgumentException("Lapangan memiliki pesanan aktif. Batalkan pesanan terlebih dahulu.");
        penyimpanan.simpanLapangan(lapangan.values().stream().filter(x -> !x.getId().equals(l.getId())).toList());
        lapangan.remove(l.getId());
    }
    public boolean bentrok(String id, LocalDate tanggal, int jam, int durasi, Reservasi kecuali) {
        return pesanan.stream().anyMatch(r -> r != kecuali && r.getStatus()!=Status.Dibatalkan
            && r.getIdLapangan().equals(id) && r.getTanggal().equals(tanggal)
            && jam < r.getMulai()+r.getDurasi() && r.getMulai() < jam+durasi);
    }
    public Reservasi pesan(Lapangan l, LocalDate tanggal, int jam, int durasi) {
        User u = pengguna();
        if (l == null || lapangan.get(l.getId()) != l) throw new IllegalArgumentException("Pilih lapangan yang tersedia.");
        if (tanggal == null || tanggal.isBefore(LocalDate.now())) throw new IllegalArgumentException("Pilih tanggal hari ini atau setelahnya.");
        if (jam < 8 || jam >= 22 || durasi <= 0 || durasi > 22-jam)
            throw new JamTidakValidException("Pilih durasi minimal 1 jam dalam rentang 08.00–22.00.");
        if (tanggal.atTime(jam,0).isBefore(LocalDateTime.now())) throw new JamTidakValidException("Jam mulai sudah lewat.");
        if (bentrok(l.getId(), tanggal, jam, durasi, null)) throw new JadwalBentrokException("Jadwal bertabrakan dengan pesanan lain.");
        long bruto = l.hitungTarif(durasi);
        Reservasi r = new Reservasi(UUID.randomUUID().toString(), u.getNama(), l.getId(), l.toString(), tanggal, jam,
            durasi, l.getTarif(), new DiskonDurasi().potongan(bruto,durasi,u), new DiskonMember().potongan(bruto,durasi,u), Status.Menunggu);
        ArrayList<Reservasi> salinan = new ArrayList<>(pesanan);
        salinan.add(r);
        penyimpanan.simpanReservasi(salinan);
        pesanan.add(r);
        return r;
    }
    public List<Reservasi> riwayat(boolean semua) {
        if (semua) wajibAdmin();
        String nama = pengguna().getNama();
        return pesanan.stream().filter(r -> semua || r.getPemilik().equals(nama))
            .sorted(Comparator.comparing(Reservasi::getTanggal).thenComparingInt(Reservasi::getMulai).reversed()).toList();
    }
    public void status(Reservasi r, Status baru) {
        if (!(pengguna() instanceof Admin) && !(r.getPemilik().equals(pengguna.getNama()) && baru == Status.Dibatalkan))
            throw new IllegalArgumentException("Anda hanya dapat membatalkan pesanan sendiri.");
        if (!pesanan.contains(r)) throw new IllegalArgumentException("Pesanan tidak ditemukan.");
        if (baru != Status.Dibatalkan && (!lapangan.containsKey(r.getIdLapangan()) ||
            bentrok(r.getIdLapangan(),r.getTanggal(),r.getMulai(),r.getDurasi(),r)))
            throw new JadwalBentrokException("Lapangan sudah dihapus atau jadwal sudah terisi.");
        Status lama = r.getStatus();
        r.setStatus(baru);
        try { penyimpanan.simpanReservasi(pesanan); }
        catch (RuntimeException gagal) { r.setStatus(lama); throw gagal; }
    }
    public long pendapatan(LocalDate tanggal, boolean bulanan) {
        wajibAdmin();
        return pesanan.stream().filter(r -> r.getStatus()==Status.Dikonfirmasi)
            .filter(r -> bulanan ? YearMonth.from(r.getTanggal()).equals(YearMonth.from(tanggal)) : r.getTanggal().equals(tanggal))
            .mapToLong(Reservasi::getTotal).sum();
    }
}
