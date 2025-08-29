package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboardView extends JFrame {
    private JTable textbookTable;
    private JTable userTable;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton logoutButton;
    private JButton soldFilterButton;
    private JButton searchButton;
    private JTextField searchField;
    private JTabbedPane tabbedPane;

    public AdminDashboardView() {
        setTitle("Admin Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        createComponents();
        layoutComponents();
    }

    private void createComponents() {
        // Tables
        textbookTable = new JTable();
        userTable = new JTable();
        
        // Buttons
        deleteButton = new JButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        logoutButton = new JButton("Logout");
        soldFilterButton = new JButton("Show Sold");
        searchButton = new JButton("Search");
        searchField = new JTextField(20);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
    }

    private void layoutComponents() {
        // Textbook panel
        JPanel textbookPanel = new JPanel(new BorderLayout());
        textbookPanel.add(new JScrollPane(textbookTable), BorderLayout.CENTER);
        
        // User panel
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        
        // Add tabs
        tabbedPane.addTab("Textbooks", textbookPanel);
        tabbedPane.addTab("Users", userPanel);
        
        // Search panel
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(soldFilterButton);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(logoutButton);
        
        // Main layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(searchPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }

    // Getters
    public JButton getDeleteButton() { return deleteButton; }
    public JButton getRefreshButton() { return refreshButton; }
    public JButton getLogoutButton() { return logoutButton; }
    public JButton getSoldFilterButton() { return soldFilterButton; }
    public JButton getSearchButton() { return searchButton; }
    public String getSearchQuery() { return searchField.getText(); }
    public JTable getTextbookTable() { return textbookTable; }
    public JTable getUserTable() { return userTable; }
    
    public void updateTextbookTable(Object[][] data, String[] columns) {
        textbookTable.setModel(new DefaultTableModel(data, columns));
    }
    
    public void updateUserTable(Object[][] data, String[] columns) {
        userTable.setModel(new DefaultTableModel(data, columns));
    }
}