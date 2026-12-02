package view;

import controller.Layanan;
import model.*;
import java.awt.*;
import java.text.*;
import java.time.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import static view.Tema.*;

public final class Jendela extends JFrame {
    private final Layanan layanan;
    private final JPanel isi = new JPanel(new CardLayout());
    private final JLabel judul = new JLabel();
    private final Map<String,JButton> menu = new LinkedHashMap<>();
    private LocalDate hari = LocalDate.now();
    private Lapangan pilihan;
    private int jamPilihan = 8;
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private static final String[] JENIS = {"Futsal","Badminton","Basket"};

    public Jendela(Layanan layanan) {
        super("Reservasi Lapangan Olahraga");
        this.layanan = layanan;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100,700);
        setMinimumSize(new Dimension(760,520));
        setLocationRelativeTo(null);
        login();
    }
    private JPanel panel(LayoutManager tata) {
        JPanel p = new JPanel(tata);
        p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        return p;
    }
    private JButton tombol(String nama, Color warna, Runnable aksi) {
        JButton t = new JButton(nama);
        t.setBackground(warna);
        t.setForeground(warna.equals(UTAMA) || warna.equals(MERAH) || warna.equals(NAV) ? PUTIH : TEKS);
        t.setFocusPainted(false);
        t.addActionListener(e -> {
            try { aksi.run(); }
            catch (RuntimeException gagal) { JOptionPane.showMessageDialog(this,gagal.getMessage(),"Periksa masukan",JOptionPane.ERROR_MESSAGE); }
        });
        return t;
    }
    private boolean yakin(String pesan) {
        return JOptionPane.showConfirmDialog(this,pesan,"Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    private void login() { login(""); }
    private void login(String username) {
        JPanel dasar = new JPanel(new GridBagLayout());
        dasar.setBackground(LATAR);
        JPanel kartu = panel(new GridLayout(0,1,8,8));
        JLabel nama = new JLabel("Reservasi Lapangan Olahraga");
        nama.setFont(nama.getFont().deriveFont(Font.BOLD,20f));
        kartu.add(nama);
        JTextField akun = new JTextField(username,24);
        JPasswordField sandi = new JPasswordField();
        JComboBox<String> peran = new JComboBox<>(new String[]{"Mahasiswa","Admin"});
        bidang(kartu,"Username",akun);
        bidang(kartu,"Kata sandi",sandi);
        bidang(kartu,"Peran",peran);
        JButton masuk = tombol("Masuk",UTAMA,() -> {
            layanan.masuk(akun.getText().strip(),new String(sandi.getPassword()),(String)peran.getSelectedItem());
            utama();
        });
        kartu.add(masuk);
        kartu.add(tombol("Daftar",SEKUNDER,this::pendaftaran));
        dasar.add(kartu);
        setContentPane(dasar);
        getRootPane().setDefaultButton(masuk);
        revalidate();
        repaint();
    }
    private void pendaftaran() {
        JPanel dasar = new JPanel(new GridBagLayout());
        dasar.setBackground(LATAR);
        JPanel kartu = panel(new GridLayout(0,1,8,8));
        JLabel judulDaftar = new JLabel("Daftar akun mahasiswa");
        judulDaftar.setFont(judulDaftar.getFont().deriveFont(Font.BOLD,20f));
        kartu.add(judulDaftar);
        JTextField akun = new JTextField(24);
        JPasswordField sandi = new JPasswordField(), konfirmasi = new JPasswordField();
        bidang(kartu,"Username",akun);
        bidang(kartu,"Kata sandi",sandi);
        bidang(kartu,"Konfirmasi kata sandi",konfirmasi);
        JButton buat = tombol("Buat akun",UTAMA,() -> {
            String nama = akun.getText().strip();
            layanan.daftar(nama,new String(sandi.getPassword()),new String(konfirmasi.getPassword()));
            login(nama);
            JOptionPane.showMessageDialog(this,"Akun mahasiswa berhasil dibuat. Silakan masuk.");
        });
        kartu.add(buat);
        kartu.add(tombol("Kembali ke login",SEKUNDER,this::login));
        dasar.add(kartu);
        setContentPane(dasar);
        getRootPane().setDefaultButton(buat);
        revalidate();
        repaint();
    }
    private void bidang(JPanel p, String nama, JComponent komponen) {
        JLabel label = new JLabel(nama);
        label.setLabelFor(komponen);
        p.add(label);
        p.add(komponen);
    }
    private void utama() {
        getRootPane().setDefaultButton(null);
        JPanel dasar = new JPanel(new BorderLayout());
        JPanel kiri = panel(new BorderLayout());
        kiri.setPreferredSize(new Dimension(200,0));
        kiri.setBackground(NAV);
        JPanel daftar = new JPanel(new GridLayout(0,1,8,8));
        daftar.setOpaque(false);
        menu.clear();
        List<String> nama = new ArrayList<>(List.of("Jadwal","Pesan Lapangan","Riwayat"));
        if (layanan.pengguna() instanceof Admin) nama.addAll(List.of("Kelola Lapangan","Semua Pesanan","Laporan"));
        for (String n : nama) {
            JButton t = tombol(n,NAV,() -> buka(n));
            menu.put(n,t);
            daftar.add(t);
        }
        kiri.add(daftar,BorderLayout.NORTH);
        kiri.add(tombol("Keluar",NAV,() -> {
            layanan.keluar();
            pilihan = null;
            hari = LocalDate.now();
            jamPilihan = 8;
            isi.removeAll();
            login();
        }),BorderLayout.SOUTH);
        dasar.add(kiri,BorderLayout.WEST);
        JPanel kanan = new JPanel(new BorderLayout());
        JPanel kepala = panel(new BorderLayout());
        kepala.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,GARIS),kepala.getBorder()));
        judul.setFont(judul.getFont().deriveFont(Font.BOLD,20f));
        kepala.add(judul);
        JLabel akun = new JLabel(layanan.pengguna().getNama());
        akun.setForeground(REDUP);
        kepala.add(akun,BorderLayout.EAST);
        kanan.add(kepala,BorderLayout.NORTH);
        isi.setBackground(LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
        kanan.add(isi);
        dasar.add(kanan);
        setContentPane(dasar);
        buka("Jadwal");
    }
    private void buka(String nama) {
        judul.setText(nama);
        menu.forEach((n,t) -> t.setBackground(n.equals(nama)? UTAMA : NAV));
        JPanel halaman = switch (nama) {
            case "Jadwal" -> jadwal();
            case "Pesan Lapangan" -> formulir();
            case "Kelola Lapangan" -> kelola();
            case "Laporan" -> laporan();
            default -> riwayat(nama.equals("Semua Pesanan"));
        };
        for (Component lama : isi.getComponents()) if (nama.equals(lama.getName())) isi.remove(lama);
        halaman.setName(nama);
        isi.add(halaman,nama);
        ((CardLayout)isi.getLayout()).show(isi,nama);
        revalidate();
        repaint();
    }
    private JSpinner tanggal(LocalDate nilai) {
        Date awal = Date.from(nilai.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner s = new JSpinner(new SpinnerDateModel(awal,null,null,Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(s,"yyyy-MM-dd");
        editor.getFormat().setLenient(false);
        s.setEditor(editor);
        return s;
    }
    private Object nilai(JSpinner s) {
        try { s.commitEdit(); return s.getValue(); }
        catch (ParseException gagal) { throw new IllegalArgumentException("Format masukan salah. Periksa angka atau tanggal (yyyy-MM-dd)."); }
    }
    private LocalDate bacaTanggal(JSpinner s) {
        return ((Date)nilai(s)).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    private JPanel jadwal() {
        JPanel p = panel(new BorderLayout(8,8));
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JSpinner tanggal = tanggal(hari);
        bidang(atas,"Tanggal",tanggal);
        atas.add(tombol("Tampilkan",UTAMA,() -> {
            hari = bacaTanggal(tanggal);
            pilihan = null;
            buka("Jadwal");
        }));
        p.add(atas,BorderLayout.NORTH);
        List<Lapangan> daftar = layanan.lapangan();
        JPanel grid = new JPanel(new GridLayout(0,daftar.size()+1,4,4));
        grid.add(new JLabel("Jam mulai"));
        for (Lapangan l : daftar) grid.add(new JLabel(l.getNama(),SwingConstants.CENTER));
        for (int jam=8; jam<22; jam++) {
            int mulai = jam;
            grid.add(new JLabel("%02d.00".formatted(jam)));
            for (Lapangan l : daftar) {
                boolean lewat = hari.atTime(jam,0).isBefore(LocalDateTime.now());
                boolean terisi = layanan.bentrok(l.getId(),hari,jam,1,null);
                JButton sel = tombol(terisi?"Terisi":lewat?"Tutup":"Kosong",terisi?TERISI:lewat?TUTUP:
                    l==pilihan && jam==jamPilihan?PILIH:KOSONG,() -> {
                    pilihan = l;
                    jamPilihan = mulai;
                    buka("Pesan Lapangan");
                });
                sel.setEnabled(!lewat && !terisi);
                grid.add(sel);
            }
        }
        p.add(new JScrollPane(grid));
        return p;
    }
    private JPanel formulir() {
        JPanel p = panel(new BorderLayout());
        JPanel f = new JPanel(new GridLayout(0,2,8,10));
        JComboBox<Lapangan> daftar = new JComboBox<>(layanan.lapangan().toArray(Lapangan[]::new));
        if (layanan.lapangan().contains(pilihan)) daftar.setSelectedItem(pilihan);
        JSpinner tanggal = tanggal(hari);
        JSpinner mulai = new JSpinner(new SpinnerNumberModel(jamPilihan,8,21,1));
        JSpinner durasi = new JSpinner(new SpinnerNumberModel(1,1,14,1));
        bidang(f,"Lapangan",daftar);
        bidang(f,"Tanggal",tanggal);
        bidang(f,"Jam mulai",mulai);
        bidang(f,"Durasi (jam)",durasi);
        JLabel biaya = new JLabel();
        bidang(f,"Total setelah diskon",biaya);
        Runnable hitung = () -> {
            Lapangan l = (Lapangan)daftar.getSelectedItem();
            if (l == null) { biaya.setText("Belum ada lapangan"); return; }
            int jam = (int)durasi.getValue();
            long bruto = l.hitungTarif(jam);
            biaya.setText(RUPIAH.format(bruto-new DiskonDurasi().potongan(bruto,jam,layanan.pengguna())
                -new DiskonMember().potongan(bruto,jam,layanan.pengguna())));
        };
        hitung.run();
        daftar.addActionListener(e -> hitung.run());
        durasi.addChangeListener(e -> hitung.run());
        f.add(new JLabel());
        f.add(tombol("Buat pesanan",UTAMA,() -> {
            LocalDate ketika = bacaTanggal(tanggal);
            int awal = (int)nilai(mulai), lama = (int)nilai(durasi);
            if (yakin("Pesan lapangan selama "+lama+" jam dengan total "+biaya.getText()+"?")) {
                Reservasi r = layanan.pesan((Lapangan)daftar.getSelectedItem(),ketika,awal,lama);
                hari = ketika;
                struk(r);
                buka("Riwayat");
            }
        }));
        p.add(f,BorderLayout.NORTH);
        return p;
    }
    private void struk(Reservasi r) {
        JOptionPane.showMessageDialog(this, """
            Nomor pesanan: %s
            Pemesan: %s
            Lapangan: %s
            Tanggal: %s   |   %02d.00–%02d.00
            Tarif: %s × %d jam
            Diskon durasi: %s
            Diskon member: %s
            Total: %s
            Status: %s""".formatted(r.getId(),r.getPemilik(),r.getNamaLapangan(),r.getTanggal(),r.getMulai(),
                r.getMulai()+r.getDurasi(),RUPIAH.format(r.getTarif()),r.getDurasi(),RUPIAH.format(r.getDiskonDurasi()),
                RUPIAH.format(r.getDiskonMember()),RUPIAH.format(r.getTotal()),r.getStatus()),"Struk reservasi",JOptionPane.INFORMATION_MESSAGE);
    }
    private JTable tabel(String[] kolom, Object[][] data) {
        DefaultTableModel model = new DefaultTableModel(data,kolom) {
            public boolean isCellEditable(int baris,int indeks) { return false; }
            public Class<?> getColumnClass(int indeks) { return data.length==0?Object.class:data[0][indeks].getClass(); }
        };
        JTable t = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer perender,int baris,int indeks) {
                Component sel = super.prepareRenderer(perender,baris,indeks);
                sel.setBackground(isRowSelected(baris)?SOROT:baris%2==0?PUTIH:SELANG);
                Object nilai = getValueAt(baris,indeks);
                sel.setForeground(nilai==Status.Dikonfirmasi?HIJAU:nilai==Status.Menunggu?JINGGA:nilai==Status.Dibatalkan?MERAH:TEKS);
                return sel;
            }
        };
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFont(t.getFont().deriveFont(12f));
        t.setRowHeight(28);
        return t;
    }
    private int baris(JTable t) {
        if (t.getSelectedRow()<0) throw new IllegalArgumentException("Pilih satu baris terlebih dahulu.");
        return t.convertRowIndexToModel(t.getSelectedRow());
    }
    private JPanel riwayat(boolean semua) {
        JPanel p = panel(new BorderLayout(8,8));
        List<Reservasi> daftar = layanan.riwayat(semua);
        Object[][] data = daftar.stream().map(r -> new Object[]{r.getPemilik(),r.getNamaLapangan(),r.getTanggal(),
            r.getMulai(),r.getDurasi(),r.getTotal(),r.getStatus()}).toArray(Object[][]::new);
        JTable t = tabel(new String[]{"Pemesan","Lapangan","Tanggal","Jam","Durasi","Total (Rp)","Status"},data);
        p.add(new JScrollPane(t));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(tombol("Lihat struk",SEKUNDER,() -> struk(daftar.get(baris(t)))));
        JComboBox<Status> status = new JComboBox<>(Status.values());
        if (semua) aksi.add(status);
        aksi.add(tombol(semua?"Ubah status":"Batalkan pesanan",semua?UTAMA:MERAH,() -> {
            Reservasi r = daftar.get(baris(t));
            Status baru = semua?(Status)status.getSelectedItem():Status.Dibatalkan;
            if (yakin("Ubah status pesanan menjadi "+baru+"?")) {
                layanan.status(r,baru);
                buka(semua?"Semua Pesanan":"Riwayat");
            }
        }));
        p.add(aksi,BorderLayout.SOUTH);
        return p;
    }
    private JPanel kelola() {
        JPanel p = panel(new BorderLayout(8,8));
        List<Lapangan> daftar = layanan.lapangan();
        JTable t = tabel(new String[]{"Nama","Jenis","Tarif per jam (Rp)"},daftar.stream()
            .map(l -> new Object[]{l.getNama(),l.jenis(),l.getTarif()}).toArray(Object[][]::new));
        p.add(new JScrollPane(t));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(tombol("Tambah",UTAMA,() -> sunting(null)));
        aksi.add(tombol("Ubah",SEKUNDER,() -> sunting(daftar.get(baris(t)))));
        aksi.add(tombol("Hapus",MERAH,() -> {
            Lapangan l = daftar.get(baris(t));
            if (yakin("Hapus "+l.getNama()+"?")) { layanan.hapus(l); buka("Kelola Lapangan"); }
        }));
        p.add(aksi,BorderLayout.SOUTH);
        return p;
    }
    private void sunting(Lapangan l) {
        JPanel f = panel(new GridLayout(0,2,8,8));
        JTextField nama = new JTextField(l==null?"":l.getNama(),18);
        JComboBox<String> jenis = new JComboBox<>(JENIS);
        if (l!=null) jenis.setSelectedItem(l.jenis());
        JTextField tarif = new JTextField(l==null?"":String.valueOf(l.getTarif()));
        bidang(f,"Nama lapangan",nama);
        bidang(f,"Jenis",jenis);
        bidang(f,"Tarif per jam (Rp)",tarif);
        if (JOptionPane.showConfirmDialog(this,f,"Data lapangan",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        int harga;
        try { harga = Integer.parseInt(tarif.getText().strip()); }
        catch (NumberFormatException gagal) { throw new IllegalArgumentException("Tarif harus berupa angka rupiah bulat."); }
        layanan.simpan(Lapangan.buat(l==null?UUID.randomUUID().toString():l.getId(),nama.getText(),(String)jenis.getSelectedItem(),harga));
        buka("Kelola Lapangan");
    }
    private JPanel laporan() {
        JPanel p = panel(new BorderLayout());
        JPanel f = new JPanel(new GridLayout(0,2,8,10));
        JSpinner tanggal = tanggal(hari);
        bidang(f,"Tanggal pemakaian",tanggal);
        JLabel harian = new JLabel(), bulanan = new JLabel();
        Runnable muat = () -> {
            LocalDate d = bacaTanggal(tanggal);
            harian.setText(RUPIAH.format(layanan.pendapatan(d,false)));
            bulanan.setText(RUPIAH.format(layanan.pendapatan(d,true)));
        };
        bidang(f,"Pendapatan harian",harian);
        bidang(f,"Pendapatan bulanan",bulanan);
        f.add(new JLabel("Hanya pesanan dikonfirmasi"));
        f.add(tombol("Tampilkan rekap",UTAMA,muat));
        muat.run();
        p.add(f,BorderLayout.NORTH);
        return p;
    }
}
