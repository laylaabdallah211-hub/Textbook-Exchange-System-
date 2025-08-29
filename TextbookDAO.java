package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TextbookDAO {
    
    // Define valid conditions that match your ENUM
    private static final String[] VALID_CONDITIONS = {"new", "like new", "good", "fair"};
    
    /**
     * Adds a new textbook to the database
     * @param textbook Textbook object containing listing details
     * @return true if insertion was successful
     * @throws SQLException if database access error occurs
     */
    public boolean addTextbook(Textbook textbook) throws SQLException {
        String sql = "INSERT INTO textbooks (title, author, isbn, price, book_condition, seller_id, show_email) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, textbook.getTitle());
            pstmt.setString(2, textbook.getAuthor());
            pstmt.setString(3, textbook.getIsbn());
            pstmt.setDouble(4, textbook.getPrice());
            pstmt.setString(5, validateAndFormatCondition(textbook.getCondition()));
            pstmt.setInt(6, textbook.getSellerId());
            pstmt.setBoolean(7, textbook.isShowEmail());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        textbook.setTextbookId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    /**
     * Marks a textbook as sold in the database
     * @param textbookId ID of the textbook to mark as sold
     * @param sellerId ID of the seller (for verification)
     * @return true if update was successful, false otherwise
     * @throws SQLException if database access error occurs
     */
    public boolean markAsSold(int textbookId, int sellerId) throws SQLException {
        String sql = "UPDATE textbooks SET sold = TRUE WHERE textbook_id = ? AND seller_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, textbookId);
            pstmt.setInt(2, sellerId);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Retrieves seller's email for a textbook if they've chosen to show it
     * @param textbookId ID of the textbook
     * @return seller's email or "Contact via system" if email not shown
     * @throws SQLException if database access error occurs
     */
    public String getSellerEmail(int textbookId) throws SQLException {
        String sql = "SELECT u.email FROM users u JOIN textbooks t ON u.user_id = t.seller_id " +
                     "WHERE t.textbook_id = ? AND t.show_email = TRUE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, textbookId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getString("email") : "Contact via system";
            }
        }
    }

    /**
     * Validates and formats the book condition to match database ENUM
     */
    private String validateAndFormatCondition(String condition) {
        if (condition == null) {
            return "good"; // default value
        }
        
        // Normalize the input
        String normalized = condition.toLowerCase().trim();
        
        // Check against valid conditions
        for (String valid : VALID_CONDITIONS) {
            if (valid.equalsIgnoreCase(normalized)) {
                return valid; // return the properly formatted version
            }
        }
        
        return "good"; // fallback to default if invalid
    }

    /**
     * Formats condition from database for display
     */
    private String formatConditionForDisplay(String dbCondition) {
        if (dbCondition == null || dbCondition.isEmpty()) {
            return "Good"; // default display value
        }
        
        // Capitalize each word
        String[] words = dbCondition.split(" ");
        StringBuilder result = new StringBuilder();
        
        for (String word : words) {
            if (word.length() > 0) {
                result.append(word.substring(0, 1).toUpperCase())
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
            }
        }
        
        return result.toString().trim();
    }
    
    public Object[][] getAllTextbooksArray() throws SQLException {
        String sql = "SELECT t.textbook_id, t.title, t.author, t.price, t.book_condition, u.username " +
                     "FROM textbooks t JOIN users u ON t.seller_id = u.user_id " +
                     "WHERE t.sold = FALSE";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("textbook_id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getDouble("price"),
                    formatConditionForDisplay(rs.getString("book_condition")),
                    rs.getString("username")
                };
                rows.add(row);
            }
            
            return rows.toArray(new Object[0][]);
        }
    }

   public Object[][] searchTextbooks(String title, Double maxPrice, String condition, Boolean soldStatus) throws SQLException {
    StringBuilder sql = new StringBuilder(
        "SELECT t.textbook_id, t.title, t.author, t.price, t.book_condition, u.username, " +
        "IF(t.sold, 'Sold', 'Active') as status " +
        "FROM textbooks t JOIN users u ON t.seller_id = u.user_id WHERE 1=1"
    );

    List<Object> params = new ArrayList<>();

    if (title != null && !title.isEmpty()) {
        sql.append(" AND t.title LIKE ?");
        params.add("%" + title + "%");
    }

    if (maxPrice != null) {
        sql.append(" AND t.price <= ?");
        params.add(maxPrice);
    }

    if (condition != null && !condition.isEmpty()) {
        sql.append(" AND t.book_condition = ?");
        params.add(validateAndFormatCondition(condition));
    }

    if (soldStatus != null) {
        sql.append(" AND t.sold = ?");
        params.add(soldStatus);
    }

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
        
        for (int i = 0; i < params.size(); i++) {
            pstmt.setObject(i + 1, params.get(i));
        }

        ResultSet rs = pstmt.executeQuery();
        List<Object[]> rows = new ArrayList<>();
        
        while (rs.next()) {
            Object[] row = {
                rs.getInt("textbook_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getDouble("price"),
                formatConditionForDisplay(rs.getString("book_condition")),
                rs.getString("username"),
                rs.getString("status")
            };
            rows.add(row);
        }
        return rows.toArray(new Object[0][]);
    }
}

public Object[][] getAllTextbooksForAdmin(Boolean soldStatus) throws SQLException {
    StringBuilder sql = new StringBuilder(
        "SELECT t.textbook_id, t.title, t.author, t.price, t.book_condition, " +
        "u.username, IF(t.sold, 'Sold', 'Active') as status " +
        "FROM textbooks t JOIN users u ON t.seller_id = u.user_id"
    );

    if (soldStatus != null) {
        sql.append(" WHERE t.sold = ").append(soldStatus);
    }

    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql.toString())) {
        
        List<Object[]> rows = new ArrayList<>();
        while (rs.next()) {
            Object[] row = {
                rs.getInt("textbook_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getDouble("price"),
                formatConditionForDisplay(rs.getString("book_condition")),
                rs.getString("username"),
                rs.getString("status")
            };
            rows.add(row);
        }
        return rows.toArray(new Object[0][]);
    }
}

    public boolean deleteTextbook(int textbookId) throws SQLException {
        String sql = "DELETE FROM textbooks WHERE textbook_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, textbookId);
            return pstmt.executeUpdate() > 0;
        }
    }
}