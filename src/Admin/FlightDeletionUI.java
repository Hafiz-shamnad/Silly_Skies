package Admin;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import Jdbc_Connection.DatabaseConnection;

public class FlightDeletionUI extends JFrame {

  public FlightDeletionUI() {
    setTitle("Delete Flight");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(600, 400);
    setLocationRelativeTo(null); // Center the window
    getContentPane().setBackground(new Color(238, 238, 238)); // Set background color

    // Components
    JLabel flightNumberLabel = new JLabel("Flight Number:");
    JTextField flightNumberField = new JTextField(20);
    JLabel travelLabel = new JLabel("Travel ID");
    JTextField travelField = new JTextField(20);
    JButton deleteButton = new JButton("Delete");
    JButton gobackButton = new JButton("Go Back");

    Font labelFont = new Font("Poppins", Font.BOLD, 15);
    Font textFieldFont = new Font("Poppins", Font.PLAIN, 14);
    Color labelColor = new Color(75, 118, 120);
    Color textFieldColor = new Color(217, 217, 217);
    Color buttonBgColor = new Color(34, 40, 49);
    Color buttonTextColor = new Color(238, 238, 238);

    flightNumberLabel.setFont(labelFont);
    flightNumberLabel.setForeground(labelColor);

    travelLabel.setFont(labelFont);
    travelLabel.setForeground(labelColor);

    flightNumberField.setBackground(textFieldColor);
    flightNumberField.setFont(textFieldFont);

    travelField.setBackground(textFieldColor);
    travelField.setFont(textFieldFont);

    deleteButton.setBackground(buttonBgColor); // Set button color
    deleteButton.setForeground(buttonTextColor); // Set button text color

    gobackButton.setBackground(buttonBgColor); // Set button color
    gobackButton.setForeground(buttonTextColor); // Set button text color

    // Layout
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    panel.setBackground(new Color(240, 240, 240)); // Set panel background color

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(5, 5, 5, 5);

    panel.add(flightNumberLabel, gbc);
    gbc.gridx++;
    panel.add(flightNumberField, gbc);

    gbc.gridy++;
    gbc.gridx = 0;
    panel.add(travelLabel, gbc);
    gbc.gridx++;
    panel.add(travelField, gbc);

    gbc.gridy++;
    gbc.gridx = 0;
    gbc.gridwidth = 2;
    panel.add(gobackButton, gbc);
    gbc.anchor = GridBagConstraints.EAST;
    panel.add(deleteButton, gbc);

    // Action Listener
    deleteButton.addActionListener(
        _ -> {
          try {
            deleteFlight(flightNumberField.getText().trim(), Integer.parseInt(travelField.getText().trim()));
          } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "The travel ID must be a number.");
          }
        });

    gobackButton.addActionListener(_ -> {
      dispose();
      new AdminEntryUI().setVisible(true);
    });

    add(panel);
  }

  // Deletes one scheduled journey and its bookings. The aircraft itself stays.
  private void deleteFlight(String flightNumber, int travelId) {
    try (Connection connection = DatabaseConnection.getConnection()) {
      connection.setAutoCommit(false);
      try (PreparedStatement count = connection.prepareStatement(
              "SELECT COUNT(*) FROM ticket_details WHERE travel_id = ?");
          PreparedStatement tickets = connection.prepareStatement(
              "DELETE FROM ticket_details WHERE travel_id = ?");
          PreparedStatement travel = connection.prepareStatement(
              "DELETE FROM travel_details WHERE travel_id = ? AND flight_num = ?")) {
        count.setInt(1, travelId);
        int booked;
        try (ResultSet result = count.executeQuery()) {
          result.next();
          booked = result.getInt(1);
        }
        int answer = JOptionPane.showConfirmDialog(this,
            "Delete this flight and its " + booked + " booking(s)?", "Delete Flight", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
          return;
        }

        tickets.setInt(1, travelId);
        tickets.executeUpdate();
        travel.setInt(1, travelId);
        travel.setString(2, flightNumber);
        if (travel.executeUpdate() == 0) {
          connection.rollback(); // wrong flight number: keep the bookings
          JOptionPane.showMessageDialog(this, "No flight matches those details.");
          return;
        }
        connection.commit();
        JOptionPane.showMessageDialog(this, "Flight " + flightNumber + " (travel ID " + travelId + ") has been deleted.");
      }
    } catch (SQLException ex) {
      ex.printStackTrace();
      JOptionPane.showMessageDialog(this, "Error deleting flight: " + ex.getMessage());
    }
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> new FlightDeletionUI().setVisible(true));
  }
}
