package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    /**
     * Registers a new user in the database
     * @param username The username
     * @param password The password (will be hashed)
     * @param email The user's email
     * @return true if registration was successful
     * @throws SQLException if database error occurs or user already exists
     */
    public boolean registerUser(String username, String password, String email) throws SQLException {
        // First check if username or email already exists
        if (usernameExists(username)) {
            throw new SQLException("Username already exists", "23000", 1062);
        }
        if (emailExists(email)) {
            throw new SQLException("Email already exists", "23000", 1062);
        }

        String sql = "INSERT INTO users (username, password, email) VALUES (?, SHA2(?, 256), ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * Authenticates a user with username and password
     * @param username The username
     * @param password The password to check
     * @return true if authentication succeeds
     * @throws SQLException if database error occurs
     */
    public boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = SHA2(?, 256)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Checks if a username already exists in the database
     * @param username The username to check
     * @return true if username exists
     * @throws SQLException if database error occurs
     */
    private boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Checks if an email already exists in the database
     * @param email The email to check
     * @return true if email exists
     * @throws SQLException if database error occurs
     */
    private boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Gets the user ID for a given username
     * @param username The username to look up
     * @return The user ID
     * @throws SQLException if user not found or database error occurs
     */
    public int getUserId(String username) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }
        throw new SQLException("User not found");
    }

    /**
     * Gets the full User object for a given username
     * @param username The username to look up
     * @return User object with all details
     * @throws SQLException if user not found or database error occurs
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, email, is_admin, status FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setAdmin(rs.getBoolean("is_admin"));
                    user.setStatus(rs.getString("status"));
                    return user;
                }
            }
        }
        throw new SQLException("User not found");
    }

    /**
     * Checks if a user is an admin
     * @param username The username to check
     * @return true if user is admin
     * @throws SQLException if database error occurs
     */
    public boolean isAdmin(String username) throws SQLException {
        String sql = "SELECT is_admin FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getBoolean("is_admin");
            }
        }
    }

    /**
     * Gets all users for admin management
     * @return 2D array of user data
     * @throws SQLException if database error occurs
     */
    public Object[][] getAllUsersForAdmin() throws SQLException {
        String sql = "SELECT user_id, username, email, " +
                    "CASE WHEN status = 'active' THEN 'Active' ELSE 'Suspended' END as status, " +
                    "is_admin FROM users ORDER BY user_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("status"),
                    rs.getBoolean("is_admin")
                };
                rows.add(row);
            }
            return rows.toArray(new Object[0][]);
        }
    }

    /**
     * Logs an admin action in the database
     * @param adminId The ID of the admin performing the action
     * @param action Description of the action performed
     * @throws SQLException if database error occurs
     */
    public void logAdminAction(int adminId, String action) throws SQLException {
        if (action == null || action.trim().isEmpty()) {
            throw new IllegalArgumentException("Action description cannot be null or empty");
        }
        
        String sql = "INSERT INTO admin_logs (admin_id, action) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, adminId);
            pstmt.setString(2, action);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Failed to log admin action: " + action);
            throw new SQLException("Failed to log admin action", e);
        }
    }

    /**
     * Gets all admin logs with usernames for display
     * @return 2D array of log data [ID, Timestamp, Username, Action]
     * @throws SQLException if database error occurs
     */
    public Object[][] getAdminLogs() throws SQLException {
        String sql = "SELECT l.log_id, l.timestamp, u.username, l.action " +
                    "FROM admin_logs l JOIN users u ON l.admin_id = u.user_id " +
                    "ORDER BY l.timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("log_id"),
                    rs.getTimestamp("timestamp"),
                    rs.getString("username"),
                    rs.getString("action")
                };
                rows.add(row);
            }
            return rows.toArray(new Object[0][]);
        }
    }

    /**
     * Gets filtered admin logs for a specific user
     * @param adminId The admin ID to filter logs for
     * @return Filtered 2D array of log data
     * @throws SQLException if database error occurs
     */
    public Object[][] getAdminLogsForUser(int adminId) throws SQLException {
        String sql = "SELECT l.log_id, l.timestamp, u.username, l.action " +
                    "FROM admin_logs l JOIN users u ON l.admin_id = u.user_id " +
                    "WHERE l.admin_id = ? ORDER BY l.timestamp DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("log_id"),
                    rs.getTimestamp("timestamp"),
                    rs.getString("username"),
                    rs.getString("action")
                };
                rows.add(row);
            }
            return rows.toArray(new Object[0][]);
        }
    }

    /**
     * Toggles a user's status between active and suspended
     * @param userId The ID of the user to toggle
     * @return true if the update was successful
     * @throws SQLException if database error occurs
     */
    public boolean toggleUserStatus(int userId) throws SQLException {
        String sql = "UPDATE users SET status = IF(status='active','suspended','active') WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates a user's admin status
     * @param userId The ID of the user to update
     * @param makeAdmin true to make admin, false to revoke admin
     * @return true if the update was successful
     * @throws SQLException if database error occurs
     */
    public boolean updateAdminStatus(int userId, boolean makeAdmin) throws SQLException {
        String sql = "UPDATE users SET is_admin = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, makeAdmin);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        }
    }
}