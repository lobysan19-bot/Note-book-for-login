import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
public class NotebookWindow extends JFrame {
    private final JComboBox<String> categoryCombo;
    private final JLabel extraInfoLabel;
    private final JTextField headingField;
    private final JTextArea descriptionArea;
    private final JTextField extraInfoField;
    private final StorageOperations storage;
    public NotebookWindow() {
        this.storage = new StorageManager();
        setTitle("My Personal Notebook");
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        // Top & Middle form panel
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 6, 6));
        JPanel categoryPanel = new JPanel(new GridLayout(2, 1));
        categoryPanel.add(new JLabel("Category"));
        categoryCombo = new JComboBox<>(new String[]{"Meeting Note", "Reminder Note"});
        categoryPanel.add(categoryCombo);
        formPanel.add(categoryPanel);
        JPanel headingPanel = new JPanel(new GridLayout(2, 1));
        headingPanel.add(new JLabel("Heading"));
        headingField = new JTextField();
        headingPanel.add(headingField);
        formPanel.add(headingPanel);
        JPanel descPanel = new JPanel(new BorderLayout(0, 4));
        descPanel.add(new JLabel("Description"), BorderLayout.NORTH);
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descPanel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
        JPanel extraPanel = new JPanel(new GridLayout(2, 1));
        extraInfoLabel = new JLabel("Additional information (Location)");
        extraPanel.add(extraInfoLabel);
        extraInfoField = new JTextField();
        extraPanel.add(extraInfoField);
        JPanel centerContainer = new JPanel(new BorderLayout(0, 8));
        centerContainer.add(formPanel, BorderLayout.NORTH);
        centerContainer.add(descPanel, BorderLayout.CENTER);
        centerContainer.add(extraPanel, BorderLayout.SOUTH);
        add(centerContainer, BorderLayout.CENTER);
        // Bottom buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton saveButton = new JButton("Save");
        JButton displayButton = new JButton("Display Notes");
        JButton clearButton = new JButton("Clear");
        buttonPanel.add(saveButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(clearButton);
        add(buttonPanel, BorderLayout.SOUTH);
        // Event listeners
        categoryCombo.addActionListener(e -> updateExtraLabel());
        saveButton.addActionListener(e -> saveNote());
        displayButton.addActionListener(e -> displayNotes());
        clearButton.addActionListener(e -> clearFields());
    }
    private void updateExtraLabel() {
        String selected = (String) categoryCombo.getSelectedItem();
        if ("Meeting Note".equals(selected)) {
            extraInfoLabel.setText("Additional information (Location)");
        } else {
            extraInfoLabel.setText("Additional information (Deadline)");
        }
    }
    private void saveNote() {
        String category = (String) categoryCombo.getSelectedItem();
        String heading = headingField.getText().trim();
        String description = descriptionArea.getText().trim();
        String extraInfo = extraInfoField.getText().trim();
        if (heading.isEmpty() || description.isEmpty() || extraInfo.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill in Category, Heading, Description, and Additional Information.",
                "Missing Fields",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        personlanote note;
        if ("Meeting Note".equals(category)) {
            note = new meetingnote(heading, description, extraInfo);
        } else {
            note = new ReminderNote(heading, description, extraInfo);
        }
        storage.writeNote(note);
        JOptionPane.showMessageDialog(this, "Note saved successfully!");
        clearFields();
    }
    private void displayNotes() {
        String notes = storage.loadNotes();
        JTextArea displayArea = new JTextArea(notes);
        displayArea.setEditable(false);
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(420, 280));
        JOptionPane.showMessageDialog(this, scrollPane, "Saved Notes", JOptionPane.INFORMATION_MESSAGE);
    }
    private void clearFields() {
        categoryCombo.setSelectedIndex(0);
        headingField.setText("");
        descriptionArea.setText("");
        extraInfoField.setText("");
        updateExtraLabel();
    }
}
