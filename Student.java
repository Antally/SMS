import java.sql.*;

public class Student extends Person implements DatabaseOperations {
    private int id;
    private String course;
    private int marks;

    public Student(int id, String name, String email, String course, int marks) {
        super(name, email);
        this.id = id;
        this.course = course;
        this.marks = marks;
    }

    @Override
    public void displayInfo() {
        System.out.println("ID: " + id + " Name: " + name + " Email: " + email +
                           " Course: " + course + " Marks: " + marks);
    }

    @Override
    public void add() {
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC",
                "root", "")) {

            String query = "INSERT INTO students(name,email,course,marks) VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, course);
            ps.setInt(4, marks);

            ps.executeUpdate();
            System.out.println("Student added successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete() { /* implement later */ }
    @Override
    public void update() { /* implement later */ }
    @Override
    public void search(String keyword) { /* implement later */ }
}
