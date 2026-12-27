import javax.swing.SwingUtilities;

/**
 * Entry point for Basic Antivirus Scanner
 */
public class Main {
    public static void main(String[] args) {
        // Launch GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new AntivirusGUI();
        });
    }
}




