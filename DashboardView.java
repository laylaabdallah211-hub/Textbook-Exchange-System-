package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardView extends JFrame {
    private JTable textbookTable;
    private JButton addButton;
    private JButton markSoldButton;
    private JButton messageButton;
    private JButton logoutButton;
    private JTextField searchField;
    private JComboBox<String> filterCombo;

    public DashboardView() {
        setTitle("Textbook Exchange - Browse Books");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create components
        createComponents();
        
        // Layout the UI
        layoutComponents();
    }

    private void createComponents() {
        // Search and filter panel
        searchField = new JTextField(20);
        filterCombo = new JComboBox<>(new String[]{"All", "New", "Like New", "Good", "Fair"});
        
        // Table with sample data
        String[] columnNames = {"ID", "Title", "Author", "Price", "Condition", "Seller"};
        Object[][] data = {
            {1, "Java 101", "A. Smith", 45.99, "Good", "user1"},
            {2, "Math Basics", "B. Jones", 30.50, "Like New", "user2"}
        };
        textbookTable = new JTable(new DefaultTableModel(data, columnNames));
        
        // Buttons
        addButton = new JButton("Add Textbook");
        markSoldButton = new JButton("Mark as Sold");
        messageButton = new JButton("Message Seller");
        logoutButton = new JButton("Logout");
    }

    private void layoutComponents() {
        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search panel (North)
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("Filter:"));
        searchPanel.add(filterCombo);
        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // Table (Center)
        mainPanel.add(new JScrollPane(textbookTable), BorderLayout.CENTER);

        // Button panel (South)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(markSoldButton);
        buttonPanel.add(messageButton);
        buttonPanel.add(logoutButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Getters for controller
    public JButton getAddButton() { return addButton; }
    public JButton getMarkSoldButton() { return markSoldButton; }
    public JButton getMessageButton() { return messageButton; }
    public JButton getLogoutButton() { return logoutButton; }
    public JTable getTextbookTable() { return textbookTable; }
    public JTextField getSearchField() { return searchField; }
    public JComboBox<String> getFilterCombo() { return filterCombo; }

    // Method to update table data
    public void updateTableData(Object[][] data, String[] columnNames) {
        textbookTable.setModel(new DefaultTableModel(data, columnNames));
    }
}