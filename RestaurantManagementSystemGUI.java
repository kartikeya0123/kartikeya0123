package Lion;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RestaurantManagementSystemGUI extends JFrame {
    /**0
	 * By using extends JFrame, the RestaurantManagementSystemGUI class is subclassing the JFrame class.
	 * Meaning it is inheriting all properties and behaviors (methods and fields) of the JFrame class.
	 */
	private static final long serialVersionUID = 1L;
	private Connection con;
    private JPanel mainPanel;
    private JPanel buttonPanel;

    public RestaurantManagementSystemGUI() {
        setTitle("Restaurant Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Title panel to show the system name
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 45, 45));  // Dark, fierce-looking background color
        JLabel titleLabel = new JLabel("The  Galactic  Cuisine", JLabel.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setForeground(new Color(255, 69, 0));  // Bold, contrasting text color

        // Add components to the title panel
        titlePanel.add(titleLabel);
        

        // Main panel to hold the image button initially
        mainPanel = new JPanel(new BorderLayout());
        buttonPanel = new JPanel(new GridLayout(8, 1));

        // Image button for the title
        JButton btnTitleImage = new JButton(new ImageIcon("title_image.jpg"));
        btnTitleImage.setBorderPainted(false);
        btnTitleImage.setContentAreaFilled(false);
        btnTitleImage.setFocusPainted(false);

        // Add action listener to the image button
        btnTitleImage.addActionListener(e -> showOperations());

        mainPanel.add(btnTitleImage, BorderLayout.CENTER);
        
        // Add title panel to the north and main panel to the center
        add(titlePanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        // Database connection
        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/restaurant_db", "kartikeya", "Kartikeya@2909");
            JOptionPane.showMessageDialog(this, "Connected to the database successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }

        setVisible(true);
    }

    private void showOperations() {
        mainPanel.setVisible(false); // Hide the main panel with the image button

        // Buttons for managing sections
        JButton btnManageCustomers = new JButton("Manage Customers");
        JButton btnManageMenu = new JButton("Manage Menu");
        JButton btnManageOrders = new JButton("Manage Orders");
        JButton btnManageEmployees = new JButton("Manage Employees");
        JButton btnExit = new JButton("Exit System");
        JButton btnTotalBill = new JButton("Generate Total Bill");
        JButton btnResetSystem = new JButton("Reset System");
        JButton btnDeleteAllIds = new JButton("Delete All IDs");

        // Set colors for buttons
        btnManageCustomers.setBackground(Color.CYAN);
        btnManageMenu.setBackground(Color.GREEN);
        btnManageOrders.setBackground(Color.ORANGE);
        btnManageEmployees.setBackground(Color.PINK);
        btnExit.setBackground(Color.RED);
        btnTotalBill.setBackground(Color.MAGENTA);
        btnResetSystem.setBackground(Color.BLUE);
        btnDeleteAllIds.setBackground(Color.DARK_GRAY);

        // Set text color for buttons
        btnManageCustomers.setForeground(Color.BLACK);
        btnManageMenu.setForeground(Color.BLACK);
        btnManageOrders.setForeground(Color.BLACK);
        btnManageEmployees.setForeground(Color.BLACK);
        btnExit.setForeground(Color.WHITE);
        btnTotalBill.setForeground(Color.WHITE);
        btnResetSystem.setForeground(Color.WHITE);
        btnDeleteAllIds.setForeground(Color.WHITE);

        // Add action listeners for buttons
        btnManageCustomers.addActionListener(e -> new ManagementGUI("Customers", con, new String[]{"CustomerID", "CustomerName"},
                new String[]{"Customer Name"}));
        btnManageMenu.addActionListener(e -> new ManagementGUI("MenuItems", con, new String[]{"ItemID", "ItemName", "Price"},
                new String[]{"Item Name", "Price"}));
        btnManageOrders.addActionListener(e -> new ManagementGUI("Orders", con, new String[]{"OrderID", "CustomerID", "ItemID", "Quantity"},
                new String[]{"Customer ID", "Item ID", "Quantity"}));
        btnManageEmployees.addActionListener(e -> new ManagementGUI("Employees", con, new String[]{"EmployeeID", "EmployeeName", "Position", "Salary"},
                new String[]{"Employee Name", "Position", "Salary"}));

        // Exit Button
        btnExit.addActionListener(e -> exitSystem());

        // Total Bill Button
        btnTotalBill.addActionListener(e -> generateTotalBillForCustomer());

        // Reset System Button
        btnResetSystem.addActionListener(e -> resetSystem());

        // Delete All IDs Button
        btnDeleteAllIds.addActionListener(e -> deleteAllIds());

        // Add buttons to the panel
        buttonPanel.add(btnManageCustomers);
        buttonPanel.add(btnManageMenu);
        buttonPanel.add(btnManageOrders);
        buttonPanel.add(btnManageEmployees);
        buttonPanel.add(btnExit);
        buttonPanel.add(btnTotalBill);
        buttonPanel.add(btnResetSystem);
        buttonPanel.add(btnDeleteAllIds);

        add(buttonPanel, BorderLayout.CENTER);
    }

    private void exitSystem() {
        System.exit(0);
    }

    private void generateTotalBillForCustomer() {
        String customerID = JOptionPane.showInputDialog(this, "Enter Customer ID:");
        if (customerID == null || customerID.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer ID is required!");
            return;
        }

        try {
            String query = "SELECT SUM(MenuItems.Price * Orders.Quantity) AS TotalBill FROM Orders " +
                    "JOIN MenuItems ON Orders.ItemID = MenuItems.ItemID WHERE Orders.CustomerID = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, customerID);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double totalBill = rs.getDouble("TotalBill");
                JOptionPane.showMessageDialog(this, "Total Bill for Customer ID " + customerID + ": ₹" + totalBill);
            } else {
                JOptionPane.showMessageDialog(this, "No orders found for the specified customer ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void resetSystem() {
        dispose();
        new RestaurantManagementSystemGUI();
    }

    private void deleteAllIds() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete all IDs and reset them?",
                "Confirm Delete All IDs",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Statement stmt = con.createStatement();
            stmt.executeUpdate("ALTER TABLE Customers AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE MenuItems AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE Orders AUTO_INCREMENT = 1");
            stmt.executeUpdate("ALTER TABLE Employees AUTO_INCREMENT = 1");
            JOptionPane.showMessageDialog(this, "All IDs reset successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RestaurantManagementSystemGUI::new);
    }
}

class ManagementGUI extends JFrame {
    /**
     * By extending JFrame, the ManagementGUI class inherits the functionality of JFrame. 
     * Which means it can represent a top-level window or frame. 
     * It can display UI components (buttons, labels, panels, etc.) inside that window.
	 */
	private static final long serialVersionUID = 1L;
	private Connection con;
    private String tableName;
    private String[] columnNames;
    public ManagementGUI(String tableName, Connection con, String[] columnNames, String[] inputFields) {
        this.tableName = tableName;
        this.con = con;
        this.columnNames = columnNames;
        setTitle(tableName + " Management");
        setSize(600, 500);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(inputFields.length + 1, 2));
        JTextField[] textFields = new JTextField[inputFields.length];

        for (int i = 0; i < inputFields.length; i++) {
            inputPanel.add(new JLabel(inputFields[i] + ":"));
            textFields[i] = new JTextField();
            inputPanel.add(textFields[i]);
        }

        JButton btnAdd = new JButton("Add");
        JButton btnView = new JButton("View");
        JButton btnDelete = new JButton("Delete");

        // Set colors for buttons
        btnAdd.setBackground(Color.BLUE);
        btnView.setBackground(Color.YELLOW);
        btnDelete.setBackground(Color.RED);

        // Set text color for buttons
        btnAdd.setForeground(Color.WHITE);
        btnView.setForeground(Color.BLACK);
        btnDelete.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);
        buttonPanel.add(btnDelete);

        inputPanel.add(buttonPanel);
        add(inputPanel, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // Add Action Listeners for CRUD operations
        btnAdd.addActionListener(e -> addRecord(textFields));
        btnView.addActionListener(e -> viewRecordsSeparately(textArea));
        btnDelete.addActionListener(e -> showDeleteMenu());

        setVisible(true);
    }

    private void addRecord(JTextField[] textFields) {
        // Step 1: Dynamically construct the query
        StringBuilder query = new StringBuilder("INSERT INTO " + tableName + " (");

        // Loop to add column names to the query
        for (int i = 1; i < columnNames.length; i++) { // Start from index 1 to skip the primary key
            query.append(columnNames[i]);
            if (i < columnNames.length - 1) {
                query.append(", ");
            }
        }

        query.append(") VALUES (");

        // Loop to add placeholder (?) to the query
        for (int i = 1; i < columnNames.length; i++) { // Start from index 1 to skip the primary key
            query.append("?");
            if (i < columnNames.length - 1) {
                query.append(", ");
            }
        }

        query.append(")");

        // Step 2: Prepare the SQL statement
        try (PreparedStatement ps = con.prepareStatement(query.toString())) {

            // Step 3: Set the parameters for each placeholder
            // Assuming textFields[] is the array with the correct number of text fields
            for (int i = 0; i < textFields.length; i++) {
                // Ensure textFields[i] is not null or empty before setting the value
                String value = textFields[i].getText().trim();
                if (value.isEmpty()) {
                    ps.setNull(i + 1, java.sql.Types.VARCHAR);  // Handle empty fields as NULL
                } else {
                    ps.setString(i + 1, value);  // Set value to the placeholder
                }
            }

            // Step 4: Execute the update
            ps.executeUpdate();

            // Step 5: Inform the user
            JOptionPane.showMessageDialog(this, "Record added successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void viewRecordsSeparately(JTextArea textArea) {
        try {
            String query = "SELECT * FROM " + tableName + " ORDER BY " + columnNames[0]; // Fetch all records ordered by ID
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            textArea.setText(""); // Clear previous content
            int recordCounter = 1;

            while (rs.next()) {
                textArea.append("Record " + recordCounter + ":\n");
                for (String column : columnNames) {
                    textArea.append(column + ": " + rs.getString(column) + "\n");
                }
                textArea.append("-------------------------------\n");
                recordCounter++;
            }

            if (recordCounter == 1) {
                JOptionPane.showMessageDialog(this, "No records found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void showDeleteMenu() {
        String[] options = {"Delete Single Record", "Delete All Records"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose a delete option",
                "Delete Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            deleteSingleRecord();
        } else if (choice == 1) {
            deleteAllRecords();
        }
    }

    private void deleteSingleRecord() {
        try {
            String id = JOptionPane.showInputDialog(this, "Enter ID of record to delete:");
            if (id == null || id.isEmpty()) return;

            // Delete associated records in Orders table first
            String deleteOrdersQuery = "DELETE FROM Orders WHERE CustomerID = ?";
            try (PreparedStatement psOrders = con.prepareStatement(deleteOrdersQuery)) {
                psOrders.setString(1, id);
                psOrders.executeUpdate();
            }

            // Delete the record from the main table
            String query = "DELETE FROM " + tableName + " WHERE " + columnNames[0] + " = ?";
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, id);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Record deleted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteAllRecords() {
        try {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete all records?",
                    "Confirm Delete All",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            // Delete associated records in Orders table first
            String deleteOrdersQuery = "DELETE FROM Orders";
            try (PreparedStatement psOrders = con.prepareStatement(deleteOrdersQuery)) {
                psOrders.executeUpdate();
            }

            // Delete all records from the main table
            String query = "DELETE FROM " + tableName;
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "All records deleted successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
