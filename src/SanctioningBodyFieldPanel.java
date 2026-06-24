import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ItemEvent;

/**
 * Dropdown of saved sanctioning bodies with typed entry and add/remove controls.
 */
public class SanctioningBodyFieldPanel extends JPanel {

    private static final String OTHER_OPTION = "Other";

    private final Dog dog;

    private JComboBox<String> optionsBox;
    private JButton addButton;
    private JButton removeButton;
    private Runnable changeListener;
    private boolean editorListenerAttached;

    public SanctioningBodyFieldPanel(Dog dog) {
        this.dog = dog;
        setOpaque(false);
        setLayout(new BorderLayout(6, 0));
        buildPanel();
        refreshOptions();
    }

    private void buildPanel() {
        optionsBox = new JComboBox<>();
        optionsBox.setPrototypeDisplayValue("Sample Sanctioning Body Name");
        optionsBox.setEditable(true);
        optionsBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                updateEditorState();
                fireChange();
            }
        });
        attachEditorListener();

        addButton = new JButton("+");
        addButton.setMargin(new Insets(2, 8, 2, 8));
        addButton.setToolTipText("Add the typed name to saved options");
        addButton.addActionListener(e -> addTypedOption());

        removeButton = new JButton("-");
        removeButton.setMargin(new Insets(2, 8, 2, 8));
        removeButton.setToolTipText("Remove the selected saved option");
        removeButton.addActionListener(e -> removeSelectedOption());

        add(optionsBox, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        add(buttonPanel, BorderLayout.EAST);
    }

    public void refreshOptions() {
        String editorText = getEditorText();
        String currentSelection = getSelectedSavedOptionName();
        boolean typingOther = isOtherSelected() || dog.getSanctioningBodyOptions().isEmpty();

        optionsBox.removeAllItems();
        for (String option : dog.getSanctioningBodyOptions()) {
            optionsBox.addItem(option);
        }

        if (!dog.getSanctioningBodyOptions().isEmpty()) {
            optionsBox.addItem(OTHER_OPTION);
        }

        if (!currentSelection.isEmpty()) {
            optionsBox.setSelectedItem(currentSelection);
        } else if (typingOther && !dog.getSanctioningBodyOptions().isEmpty()) {
            optionsBox.setSelectedItem(OTHER_OPTION);
            setEditorText(editorText);
        } else if (!editorText.isBlank() && dog.getSanctioningBodyOptions().isEmpty()) {
            setEditorText(editorText);
        } else if (!dog.getSanctioningBodyOptions().isEmpty()) {
            optionsBox.setSelectedIndex(0);
        }

        updateEditorState();
        fireChange();
    }

    public void setOnChange(Runnable changeListener) {
        this.changeListener = changeListener;
    }

    public String getCurrentSanctioningBodyLabel() {
        String name = SanctioningBodyNames.normalize(getActiveTypedName());
        if (name.isEmpty()) {
            return "sanctioning body";
        }
        return name;
    }

    public void setSanctioningBodyName(String name) {
        String matchingOption = dog.findSanctioningBodyOption(name);
        if (!matchingOption.isEmpty()) {
            optionsBox.setSelectedItem(matchingOption);
            updateEditorState();
            fireChange();
            return;
        }

        if (dog.getSanctioningBodyOptions().isEmpty()) {
            setEditorText(name != null ? name : "");
            updateEditorState();
            fireChange();
            return;
        }

        optionsBox.setSelectedItem(OTHER_OPTION);
        setEditorText(name != null ? name : "");
        updateEditorState();
        fireChange();
    }

    public void applyDefaultName(String defaultName) {
        refreshOptions();
        if (defaultName == null || defaultName.isBlank()) {
            if (dog.getSanctioningBodyOptions().isEmpty()) {
                setEditorText("");
            } else {
                optionsBox.setSelectedIndex(0);
            }
            updateEditorState();
            fireChange();
            return;
        }
        setSanctioningBodyName(defaultName);
    }

    public String getSanctioningBodyNameForSave() {
        String typed = SanctioningBodyNames.normalize(getActiveTypedName());
        if (!typed.isEmpty()) {
            return dog.ensureSanctioningBodyOption(typed);
        }
        return "";
    }

    public boolean validateForSave(Component dialogParent) {
        if (!getSanctioningBodyNameForSave().isBlank()) {
            return true;
        }

        String message = dog.getSanctioningBodyOptions().isEmpty()
                ? "Type a sanctioning body in the box, then click + or save the record."
                : "Select a saved sanctioning body, or choose Other, type a name, then click + or save.";

        JOptionPane.showMessageDialog(
                dialogParent,
                message,
                "Sanctioning Body Required",
                JOptionPane.WARNING_MESSAGE
        );
        return false;
    }

    private void addTypedOption() {
        String typed = SanctioningBodyNames.normalize(getActiveTypedName());
        if (typed.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    dog.getSanctioningBodyOptions().isEmpty()
                            ? "Type a sanctioning body name in the box before clicking +."
                            : "Choose Other, type a sanctioning body name, then click +.",
                    "Add Sanctioning Body",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (OTHER_OPTION.equalsIgnoreCase(typed)) {
            JOptionPane.showMessageDialog(this, "Please enter a specific sanctioning body name.");
            return;
        }

        String saved = dog.ensureSanctioningBodyOption(typed);
        refreshOptions();
        optionsBox.setSelectedItem(saved);
        updateEditorState();
        fireChange();
    }

    private void removeSelectedOption() {
        String selectedName = getSelectedSavedOptionName();
        if (selectedName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a saved sanctioning body to remove.",
                    "Remove Sanctioning Body",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove \"" + selectedName + "\" from saved options?\n"
                        + "Existing records that use this body will keep their saved value.",
                "Remove Saved Option",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        dog.removeSanctioningBodyOption(selectedName);
        refreshOptions();
        fireChange();
    }

    private void fireChange() {
        if (changeListener != null) {
            changeListener.run();
        }
    }

    private void attachEditorListener() {
        if (editorListenerAttached) {
            return;
        }

        JTextField editor = getEditorField();
        if (editor == null) {
            return;
        }

        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                fireChange();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                fireChange();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                fireChange();
            }
        });
        editorListenerAttached = true;
    }

    private void updateEditorState() {
        boolean hasSavedOptions = !dog.getSanctioningBodyOptions().isEmpty();
        if (!hasSavedOptions) {
            optionsBox.setEditable(true);
            attachEditorListener();
            return;
        }

        optionsBox.setEditable(isOtherSelected());
        attachEditorListener();
        if (isOtherSelected()) {
            JTextField editor = getEditorField();
            if (editor != null) {
                editor.requestFocusInWindow();
            }
        }
    }

    private String getActiveTypedName() {
        if (dog.getSanctioningBodyOptions().isEmpty() || optionsBox.isEditable()) {
            return getEditorText();
        }

        return getSelectedSavedOptionName();
    }

    private String getSelectedSavedOptionName() {
        Object selected = optionsBox.getSelectedItem();
        if (!(selected instanceof String selectedName) || selectedName.isBlank()) {
            return "";
        }
        if (OTHER_OPTION.equals(selectedName)) {
            return "";
        }
        return selectedName;
    }

    private boolean isOtherSelected() {
        return OTHER_OPTION.equals(optionsBox.getSelectedItem());
    }

    private String getEditorText() {
        JTextField editor = getEditorField();
        return editor != null ? editor.getText() : "";
    }

    private void setEditorText(String text) {
        JTextField editor = getEditorField();
        if (editor != null) {
            editor.setText(text != null ? text : "");
        }
    }

    private JTextField getEditorField() {
        Component editor = optionsBox.getEditor().getEditorComponent();
        if (editor instanceof JTextField) {
            return (JTextField) editor;
        }
        return null;
    }
}
