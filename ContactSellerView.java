package view;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;

public class ContactSellerView extends JDialog {
    private JButton copyButton;
    private JButton messageButton;
    private JTextArea messageArea;

    public ContactSellerView(JFrame parent, String sellerName, String sellerEmail) {
        super(parent, "Contact Seller", true);
        setSize(400, 250);
        setLocationRelativeTo(parent);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Seller info
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.add(new JLabel("Seller: " + sellerName));
        infoPanel.add(new JLabel("Email: " + sellerEmail));
        panel.add(infoPanel, BorderLayout.NORTH);

        // Message area (optional)
        messageArea = new JTextArea(5, 20);
        messageArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(messageArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        copyButton = new JButton("Copy Email");
        copyButton.addActionListener(e -> {
            StringSelection stringSelection = new StringSelection(sellerEmail);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(stringSelection, null);
            JOptionPane.showMessageDialog(this, "Email copied to clipboard!");
        });
        
        messageButton = new JButton("Send Message");
        buttonPanel.add(copyButton);
        buttonPanel.add(messageButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
    }

    public void addMessageListener(java.awt.event.ActionListener listener) {
        messageButton.addActionListener(listener);
    }
    
    public String getMessage() {
        return messageArea.getText();
    }
}
