package User;

import Jdbc_Connection.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PaymentUI extends JFrame {
    public PaymentUI() {
        setTitle("Payment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null); // Center the window

        // Components
        JLabel cardNumberLabel = new JLabel("Card Number:");
        JTextField cardNumberField = new JTextField(20);
        JLabel expiryDateLabel = new JLabel("Expiry Date:");
        JTextField expiryDateField = new JTextField(10);
        JLabel cvvLabel = new JLabel("CVV:");
        JTextField cvvField = new JTextField(5);
        JButton payButton = new JButton("Pay");
        JButton cancelButton = new JButton("Cancel");

        // Layout
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);

        panel.add(cardNumberLabel, gbc);
        gbc.gridx++;
        panel.add(cardNumberField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(expiryDateLabel, gbc);
        gbc.gridx++;
        panel.add(expiryDateField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(cvvLabel, gbc);
        gbc.gridx++;
        panel.add(cvvField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(payButton, gbc);

        gbc.gridy++;
        panel.add(cancelButton, gbc);

        // Action Listeners
        payButton.addActionListener(_ -> {
            // Retrieve entered payment details
            String cardNumber = cardNumberField.getText();
            String expiryDate = expiryDateField.getText();
            String cvv = cvvField.getText();
            if (!cardNumber.replace(" ", "").matches("\\d{12,19}") || !expiryDate.matches("\\d{2}/\\d{2}") || !cvv.matches("\\d{3,4}")) {
                JOptionPane.showMessageDialog(null, "Check the card number, expiry date (MM/YY) and CVV.");
                return;
            }

            // Demo only: no money moves, and only the last four digits are saved
            String digits = cardNumber.replace(" ", "");
            String sql = "INSERT INTO payments (card_last4) VALUES (?)";
            try (Connection connection = DatabaseConnection.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, digits.substring(digits.length() - 4));
                statement.executeUpdate();
                JOptionPane.showMessageDialog(null, "Demo payment recorded. No money was charged.");
                dispose();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(_ -> {
            dispose(); // Close the window
        });

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentUI().setVisible(true));
    }
}
