package User;

import Jdbc_Connection.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class FlightBookingUI extends JFrame {
    private String travelId;
    private final JTable flightTable;

    public FlightBookingUI() {
        setTitle("Flight Booking");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null); // Center the window
        flightTable = new JTable();
        JScrollPane flightScrollPane = new JScrollPane(flightTable);
        flightScrollPane.setPreferredSize(new Dimension(800, 200));

        // Components
        JLabel headingLabel = new JLabel("Book Your Ticket!");
        headingLabel.setForeground(new Color(34, 40, 49)); // Heading color 222831
        headingLabel.setFont(new Font("Poppins", Font.BOLD, 24)); // Heading font
        headingLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Center align the heading

        // Name section
        JLabel nameLabel = new JLabel("Name ");
        nameLabel.setForeground(new Color(75, 118, 120)); // Color 4B7678
        nameLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        JTextField nameField = new JTextField(40);
        nameField.setBackground(new Color(217, 217, 217)); // Text field background color D9D9D9

        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        namePanel.add(nameLabel);
        namePanel.add(nameField);
        namePanel.setMaximumSize(new Dimension(1440, 1024)); // Limit the width

        // Passport Number section
        JLabel passportLabel = new JLabel("Passport Number ");
        passportLabel.setForeground(new Color(75, 118, 120)); // Color 4B7678
        passportLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        JTextField passportField = new JTextField(40);
        passportField.setBackground(new Color(217, 217, 217)); // Text field background color D9D9D9

        JPanel passportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        passportPanel.add(passportLabel);
        passportPanel.add(passportField);
        passportPanel.setMaximumSize(new Dimension(1440, 1024)); // Limit the width

        // Travel ID section
        JLabel travelIdLabel = new JLabel("Travel ID ");
        travelIdLabel.setForeground(new Color(75, 118, 120)); // Color 4B7678
        travelIdLabel.setFont(new Font("Poppins", Font.BOLD, 18));
        JTextField travelIdField = new JTextField(40);
        travelIdField.setBackground(new Color(217, 217, 217)); // Text field background color D9D9D9

        JPanel travelIdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        travelIdPanel.add(travelIdLabel);
        travelIdPanel.add(travelIdField);
        travelIdPanel.setMaximumSize(new Dimension(1440, 1024)); // Limit the width

        // Buttons
        JButton bookButton = new JButton("Book Now");
        JButton cancelButton = new JButton("Go Back");
        bookButton.setBackground(new Color(34, 40, 49));
        bookButton.setForeground(new Color(238, 238, 238));
        cancelButton.setBackground(new Color(34, 40, 49));
        cancelButton.setForeground(new Color(238, 238, 238));
        bookButton.setFont(new Font("Poppins", Font.BOLD, 15));
        cancelButton.setFont(new Font("Poppins", Font.BOLD, 15));

        // Layout
        JPanel panel = new JPanel(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);

        panel.add(headingLabel, gbc);
        gbc.gridy++;
        // Name
        gbc.gridy++;
        panel.add(nameLabel, gbc);
        gbc.gridx++;
        panel.add(nameField, gbc);

        // Passport Number
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(passportLabel, gbc);
        gbc.gridx++;
        panel.add(passportField, gbc);

        // Travel ID
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(travelIdLabel, gbc);
        gbc.gridx++;
        panel.add(travelIdField, gbc);

        // Flight Table
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(flightScrollPane, gbc);

        // Buttons
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 5;
        panel.add(bookButton, gbc);
        gbc.gridy++;
        panel.add(cancelButton, gbc);

        // Action Listeners
        bookButton.addActionListener(_ -> {
            // Get input details from GUI components
            String passengerName = nameField.getText();
            String passportNumber = passportField.getText();
            travelId = travelIdField.getText();
            // Perform booking logic
            bookFlight(passengerName, passportNumber);
        });

        cancelButton.addActionListener(_ -> {
            // Close the window
            dispose();
        });

        // Populate flight list
        populateFlightTable();
        add(panel);
    }

    private void populateFlightTable() {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT * FROM travel_details";
            try (PreparedStatement statement = connection.prepareStatement(query);
                    ResultSet resultSet = statement.executeQuery()) {

                // Getting column names
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();
                Vector<String> columnNames = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    columnNames.add(metaData.getColumnName(i));
                }

                // Getting data
                Vector<Vector<Object>> data = new Vector<>();
                while (resultSet.next()) {
                    Vector<Object> row = new Vector<>();
                    for (int i = 1; i <= columnCount; i++) {
                        row.add(resultSet.getObject(i));
                    }
                    data.add(row);
                }

                DefaultTableModel model = new DefaultTableModel(data, columnNames);
                flightTable.setModel(model);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error retrieving flight data from database");
        }
    }

    /** Takes a seat and creates the ticket in one transaction, so a flight can't be overbooked. */
    private void bookFlight(String passengerName, String passportNumber) {
        if (passengerName.isBlank() || passportNumber.isBlank()) {
            JOptionPane.showMessageDialog(null, "Enter a name and passport number.");
            return;
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement takeSeat = connection.prepareStatement(
                    "UPDATE travel_details SET available_seats = available_seats - 1 WHERE travel_id = ? AND available_seats > 0")) {
                takeSeat.setString(1, travelId.trim());
                if (takeSeat.executeUpdate() == 0) {
                    connection.rollback();
                    JOptionPane.showMessageDialog(null, "No seats left, or no flight with that travel ID.");
                    return;
                }
            }
            int ticketNumber;
            try (PreparedStatement ticket = connection.prepareStatement(
                    "INSERT INTO ticket_details (passenger_name, passport_number, travel_id, flight_num, seat_number) "
                            + "SELECT ?, ?, t.travel_id, t.flight_num, "
                            + "(SELECT COALESCE(MAX(CAST(d.seat_number AS UNSIGNED)), 0) + 1 FROM ticket_details d WHERE d.travel_id = t.travel_id) "
                            + "FROM travel_details t WHERE t.travel_id = ?",
                    Statement.RETURN_GENERATED_KEYS)) {
                ticket.setString(1, passengerName.trim());
                ticket.setString(2, passportNumber.trim());
                ticket.setString(3, travelId.trim());
                ticket.executeUpdate();
                try (ResultSet keys = ticket.getGeneratedKeys()) {
                    keys.next();
                    ticketNumber = keys.getInt(1);
                }
            }
            connection.commit();
            populateFlightTable();
            JOptionPane.showMessageDialog(null, "Booking confirmed! Ticket Number: " + ticketNumber);
        } catch (SQLException ex) {
            // Closing the connection without a commit undoes the booking
            JOptionPane.showMessageDialog(null, "Error occurred while booking the ticket: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FlightBookingUI().setVisible(true));
    }
}
