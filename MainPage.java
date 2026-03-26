import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import java.util.Vector;

public class MainPage extends JFrame {
    JTextField nameField, emailField, marksField;
    JComboBox<String> courseBox;
    JTable table;

    public MainPage() {
        // Window setup
        setTitle("Student Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15,15));

        // Title label (centered, styled)
        JLabel titleLabel = new JLabel("STUDENT MANAGEMENT SYSTEM", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Input bar (horizontal layout)
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        nameField = new JTextField(12);
        emailField = new JTextField(15);
        marksField = new JTextField(5);
        courseBox = new JComboBox<>(new String[]{"CSE","ECE","IT","ME"});

        inputPanel.add(new JLabel("Name:")); inputPanel.add(nameField);
        inputPanel.add(new JLabel("Email:")); inputPanel.add(emailField);
        inputPanel.add(new JLabel("Course:")); inputPanel.add(courseBox);
        inputPanel.add(new JLabel("Marks:")); inputPanel.add(marksField);

        add(inputPanel, BorderLayout.CENTER);

        // Action buttons panel (horizontal, large buttons)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));

        JButton addBtn = new JButton("Add");
        styleButton(addBtn, new Color(46, 204, 113), Color.WHITE);

        JButton viewBtn = new JButton("View");
        styleButton(viewBtn, new Color(52, 152, 219), Color.WHITE);

        JButton editBtn = new JButton("Edit");
        styleButton(editBtn, new Color(241, 196, 15), Color.BLACK);

        JButton deleteBtn = new JButton("Delete");
        styleButton(deleteBtn, new Color(231, 76, 60), Color.WHITE);

        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Table setup
        table = new JTable();
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.EAST);

        // Add button listener
        addBtn.addActionListener(e -> {
            try {
                int marks = Integer.parseInt(marksField.getText());
                Student s = new Student(0, nameField.getText(), emailField.getText(),
                                        (String)courseBox.getSelectedItem(), marks);
                s.add();
                JOptionPane.showMessageDialog(this, "Student added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Marks must be a number!");
            }
        });

        // View button listener
        viewBtn.addActionListener(e -> {
            try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC",
                    "root", "")) {
                String query = "SELECT * FROM students";
                PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery();
                table.setModel(buildTableModel(rs));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // Edit button listener
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a row to edit!");
                return;
            }
            // Load values into input fields
            nameField.setText(table.getValueAt(row, 1).toString());
            emailField.setText(table.getValueAt(row, 2).toString());
            courseBox.setSelectedItem(table.getValueAt(row, 3).toString());
            marksField.setText(table.getValueAt(row, 4).toString());

            int id = (int) table.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(this, "Save changes?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC",
                        "root", "")) {
                    String query = "UPDATE students SET name=?, email=?, course=?, marks=? WHERE id=?";
                    PreparedStatement ps = con.prepareStatement(query);
                    ps.setString(1, nameField.getText());
                    ps.setString(2, emailField.getText());
                    ps.setString(3, (String) courseBox.getSelectedItem());
                    ps.setInt(4, Integer.parseInt(marksField.getText()));
                    ps.setInt(5, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Student updated successfully!");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Delete button listener
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a row to delete!");
                return;
            }
            int id = (int) table.getValueAt(row, 0);
            try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/studentdb?useSSL=false&serverTimezone=UTC",
                    "root", "")) {
                String query = "DELETE FROM students WHERE id=?";
                PreparedStatement ps = con.prepareStatement(query);
                ps.setInt(1, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }

    // Helper method to style buttons
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
    }

    // Helper method to convert ResultSet → TableModel
    public static DefaultTableModel buildTableModel(ResultSet rs) throws Exception {
        ResultSetMetaData metaData = rs.getMetaData();

        int columnCount = metaData.getColumnCount();
        Vector<String> columnNames = new Vector<>();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(metaData.getColumnName(i));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }

        return new DefaultTableModel(data, columnNames);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainPage().setVisible(true);
        });
    }
}
