package controller;

import model.Textbook;
import model.TextbookDAO;
import model.User;
import model.UserDAO;
import view.DashboardView;
import view.LoginView;
import view.AddTextView;
import view.ContactSellerView;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;
import java.sql.SQLException;

public class DashboardController {
    private final DashboardView view;
    private final TextbookDAO textbookDao;
    private final User currentUser;
    private final UserDAO userDao;
    private static final String[] COLUMN_NAMES = {"ID", "Title", "Author", "Price", "Condition", "Seller"};

    public DashboardController(DashboardView view, TextbookDAO textbookDao, UserDAO userDao, User currentUser) {
        this.view = view;
        this.textbookDao = textbookDao;
        this.userDao = userDao;
        this.currentUser = currentUser;
        initializeController();
    }

    private void initializeController() {
        loadTextbooks();
        setupEventHandlers();
        updateWelcomeMessage();
    }

    private void updateWelcomeMessage() {
        view.setTitle("Textbook Exchange - Welcome " + currentUser.getUsername());
    }

    private void loadTextbooks() {
        try {
            Object[][] textbookData = textbookDao.getAllTextbooksArray();
            view.updateTableData(textbookData, COLUMN_NAMES);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error loading textbooks: " + e.getMessage());
        }
    }

    private void setupEventHandlers() {
        view.getAddButton().addActionListener(this::addTextbook);
        view.getMarkSoldButton().addActionListener(this::markAsSold);
        view.getMessageButton().addActionListener(this::messageSeller);
        view.getLogoutButton().addActionListener(this::logout);
        view.getSearchField().addActionListener(e -> searchTextbooks());
        view.getFilterCombo().addActionListener(e -> searchTextbooks());
    }

    private void addTextbook(ActionEvent e) {
        AddTextView addView = new AddTextView(view);
        
        addView.addSubmitListener(ev -> {
            try {
                if (validateTextbookInput(addView)) {
                    Textbook textbook = new Textbook(
                        addView.getTitle(),
                        addView.getAuthor(),
                        addView.getIsbn(),
                        addView.getPrice(),
                        addView.getCondition(),
                        currentUser.getUserId(),
                        addView.showEmail()
                    );
                    
                    if (textbookDao.addTextbook(textbook)) {
                        loadTextbooks();
                        addView.dispose();
                        JOptionPane.showMessageDialog(view, "Textbook added successfully!");
                    }
                }
            } catch (SQLException ex) {
                addView.showError("Error adding textbook: " + ex.getMessage());
            }
        });
        
        addView.addCancelListener(ev -> addView.dispose());
        addView.setVisible(true);
    }

    private boolean validateTextbookInput(AddTextView view) {
        if (view.getTitle().isEmpty()) {
            view.showError("Title is required");
            return false;
        }
        if (view.getPrice() <= 0) {
            view.showError("Price must be positive");
            return false;
        }
        return true;
    }

    private void markAsSold(ActionEvent e) {
        int selectedRow = view.getTextbookTable().getSelectedRow();
        if (selectedRow >= 0) {
            int textbookId = (int) view.getTextbookTable().getValueAt(selectedRow, 0);
            try {
                if (textbookDao.markAsSold(textbookId, currentUser.getUserId())) {
                    loadTextbooks();
                    JOptionPane.showMessageDialog(view, "Textbook marked as sold!");
                } else {
                    JOptionPane.showMessageDialog(view, "You can only mark your own textbooks as sold");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view, "Error marking as sold: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(view, "Please select a textbook first");
        }
    }

    private void messageSeller(ActionEvent e) {
        int selectedRow = view.getTextbookTable().getSelectedRow();
        if (selectedRow >= 0) {
            String sellerName = (String) view.getTextbookTable().getValueAt(selectedRow, 5);
            int textbookId = (int) view.getTextbookTable().getValueAt(selectedRow, 0);
            
            try {
                String sellerEmail = textbookDao.getSellerEmail(textbookId);
                ContactSellerView contactView = new ContactSellerView(view, sellerName, sellerEmail);
                contactView.addMessageListener(ev -> {
                    String message = contactView.getMessage();
                    // In a real app, you would send this message to the seller
                    JOptionPane.showMessageDialog(contactView, 
                        "Message sent to seller!\n\n" +
                        "Message: " + message + "\n" +
                        "Seller email: " + sellerEmail);
                    contactView.dispose();
                });
                contactView.setVisible(true);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view, "Error contacting seller: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(view, "Please select a textbook first");
        }
    }

    private void searchTextbooks() {
        try {
            String searchTerm = view.getSearchField().getText();
            String conditionFilter = (String) view.getFilterCombo().getSelectedItem();
            
            if ("All".equals(conditionFilter)) {
                conditionFilter = null;
            }
            
            Object[][] textbookData = textbookDao.searchTextbooks(
                searchTerm.isEmpty() ? null : searchTerm,
                null, // No price filter in UI yet
                conditionFilter,
                false // Only show unsold books in dashboard view
            );
            
            view.updateTableData(textbookData, COLUMN_NAMES);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(view, "Error searching textbooks: " + e.getMessage());
        }
    }

    private void logout(ActionEvent e) {
        view.dispose();
        LoginView loginView = new LoginView();
        new LoginController(loginView, userDao);
        loginView.setVisible(true);
    }
}