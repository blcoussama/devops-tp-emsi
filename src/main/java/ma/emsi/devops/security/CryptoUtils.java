package ma.emsi.devops.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class CryptoUtils {

    // FAILLE volontaire : clé de chiffrement écrite en dur (valeur fictive)
    private static final String SECRET_KEY = "tp-devops-demo16";

    /** FAILLE volontaire : MD5 pour les mots de passe. */
    public static String md5(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /** FAILLE volontaire : jeton de session tiré d'un générateur prévisible. */
    public static String sessionToken() {
        Random random = new Random();
        return Long.toHexString(random.nextLong());
    }

    /** FAILLE volontaire : AES en mode ECB, qui révèle les répétitions du texte. */
    public static byte[] encrypt(String value) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES"));
            return cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }
}
