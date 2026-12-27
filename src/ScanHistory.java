import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Appends scan results to data/scan_history.txt
 * Format: dateTime,fileName,filePath,sha256,result
 */
public class ScanHistory {
    private final File dataDir = new File("data");
    private final File historyFile = new File(dataDir, "scan_history.txt");
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public ScanHistory() {
        ensureFile();
    }

    private void ensureFile() {
        if (!dataDir.exists()) dataDir.mkdirs();
        try {
            if (!historyFile.exists()) historyFile.createNewFile();
        } catch (IOException e) {
            System.err.println("Unable to create scan history file: " + e.getMessage());
        }
    }

    // Append a single history entry (synchronized to be thread-safe)
    public synchronized void append(String fileName, String filePath, String sha256, String result) {
        ensureFile();
        String date = fmt.format(new Date());
        String safeFileName = fileName.replaceAll("[\\r\\n,]", "_");
        String safeFilePath = filePath.replaceAll("[\\r\\n]", " ");
        String safeHash = sha256 == null ? "" : sha256;
        String line = String.format("%s,%s,%s,%s,%s\n", date, safeFileName, safeFilePath, safeHash, result);
        try (FileWriter fw = new FileWriter(historyFile, true)) {
            fw.write(line);
        } catch (IOException e) {
            System.err.println("Failed to write scan history: " + e.getMessage());
        }
    }
}
