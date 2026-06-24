import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Collects bug reports and feature requests, then opens the user's email client.
 */
public class FeedbackDialog {

    public enum FeedbackType {
        BUG("Report a Bug", "PawMetrics Bug Report", "What happened?", "Steps to reproduce"),
        FEATURE("Suggest a Feature", "PawMetrics Feature Idea", "What would you like to see?", "How would you use it?");

        private final String dialogTitle;
        private final String emailSubject;
        private final String primaryPrompt;
        private final String secondaryPrompt;

        FeedbackType(String dialogTitle, String emailSubject, String primaryPrompt, String secondaryPrompt) {
            this.dialogTitle = dialogTitle;
            this.emailSubject = emailSubject;
            this.primaryPrompt = primaryPrompt;
            this.secondaryPrompt = secondaryPrompt;
        }
    }

    private FeedbackDialog() {}

    public static void show(Component parent, FeedbackType type, int dogCount) {
        Window window = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(window instanceof Frame ? (Frame) window : null, type.dialogTitle, true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JTextArea primaryArea = new JTextArea(4, 42);
        primaryArea.setLineWrap(true);
        primaryArea.setWrapStyleWord(true);
        primaryArea.setFont(Theme.FONT_UI_14);

        JTextArea secondaryArea = new JTextArea(3, 42);
        secondaryArea.setLineWrap(true);
        secondaryArea.setWrapStyleWord(true);
        secondaryArea.setFont(Theme.FONT_UI_14);

        JTextField contactField = new JTextField(42);
        contactField.setFont(Theme.FONT_UI_14);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 22, 12, 22));
        form.add(createFieldLabel(type.primaryPrompt + " *"));
        form.add(Box.createVerticalStrut(6));
        form.add(new JScrollPane(primaryArea));
        form.add(Box.createVerticalStrut(12));
        form.add(createFieldLabel(type.secondaryPrompt));
        form.add(Box.createVerticalStrut(6));
        form.add(new JScrollPane(secondaryArea));
        form.add(Box.createVerticalStrut(12));
        form.add(createFieldLabel("Your email (optional)"));
        form.add(Box.createVerticalStrut(6));
        form.add(contactField);
        form.add(Box.createVerticalStrut(10));
        form.add(createHintLabel("Opens your email app with this message addressed to " + AppInfo.FEEDBACK_EMAIL + "."));

        JButton sendButton = new JButton("Send Email");
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendButton.addActionListener(e -> {
            String primaryText = primaryArea.getText().trim();
            if (primaryText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Please describe the " + (type == FeedbackType.BUG ? "bug" : "feature") + " before sending.",
                        "Missing Details",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String emailBody = buildEmailBody(type, primaryText, secondaryArea.getText().trim(), contactField.getText().trim(), dogCount);
            if (sendViaEmail(parent, type.emailSubject, emailBody)) {
                dialog.dispose();
            }
        });

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 22, 20, 22));
        buttons.add(cancelButton);
        buttons.add(sendButton);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(520, 420));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13_BOLD);
        label.setForeground(Theme.TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JLabel createHintLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_UI_13);
        label.setForeground(Theme.TEXT_SUBTLE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static String buildEmailBody(
            FeedbackType type,
            String primaryText,
            String secondaryText,
            String contactEmail,
            int dogCount
    ) {
        StringBuilder body = new StringBuilder();
        if (type == FeedbackType.BUG) {
            body.append("Bug description:\n").append(primaryText).append('\n');
            if (!secondaryText.isEmpty()) {
                body.append("\nSteps to reproduce:\n").append(secondaryText).append('\n');
            }
        } else {
            body.append("Feature idea:\n").append(primaryText).append('\n');
            if (!secondaryText.isEmpty()) {
                body.append("\nHow I would use it:\n").append(secondaryText).append('\n');
            }
        }

        if (!contactEmail.isEmpty()) {
            body.append("\nContact email: ").append(contactEmail).append('\n');
        }

        body.append(AppInfo.buildDiagnosticFooter(dogCount));
        return body.toString();
    }

    private static boolean sendViaEmail(Component parent, String subject, String body) {
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.MAIL)) {
                try {
                    desktop.mail(AppInfo.buildMailtoUri(AppInfo.FEEDBACK_EMAIL, subject, body));
                    JOptionPane.showMessageDialog(
                            parent,
                            "Your email app should open with this message ready to send.",
                            "Email Ready",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return true;
                } catch (Exception ex) {
                    return handleEmailFallback(parent, subject, body, ex.getMessage());
                }
            }
        }

        return handleEmailFallback(parent, subject, body, "No email app is configured on this computer.");
    }

    private static boolean handleEmailFallback(Component parent, String subject, String body, String reason) {
        copyToClipboard(subject, body);

        Path savedFile = null;
        try {
            savedFile = saveFeedbackDraft(subject, body);
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        StringBuilder message = new StringBuilder();
        message.append("Could not open your email app automatically.\n\n");
        message.append(reason).append('\n');
        message.append("\nThe message was copied to your clipboard.");
        if (savedFile != null) {
            message.append("\nA draft was also saved to:\n").append(savedFile);
        }
        message.append("\n\nPlease email ").append(AppInfo.FEEDBACK_EMAIL)
                .append(" manually and paste the message.");

        JOptionPane.showMessageDialog(
                parent,
                message.toString(),
                "Email Unavailable",
                JOptionPane.INFORMATION_MESSAGE
        );
        return true;
    }

    private static void copyToClipboard(String subject, String body) {
        String clipboardText = "To: " + AppInfo.FEEDBACK_EMAIL
                + "\nSubject: " + subject
                + "\n\n" + body;
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(clipboardText), null);
    }

    private static Path saveFeedbackDraft(String subject, String body) throws IOException {
        Path feedbackDir = PawMetricsPaths.getAppDirectory().resolve("feedback");
        Files.createDirectories(feedbackDir);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"));
        Path outputFile = feedbackDir.resolve("feedback-" + timestamp + ".txt");

        String fileContent = "To: " + AppInfo.FEEDBACK_EMAIL
                + "\nSubject: " + subject
                + "\n\n" + body;
        Files.writeString(outputFile, fileContent, StandardCharsets.UTF_8);
        return outputFile;
    }
}
