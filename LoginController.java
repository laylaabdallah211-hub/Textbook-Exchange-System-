package controller;

import model.UserDAO;
import model.TextbookDAO;
import model.User;
import view.LoginView;
import view.DashboardView;
import view.AdminDashboardView;
import view.RegistrationView;
import java.awt.event.ActionEvent;
import javax.swing.JOptionPane;
import java.sql.SQLException;

public class LoginController {
    private final LoginView view;
    private final UserDAO userDao;
    private final TextbookDAO textbookDao;
    
    public LoginController(LoginView view, UserDAO userDao) {
        this.view = view;
        this.userDao = userDao;
        this.textbookDao = new TextbookDAO();
        
        this.view.addLoginListener(this::handleLogin);
        this.view.addRegisterListener(e -> showRegistrationView());
    }

    private void handleLogin(ActionEvent e) {
        try {
            String username = view.getUsername();
            String password = view.getPassword();
            
            if (userDao.authenticate(username, password)) {
                User currentUser = userDao.getUserByUsername(username);
                
                view.dispose();
                
                if (currentUser.isAdmin()) {
                    AdminDashboardView adminView = new AdminDashboardView();
                    new AdminController(adminView, textbookDao, userDao, currentUser);
                    adminView.setVisible(true);
                } else {
                    DashboardView dashboardView = new DashboardView();
                    new DashboardController(dashboardView, textbookDao, userDao, currentUser);
                    dashboardView.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(view, "Invalid credentials");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void showRegistrationView() {
        RegistrationView regView = new RegistrationView();
        new RegistrationController(regView, userDao);
        regView.setVisible(true);
    }
}