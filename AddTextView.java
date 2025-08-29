package view;

import javax.swing.*;
import java.awt.*;

public class AddTextView extends JDialog {
    private JTextField titleField;
    private JTextField authorField;
    private JTextField isbnField;
    private JTextField priceField;
    private JComboBox<String> conditionCombo;
    private JCheckBox showEmailCheck;
    private JButton submitButton;
    private JButton cancelButton;

    public AddTextView(JFrame parent) {
        super(parent, "Add New Textbook", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        panel.add(new JLabel("Title:"));
        titleField = new JTextField();
        panel.add(titleField);

        // Author
        panel.add(new JLabel("Author:"));
        authorField = new JTextField();
        panel.add(authorField);

        // ISBN
        panel.add(new JLabel("ISBN:"));
        isbnField = new JTextField();
        panel.add(isbnField);

        // Price
        panel.add(new JLabel("Price:"));
        priceField = new JTextField();
        panel.add(priceField);

        // Condition
        panel.add(new JLabel("Condition:"));
        conditionCombo = new JComboBox<>(new String[]{"New", "Like New", "Good", "Fair"});
        panel.add(conditionCombo);

        // Show Email Checkbox
        panel.add(new JLabel());
        showEmailCheck = new JCheckBox("Show my email to buyers", true);
        panel.add(showEmailCheck);

        // Buttons
        panel.add(new JLabel());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        submitButton = new JButton("Submit");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel);

        add(panel);
    }

    // Getters
    public String getTitle() { return titleField.getText(); }
    public String getAuthor() { return authorField.getText(); }
    public String getIsbn() { return isbnField.getText(); }
    public double getPrice() { 
        try {
            return Double.parseDouble(priceField.getText());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    public String getCondition() { return (String) conditionCombo.getSelectedItem(); }
    public boolean showEmail() { return showEmailCheck.isSelected(); }
    
    public void addSubmitListener(java.awt.event.ActionListener listener) {
        submitButton.addActionListener(listener);
    }
    
    public void addCancelListener(java.awt.event.ActionListener listener) {
        cancelButton.addActionListener(listener);
    }
    
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}