package controller;

import model.UserDAO;
import view.RegistrationView;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class RegistrationController {
    private final RegistrationView view;
    private final UserDAO userDao;

    public RegistrationController(RegistrationView view, UserDAO userDao) {
        this.view = view;
        this.userDao = userDao;
        setupListeners();
    }

    private void setupListeners() {
        view.getRegisterButton().addActionListener(this::attemptRegistration);
    }

    private void attemptRegistration(ActionEvent e) {
        try {
            String username = view.getUsername();
            String password = view.getPassword();
            String email = view.getEmail();

            // Validate inputs
            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                view.showError("All fields are required");
                return;
            }

            if (password.length() < 6) {
                view.showError("Password must be at least 6 characters");
                return;
            }

            if (userDao.registerUser(username, password, email)) {
                view.showSuccess("Registration successful! Please login.");
                view.dispose();
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                view.showError(ex.getMessage()); // Shows duplicate username/email
            } else {
                view.showError("Registration failed: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}