package prooject305;

import java.sql.*;

/**
 *
 * @author dhuha
 */
public class CreateDB {
    

    public static void initializeDatabase() {

        Connection con = null;
        Statement st = null;

        try {
            // Download MySql Drive 
            Class.forName("com.mysql.cj.jdbc.Driver");

            String user = "root";
            String password = "meeem00212345";
 
           // Connect without selecting a specific database so it can be created if it doesn't exist
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/?user=" + user + "&password=" + password
            );

            st = con.createStatement();

           // Create the database if it does not already exist
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS project305_db");
            System.out.println("Database 'project305_db' ensured.");

            // Connect inside the database
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/project305_db?user=" + user + "&password=" + password
            );
            st = con.createStatement();

            // Students information table
            String createStudentsTable =
                "CREATE TABLE IF NOT EXISTS studentsinformation ("
                + "StudentID INT NOT NULL, "
                + "StudentName VARCHAR(255) NOT NULL, "
                + "PRIMARY KEY (StudentID))";

            st.executeUpdate(createStudentsTable);
            System.out.println("Table 'studentsinformation' ensured.");

            // the grades and courses table 
            String createCoursesTable =
                "CREATE TABLE IF NOT EXISTS studentcourses ("
                + "EntryID INT AUTO_INCREMENT PRIMARY KEY, "
                + "StudentID INT NOT NULL, "
                + "StudentName VARCHAR(255) NOT NULL, "
                + "CourseCode VARCHAR(50) NOT NULL, "
                + "CourseName VARCHAR(255) NOT NULL, "
                + "Grade INT NOT NULL "
                + ")";

            st.executeUpdate(createCoursesTable);
            System.out.println("Table 'studentcourses' ensured.");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (st != null) st.close();
                if (con != null) con.close();
            } catch (SQLException ignored) {}
        }

    }

    public static void main(String[] args) {
        initializeDatabase();
        System.out.println("Initialization complete.");
    }
}