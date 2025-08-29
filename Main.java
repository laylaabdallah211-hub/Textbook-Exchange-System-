package com.mycompany.textbookexchange;

import model.UserDAO;
import model.TextbookDAO;
import view.LoginView;
import controller.LoginController;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Initialize DAOs
        UserDAO userDao = new UserDAO();
        TextbookDAO textbookDao = new TextbookDAO();
        
        // Start the application
        LoginView loginView = new LoginView();
        new LoginController(loginView, userDao);
        loginView.setVisible(true);
    }
}