import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * Manages moving suspected files to quarantine/
 */
public class QuarantineManager {
    private final File quarantineDir = new File("quarantine");

    public QuarantineManager() {
        ensureQuarantineDir();
    }

    private void ensureQuarantineDir() {
        if (!quarantineDir.exists()) {
            quarantineDir.mkdirs();
        }
    }

    /**
     * Move a file into quarantine. Handles duplicate file names by appending timestamp and UUID.
     * Returns the new quarantined file path, or null on error.
     */
    public File quarantineFile(File original) {
        ensureQuarantineDir();
        if (original == null || !original.exists()) return null;

        String name = original.getName();
        String baseName = name;
        String ext = "";
        int idx = name.lastIndexOf('.');
        if (idx > 0) {
            baseName = name.substring(0, idx);
            ext = name.substring(idx);
        }

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String unique = UUID.randomUUID().toString().substring(0, 8);
        String targetName = baseName + "_quarantine_" + timestamp + "_" + unique + ext;

        Path target = new File(quarantineDir, targetName).toPath();
        try {
            Files.move(original.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toFile();
        } catch (IOException e) {
            System.err.println("Failed to move file to quarantine: " + e.getMessage());
            return null;
        }
    }
}
