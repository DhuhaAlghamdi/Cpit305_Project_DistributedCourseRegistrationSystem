package prooject305;

import java.sql.*;

/**
 *
 * @author dhuha
 */
public class SaveCourseToDB {
    
    public static void saveCourse(int studentID, String studentName,
                                  String courseCode, String courseName,
                                  int grade) {

        Connection con = null;
        PreparedStatement pst = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String user = "root";
            String password = "meeem00212345";

            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/project305_db?user=" + user + "&password=" + password
            );

            String sql = "INSERT INTO studentcourses "
                       + "(StudentID, StudentName, CourseCode, CourseName, Grade) "
                       + "VALUES (?, ?, ?, ?, ?)";

            pst = con.prepareStatement(sql);

            pst.setInt(1, studentID);
            pst.setString(2, studentName);
            pst.setString(3, courseCode);
            pst.setString(4, courseName);
            pst.setInt(5, grade);

            pst.executeUpdate();

            System.out.println("Course saved successfully in database.");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (pst != null) pst.close();
                if (con != null) con.close();
            } catch (SQLException ignored) {}
        }
    }
}