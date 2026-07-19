package Lion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateTable {

    public static void main(String[] args) {
        // Database connection details
        String url = "jdbc:mysql://localhost:3306/kartikeyadb"; // Database URL
        String user = "root"; // Database username
        String password = "Kartikeya@2909"; // Database password

        // SQL statement to create table
        String sql = "CREATE TABLE student (name VARCHAR(15), email VARCHAR(20))";

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish Connection
            Connection con = DriverManager.getConnection(url, user, password);

            // Create Statement
            Statement stmt = con.createStatement();

            // Execute the SQL query
            stmt.executeUpdate(sql);

            // Close connection
            con.close();

            System.out.println("Table Created Successfully!");

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}
