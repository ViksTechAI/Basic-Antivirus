import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

public class AntivirusGUI extends JFrame {
    // Modern Dark Cybersecurity Color Palette
    private static final Color BG_DARK = new Color(15, 23, 42);        // #0F172A
    private static final Color PANEL_DARK = new Color(30, 41, 59);     // #1E293B
    private static final Color CONSOLE_BG = new Color(10, 15, 28);     // #0A0F1C
    private static final Color BORDER_COLOR = new Color(51, 65, 85);   // #334155
    private static final Color TEXT_PRIMARY = new Color(241, 245, 249);// #F1F5F9
    private static final Color TEXT_MUTED = new Color(148, 163, 184);  // #94A3B8
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);  // #3B82F6
    private static final Color ACCENT_BLUE_HOVER = new Color(37, 99, 235);
    private static final Color ACCENT_TEAL = new Color(20, 184, 166);  // #14B8A6
    private static final Color ACCENT_TEAL_HOVER = new Color(13, 148, 136);
    private static final Color BTN_NEUTRAL = new Color(51, 65, 85);    // #334155
    private static final Color BTN_NEUTRAL_HOVER = new Color(71, 85, 105);
    private static final Color STATUS_GREEN = new Color(34, 197, 94);  // #22C55E
    private static final Color STATUS_AMBER = new Color(245, 158, 11); // #F59E0B
    private static final Color STATUS_RED = new Color(239, 68, 68);    // #EF4444

    private final JTextArea resultArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel statusBadge = new JLabel("● READY");
    private final JProgressBar progressBar = new JProgressBar();

    private final VirusDatabase virusDatabase = new VirusDatabase();
    private final QuarantineManager quarantineManager = new QuarantineManager();
    private final ScanHistory scanHistory = new ScanHistory();
    private final FileScanner fileScanner;

    public AntivirusGUI() {
        super("Basic Antivirus Scanner");
        this.fileScanner = new FileScanner(virusDatabase, quarantineManager, scanHistory);
        initUI();
        setSize(900, 620);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 18, 16, 18));

        // --- TOP SECTION (Header + Action Bar) ---
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setOpaque(false);

        // Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PANEL_DARK);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleBox = new JPanel(new BorderLayout(0, 2));
        titleBox.setOpaque(false);
        JLabel titleLabel = new JLabel("Basic Antivirus Scanner");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_PRIMARY);
        JLabel subtitleLabel = new JLabel("Hash-based threat detection & quarantine utility");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);
        titleBox.add(titleLabel, BorderLayout.NORTH);
        titleBox.add(subtitleLabel, BorderLayout.SOUTH);

        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setForeground(STATUS_GREEN);
        statusBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(STATUS_GREEN, 1),
                new EmptyBorder(4, 12, 4, 12)
        ));

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(statusBadge, BorderLayout.EAST);

        // Button Toolbar
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton scanFileBtn = createStyledButton("Scan File", ACCENT_BLUE, ACCENT_BLUE_HOVER);
        JButton scanFolderBtn = createStyledButton("Scan Folder", ACCENT_TEAL, ACCENT_TEAL_HOVER);
        JButton viewHistoryBtn = createStyledButton("View History", BTN_NEUTRAL, BTN_NEUTRAL_HOVER);
        JButton clearResultsBtn = createStyledButton("Clear Results", BTN_NEUTRAL, BTN_NEUTRAL_HOVER);

        buttonPanel.add(scanFileBtn);
        buttonPanel.add(scanFolderBtn);
        buttonPanel.add(viewHistoryBtn);
        buttonPanel.add(clearResultsBtn);

        topContainer.add(headerPanel, BorderLayout.NORTH);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        // --- CENTER SECTION (Scan Log Console) ---
        JPanel consoleContainer = new JPanel(new BorderLayout(0, 6));
        consoleContainer.setOpaque(false);

        JLabel logLabel = new JLabel("SCAN LOG");
        logLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logLabel.setForeground(TEXT_MUTED);

        resultArea.setEditable(false);
        resultArea.setBackground(CONSOLE_BG);
        resultArea.setForeground(new Color(226, 232, 240));
        resultArea.setCaretColor(TEXT_PRIMARY);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        resultArea.setText("System initialized. Select a file or folder to begin scanning...\n");

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(CONSOLE_BG);

        consoleContainer.add(logLabel, BorderLayout.NORTH);
        consoleContainer.add(scrollPane, BorderLayout.CENTER);

        // --- BOTTOM SECTION (Status Bar + Progress Bar) ---
        JPanel bottomPanel = new JPanel(new BorderLayout(16, 0));
        bottomPanel.setBackground(PANEL_DARK);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusLabel.setForeground(TEXT_PRIMARY);

        progressBar.setStringPainted(true);
        progressBar.setString("0 / 0");
        progressBar.setPreferredSize(new Dimension(280, 22));
        progressBar.setBackground(CONSOLE_BG);
        progressBar.setForeground(ACCENT_BLUE);
        progressBar.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 11));

        bottomPanel.add(statusLabel, BorderLayout.CENTER);
        bottomPanel.add(progressBar, BorderLayout.EAST);

        // Assemble Root Layout
        root.add(topContainer, BorderLayout.NORTH);
        root.add(consoleContainer, BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(root);

        // Button Actions
        scanFileBtn.addActionListener(e -> onScanFile());
        scanFolderBtn.addActionListener(e -> onScanFolder());
        viewHistoryBtn.addActionListener(e -> onViewHistory());
        clearResultsBtn.addActionListener(e -> onClearResults());
    }

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
        return button;
    }

    private void setBadge(String text, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusBadge.setText("● " + text);
            statusBadge.setForeground(color);
            statusBadge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 1),
                    new EmptyBorder(4, 12, 4, 12)
            ));
        });
    }

    private void appendResult(String message) {
        SwingUtilities.invokeLater(() -> {
            resultArea.append(message + "\n");
            resultArea.setCaretPosition(resultArea.getDocument().getLength());
        });
    }

    private void setStatus(String status) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(status));
    }

    private void onScanFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            setStatus("Scanning file: " + selectedFile.getName());
            setBadge("SCANNING", STATUS_AMBER);
            appendResult("\n--- Scanning File: " + selectedFile.getAbsolutePath() + " ---");
            virusDatabase.loadSignatures();

            SwingWorker<String, String> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    return fileScanner.scanFile(selectedFile, this::publish);
                }

                @Override
                protected void process(List<String> chunks) {
                    for (String line : chunks) {
                        appendResult(line);
                    }
                }

                @Override
                protected void done() {
                    try {
                        String result = get();
                        setStatus("Scan completed: " + result);
                        setBadge("READY", STATUS_GREEN);
                    } catch (ExecutionException | InterruptedException ex) {
                        appendResult("Scan failed: " + ex.getMessage());
                        setStatus("Scan error");
                        setBadge("ERROR", STATUS_RED);
                    }
                }
            };
            worker.execute();
        }
    }

    private void onScanFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = chooser.getSelectedFile();
            setStatus("Scanning folder: " + selectedFolder.getName());
            setBadge("SCANNING", STATUS_AMBER);
            appendResult("\n--- Scanning Folder: " + selectedFolder.getAbsolutePath() + " ---");
            virusDatabase.loadSignatures();

            SwingWorker<Void, String> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    fileScanner.scanFolder(selectedFolder, this::publish, progressBar);
                    return null;
                }

                @Override
                protected void process(List<String> chunks) {
                    for (String line : chunks) {
                        appendResult(line);
                    }
                }

                @Override
                protected void done() {
                    try {
                        get();
                        setStatus("Folder scan completed");
                        setBadge("READY", STATUS_GREEN);
                    } catch (ExecutionException | InterruptedException ex) {
                        appendResult("Folder scan failed: " + ex.getMessage());
                        setStatus("Scan error");
                        setBadge("ERROR", STATUS_RED);
                    } finally {
                        progressBar.setValue(0);
                        progressBar.setString("0 / 0");
                    }
                }
            };
            worker.execute();
        }
    }

    private void onViewHistory() {
        File historyFile = new File("data", "scan_history.txt");
        if (!historyFile.exists()) {
            JOptionPane.showMessageDialog(this, "No scan history found.", "Scan History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(historyFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        } catch (IOException ex) {
            content.append("Failed to read history: ").append(ex.getMessage()).append('\n');
        }

        JTextArea historyArea = new JTextArea(content.toString());
        historyArea.setEditable(false);
        historyArea.setBackground(CONSOLE_BG);
        historyArea.setForeground(TEXT_PRIMARY);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        historyArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(720, 420));
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        JOptionPane.showMessageDialog(this, scrollPane, "Scan History", JOptionPane.PLAIN_MESSAGE);
    }

    private void onClearResults() {
        resultArea.setText("Log cleared. Ready for next scan...\n");
        setStatus("Ready");
        setBadge("READY", STATUS_GREEN);
        progressBar.setValue(0);
        progressBar.setString("0 / 0");
    }
}