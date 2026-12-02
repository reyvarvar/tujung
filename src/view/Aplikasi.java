package view;

import controller.Layanan;
import storage.BerkasCsv;
import java.nio.channels.*;
import java.nio.file.*;
import javax.swing.*;

public final class Aplikasi {
    private static FileChannel kanal;
    private static FileLock kunci;
    public static void main(String[] argumen) {
        SwingUtilities.invokeLater(() -> {
            try {
                Tema.terapkan();
                Path folder = Path.of(System.getProperty("user.home"), ".reservasi-lapangan");
                Files.createDirectories(folder);
                kanal = FileChannel.open(folder.resolve("aplikasi.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                kunci = kanal.tryLock();
                if (kunci == null) throw new IllegalStateException("Aplikasi sudah dibuka untuk folder data ini.");
                new Jendela(new Layanan(new BerkasCsv(folder))).setVisible(true);
            } catch (Exception gagal) {
                JOptionPane.showMessageDialog(null, "Gagal membuka aplikasi: "+gagal.getMessage(), "Reservasi Lapangan", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
