package prooject305;

import java.sql.*;

/**
 *
 * @author dhuha
 */
public class SaveStudentToDB {
     private static final String USER = "root";
    private static final String PASSWORD = "meeem00212345";
    private static final String DB_NAME = "project305_db";

    public static void save(String name, int id) {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/" + DB_NAME;

            con = DriverManager.getConnection(url, USER, PASSWORD);

            String sql = "INSERT INTO studentsinformation (StudentID, StudentName) VALUES (?, ?)";
            pst = con.prepareStatement(sql);

            pst.setInt(1, id);
            pst.setString(2, name);

            int rows = pst.executeUpdate();
            System.out.println("Inserted rows: " + rows + " (ID=" + id + ", Name=" + name + ")");

        } catch (Exception e) {
            System.out.println("Error while saving student:");
            e.printStackTrace();
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException ignored) {}
        }
    }
}