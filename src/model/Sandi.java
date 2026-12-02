package model;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Sandi {
    private final byte[] garam, sidik;

    private Sandi(byte[] garam, byte[] sidik) {
        this.garam = garam;
        this.sidik = sidik;
    }

    public static Sandi buat(String sandi) {
        byte[] garam = new byte[16];
        new SecureRandom().nextBytes(garam);
        return new Sandi(garam, hitung(sandi, garam));
    }

    private static byte[] hitung(String sandi, byte[] garam) {
        PBEKeySpec masukan = new PBEKeySpec(sandi.toCharArray(), garam, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(masukan).getEncoded();
        } catch (GeneralSecurityException gagal) {
            throw new IllegalStateException("Pemrosesan kata sandi gagal.", gagal);
        } finally {
            masukan.clearPassword();
        }
    }

    public boolean cocok(String masukan) {
        return MessageDigest.isEqual(sidik, hitung(masukan, garam));
    }

    public String enkode() {
        return Base64.getEncoder().encodeToString(garam) + ":" + Base64.getEncoder().encodeToString(sidik);
    }

    public static Sandi baca(String data) {
        String[] bagian = data.split(":", -1);
        if (bagian.length != 2) throw new IllegalArgumentException("Data kata sandi tidak valid.");
        return new Sandi(Base64.getDecoder().decode(bagian[0]), Base64.getDecoder().decode(bagian[1]));
    }
}
