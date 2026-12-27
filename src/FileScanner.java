import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

/**
 * Scans files and folders, computes hashes, checks database, quarantines if matched and records history.
 */
public class FileScanner {
    private final VirusDatabase db;
    private final QuarantineManager quarantineManager;
    private final ScanHistory history;

    public FileScanner(VirusDatabase db, QuarantineManager quarantineManager, ScanHistory history) {
        this.db = db;
        this.quarantineManager = quarantineManager;
        this.history = history;
    }

    // Scan a single file. The log consumer receives log lines. Returns result string.
    public String scanFile(File file, Consumer<String> log) {
        if (file == null || !file.exists()) {
            String msg = "File does not exist: " + (file == null ? "null" : file.getAbsolutePath());
            log.accept(msg);
            return "ERROR";
        }
        if (!file.isFile()) {
            log.accept("Not a regular file: " + file.getAbsolutePath());
            return "ERROR";
        }
        if (!file.canRead()) {
            log.accept("Cannot read file: " + file.getAbsolutePath());
            history.append(file.getName(), file.getAbsolutePath(), "", "UNREADABLE");
            return "UNREADABLE";
        }

        String hash = null;
        try {
            hash = HashGenerator.sha256(file);
        } catch (IOException e) {
            log.accept("Failed to read file: " + e.getMessage());
            history.append(file.getName(), file.getAbsolutePath(), "", "ERROR_READING");
            return "ERROR_READING";
        }

        String virusName = db.lookup(hash);
        if (virusName != null) {
            String result = "THREAT DETECTED: " + virusName;
            log.accept(file.getAbsolutePath() + " => " + result + " (" + hash + ")");
            // Quarantine the file (for harmless test files the signature is a known test signature)
            File quarantined = quarantineManager.quarantineFile(file);
            if (quarantined != null) {
                log.accept("Moved to quarantine: " + quarantined.getAbsolutePath());
            } else {
                log.accept("Failed to move to quarantine.");
            }
            history.append(file.getName(), file.getAbsolutePath(), hash, result);
            return result;
        } else {
            String result = "SAFE";
            log.accept(file.getAbsolutePath() + " => " + result + " (" + hash + ")");
            history.append(file.getName(), file.getAbsolutePath(), hash, result);
            return result;
        }
    }

    // Scan folder recursively. Uses log consumer to append lines; progressBar is optional and updated on EDT.
    // progressBar can be null.
    public void scanFolder(File folder, Consumer<String> log, JProgressBar progressBar) {
        if (folder == null || !folder.exists()) {
            log.accept("Folder does not exist: " + (folder == null ? "null" : folder));
            return;
        }
        if (!folder.isDirectory()) {
            log.accept("Not a folder: " + folder.getAbsolutePath());
            return;
        }

        // Gather files first to compute progress
        List<File> allFiles = new ArrayList<>();
        gatherFiles(folder, allFiles);
        int total = allFiles.size();
        if (total == 0) {
            log.accept("No files found in folder: " + folder.getAbsolutePath());
            updateProgress(progressBar, 0, 0);
            return;
        }
        log.accept("Starting folder scan. Files to scan: " + total);

        int[] scanned = {0};
        for (File f : allFiles) {
            scanned[0]++;
            try {
                scanFile(f, log);
            } catch (Exception e) {
                log.accept("Error scanning " + f.getAbsolutePath() + ": " + e.getMessage());
            }
            final int current = scanned[0];
            updateProgress(progressBar, current, total);
        }
        log.accept("Folder scan completed. Scanned " + scanned[0] + " files.");
        updateProgress(progressBar, total, total);
    }

    // Recursively gather regular files (skip unreadable entries gracefully)
    private void gatherFiles(File dir, List<File> out) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File c : children) {
            if (c.isDirectory()) {
                gatherFiles(c, out);
            } else if (c.isFile()) {
                out.add(c);
            }
        }
    }

    private void updateProgress(JProgressBar progressBar, int current, int total) {
        if (progressBar == null) return;
        SwingUtilities.invokeLater(() -> {
            progressBar.setMaximum(total);
            progressBar.setValue(current);
            progressBar.setString(String.format("%d/%d", current, total));
        });
    }
}
