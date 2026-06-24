import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

/**
 * Swing UI for choosing report options and saving a PDF.
 */
public class ReportExportDialog extends JDialog {

    private final Dog dog;
    private final Component parent;

    private JComboBox<String> seasonBox;
    private JComboBox<String> statsSportBox;
    private JComboBox<String> graphSportBox;

    public ReportExportDialog(Component parent, Dog dog) {
        super(SwingUtilities.getWindowAncestor(parent), "Export Performance Report", ModalityType.APPLICATION_MODAL);
        this.parent = parent;
        this.dog = dog;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildDialog();
        pack();
        setMinimumSize(new Dimension(420, 280));
        setLocationRelativeTo(parent);
    }

    private void buildDialog() {
        JPanel root = new RoundedPanel(20, Color.WHITE);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Export PDF Report");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(30, 34, 45));

        JLabel subtitle = new JLabel("Create a printable summary with stats, achievements, records, and graph.");
        subtitle.setFont(Theme.FONT_UI_13);
        subtitle.setForeground(new Color(105, 110, 125));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setOpaque(false);

        seasonBox = new JComboBox<>();
        seasonBox.addItem(RecordFilterUtil.ALL_SEASONS_LABEL);
        for (Integer year : RecordFilterUtil.getAvailableYears(dog)) {
            seasonBox.addItem(String.valueOf(year));
        }

        statsSportBox = new JComboBox<>();
        graphSportBox = new JComboBox<>();
        graphSportBox.addItem(RecordFilterUtil.ALL_SPORTS_LABEL);
        for (SportType sport : SportType.values()) {
            statsSportBox.addItem(sport.getDisplayName());
            graphSportBox.addItem(sport.getDisplayName());
        }
        statsSportBox.setSelectedItem(SportType.DOCK_DIVING.getDisplayName());
        graphSportBox.setSelectedItem(SportType.DOCK_DIVING.getDisplayName());

        form.add(styledLabel("Season:"));
        form.add(seasonBox);
        form.add(styledLabel("Stats sport:"));
        form.add(statsSportBox);
        form.add(styledLabel("Graph sport:"));
        form.add(graphSportBox);

        JButton exportButton = new JButton("Choose Save Location...");
        exportButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exportButton.addActionListener(e -> runExport());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(exportButton);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel styledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13_BOLD);
        label.setForeground(new Color(68, 68, 68));
        return label;
    }

    private void runExport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Performance Report");
        chooser.setSelectedFile(new File(ReportExportService.buildDefaultFileName(dog)));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files", "pdf"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File outputFile = chooser.getSelectedFile();
        if (!outputFile.getName().toLowerCase().endsWith(".pdf")) {
            outputFile = new File(outputFile.getAbsolutePath() + ".pdf");
        }

        ReportConfig config = new ReportConfig();
        config.setOutputFile(outputFile);
        config.setSeasonYear(parseSeason((String) seasonBox.getSelectedItem()));
        config.setStatsSport(parseSport((String) statsSportBox.getSelectedItem()));
        config.setGraphSport(parseGraphSport((String) graphSportBox.getSelectedItem()));

        try {
            new ReportExportService().exportReport(dog, config);
            JOptionPane.showMessageDialog(
                    parent,
                    "Report saved successfully:\n" + outputFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Could not export report:\n" + ex.getMessage(),
                    "Export Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Integer parseSeason(String selected) {
        if (selected == null || selected.equals(RecordFilterUtil.ALL_SEASONS_LABEL)) {
            return null;
        }
        try {
            return Integer.parseInt(selected);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private SportType parseSport(String selected) {
        if (selected == null) {
            return SportType.DOCK_DIVING;
        }
        for (SportType sport : SportType.values()) {
            if (sport.getDisplayName().equals(selected)) {
                return sport;
            }
        }
        return SportType.DOCK_DIVING;
    }

    private SportType parseGraphSport(String selected) {
        if (selected == null || selected.equals(RecordFilterUtil.ALL_SPORTS_LABEL)) {
            return null;
        }
        return parseSport(selected);
    }

    public static void show(Component parent, Dog dog) {
        ReportExportDialog dialog = new ReportExportDialog(parent, dog);
        dialog.setVisible(true);
    }
}
