package model;

public class Textbook {
    private int textbookId;
    private String title;
    private String author;
    private String isbn;
    private double price;
    private String condition;
    private int sellerId;
    private boolean showEmail;
    private String sellerEmail;
    private boolean sold;

    // Constructor without textbookId (for new textbooks)
    public Textbook(String title, String author, String isbn, 
                   double price, String condition, int sellerId, boolean showEmail) {
        this(0, title, author, isbn, price, condition, sellerId, showEmail);
    }

    // Constructor with all fields
    public Textbook(int textbookId, String title, String author, String isbn, 
                   double price, String condition, int sellerId, boolean showEmail) {
        this.textbookId = textbookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.condition = condition;
        this.sellerId = sellerId;
        this.showEmail = showEmail;
        this.sold = false;
    }
    // Getters and setters
    public int getTextbookId() { return textbookId; }
    public void setTextbookId(int textbookId) { this.textbookId = textbookId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public int getSellerId() { return sellerId; }
    public void setSellerId(int sellerId) { this.sellerId = sellerId; }
    public boolean isShowEmail() { return showEmail; }
    public void setShowEmail(boolean showEmail) { this.showEmail = showEmail; }
    public boolean isSold() { return sold; }
    public void setSold(boolean sold) { this.sold = sold; }
}