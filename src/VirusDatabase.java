import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads virus signatures from data/virus_signatures.txt
 * Format per line: VirusName,SHA256_HASH
 */
public class VirusDatabase {
    private final File dataDir = new File("data");
    private final File sigFile = new File(dataDir, "virus_signatures.txt");

    // Map: hash -> virus name
    private final Map<String, String> signatures = new HashMap<>();

    public VirusDatabase() {
        ensureDataFiles();
        loadSignatures();
    }

    // Ensure data directory and signature file exist. Creates them if missing.
    private void ensureDataFiles() {
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        try {
            if (!sigFile.exists()) {
                // create a sample signature file with a harmless test signature (SHA-256 of empty file)
                sigFile.createNewFile();
                try (FileWriter fw = new FileWriter(sigFile)) {
                    fw.write("TestEmptyFile,e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855\n");
                }
            }
        } catch (IOException e) {
            System.err.println("Unable to create data files: " + e.getMessage());
        }
    }

    // Load all signatures into memory. Safe to call multiple times.
    public final void loadSignatures() {
        signatures.clear();
        if (!sigFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(sigFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",", 2);
                if (parts.length != 2) continue;
                String name = parts[0].trim();
                String hash = parts[1].trim().toLowerCase();
                if (!hash.isEmpty()) {
                    signatures.put(hash, name);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read virus signature file: " + e.getMessage());
        }
    }

    // Lookup a hash: returns virus name or null if not found
    public String lookup(String hash) {
        if (hash == null) return null;
        return signatures.get(hash.toLowerCase());
    }

    // For possible future use: return unmodifiable map
    public Map<String, String> getAllSignatures() {
        return Collections.unmodifiableMap(signatures);
    }
}
