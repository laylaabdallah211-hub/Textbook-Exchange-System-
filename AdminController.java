package controller;

import model.TextbookDAO;
import model.UserDAO;
import model.User;
import view.AdminDashboardView;
import view.LoginView;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class AdminController {
    private final AdminDashboardView view;
    private final TextbookDAO textbookDao;
    private final UserDAO userDao;
    private final User currentAdmin;
    private static final String[] COLUMN_NAMES = {"ID", "Title", "Author", "Price", "Condition", "Seller", "Status"};

    public AdminController(AdminDashboardView view, TextbookDAO textbookDao, 
                         UserDAO userDao, User currentAdmin) {
        this.view = view;
        this.textbookDao = textbookDao;
        this.userDao = userDao;
        this.currentAdmin = currentAdmin;
        initializeController();
    }

    private void initializeController() {
        view.setTitle("Admin Dashboard - Logged in as: " + currentAdmin.getUsername());
        logAdminAction("Logged into admin dashboard");
        loadAllTextbooks();
        loadAllUsers();
        setupEventHandlers();
    }

    private void logAdminAction(String action) {
        try {
            userDao.logAdminAction(currentAdmin.getUserId(), action);
        } catch (SQLException e) {
            System.err.println("Failed to log admin action: " + action);
            e.printStackTrace();
        }
    }

    private void loadAllTextbooks() {
        try {
            Object[][] textbookData = textbookDao.getAllTextbooksForAdmin(null);
            view.updateTextbookTable(textbookData, COLUMN_NAMES);
            logAdminAction("Viewed all textbooks");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error loading textbooks: " + e.getMessage());
            logAdminAction("Failed to load textbooks: " + e.getMessage());
        }
    }

    private void loadAllUsers() {
        try {
            Object[][] userData = userDao.getAllUsersForAdmin();
            String[] columnNames = {"ID", "Username", "Email", "Status", "Admin"};
            view.updateUserTable(userData, columnNames);
            logAdminAction("Viewed all users");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error loading users: " + e.getMessage());
            logAdminAction("Failed to load users: " + e.getMessage());
        }
    }

    private void setupEventHandlers() {
        view.getDeleteButton().addActionListener(this::deleteSelectedTextbook);
        view.getRefreshButton().addActionListener(e -> {
            logAdminAction("Clicked refresh button");
            loadAllTextbooks();
            loadAllUsers();
        });
        view.getLogoutButton().addActionListener(this::logout);
        
        view.getSoldFilterButton().addActionListener(e -> {
            try {
                Object[][] data = textbookDao.getAllTextbooksForAdmin(true);
                view.updateTextbookTable(data, COLUMN_NAMES);
                logAdminAction("Filtered to show sold textbooks");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view, "Error loading sold books: " + ex.getMessage());
                logAdminAction("Failed to filter sold textbooks: " + ex.getMessage());
            }
        });

        view.getSearchButton().addActionListener(e -> {
            try {
                String query = view.getSearchQuery();
                Object[][] data = textbookDao.searchTextbooks(query, null, null, null);
                view.updateTextbookTable(data, COLUMN_NAMES);
                logAdminAction("Searched textbooks with query: " + query);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view, "Search failed: " + ex.getMessage());
                logAdminAction("Failed search with query: " + view.getSearchQuery() + " - Error: " + ex.getMessage());
            }
        });
    }

    private void deleteSelectedTextbook(ActionEvent e) {
        int selectedRow = view.getTextbookTable().getSelectedRow();
        if (selectedRow >= 0) {
            int textbookId = (int) view.getTextbookTable().getValueAt(selectedRow, 0);
            String textbookTitle = (String) view.getTextbookTable().getValueAt(selectedRow, 1);
            
            try {
                if (textbookDao.deleteTextbook(textbookId)) {
                    loadAllTextbooks();
                    String message = "Deleted textbook ID: " + textbookId + " - Title: " + textbookTitle;
                    JOptionPane.showMessageDialog(view, "Textbook deleted successfully!");
                    logAdminAction(message);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view, "Error deleting textbook: " + ex.getMessage());
                logAdminAction("Failed to delete textbook ID: " + textbookId + " - Error: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(view, "Please select a textbook first");
            logAdminAction("Attempted to delete textbook without selection");
        }
    }

    private void logout(ActionEvent e) {
        logAdminAction("Logged out of admin dashboard");
        view.dispose();
        LoginView loginView = new LoginView();
        new LoginController(loginView, userDao);
        loginView.setVisible(true);
    }
}