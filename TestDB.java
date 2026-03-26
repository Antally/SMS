import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to XAMPP MySQL
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC",
                "root", ""   // default user/pass
            );

            System.out.println("Connected!");
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
