package view;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

public final class Tema {
    private Tema() {}
    public static final Color NAV = warna("1F2A44"), PUTIH = warna("FFFFFF"), UTAMA = warna("3B5BDB"),
        LATAR = warna("F4F6FA"), GARIS = warna("DDE2EC"), SEKUNDER = warna("E9ECEF"), TEKS = warna("212529"),
        REDUP = warna("6C757D"), MERAH = warna("E03131"), KOSONG = warna("D3F9D8"), TERISI = warna("FFC9C9"),
        PILIH = warna("A5D8FF"), TUTUP = warna("DEE2E6"), HIJAU = warna("2F9E44"), JINGGA = warna("F08C00"),
        SELANG = warna("F8F9FA"), SOROT = warna("D0EBFF");
    private static Color warna(String hex) { return Color.decode("#"+hex); }
    public static void terapkan() {
        String jenis = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
                .contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
        Font huruf = new javax.swing.plaf.FontUIResource(jenis, Font.PLAIN, 13);
        for (Object k : UIManager.getDefaults().keySet().toArray())
            if (k.toString().endsWith(".font")) UIManager.put(k, huruf);
        UIManager.put("Panel.background", PUTIH);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("TableHeader.background", SEKUNDER);
    }
}
