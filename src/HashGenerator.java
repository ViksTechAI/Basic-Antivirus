import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility to compute SHA-256 hash of a file
 */
public class HashGenerator {
    /**
     * Compute SHA-256 hash for a file and return as lowercase hex string
     */
    public static String sha256(File file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 should always be available in modern JDKs
            throw new RuntimeException("SHA-256 not available", e);
        }

        // Read file in a buffered manner
        try (InputStream fis = new FileInputStream(file);
             DigestInputStream dis = new DigestInputStream(fis, digest)) {
            byte[] buffer = new byte[8 * 1024];
            while (dis.read(buffer) != -1) {
                // reading updates the digest
            }
        }

        byte[] hashBytes = digest.digest();
        // convert to hex
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
