import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginPage extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JLabel messageLabel;

    public LoginPage() {
        setTitle("Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4,2));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton resetBtn = new JButton("Reset");
        messageLabel = new JLabel("");

        add(loginBtn);
        add(resetBtn);
        add(messageLabel);

        loginBtn.addActionListener(e -> {
            String user = usernameField.getText();
            String pass = new String(passwordField.getPassword());
            if(user.equals("admin") && pass.equals("1234")) {
                messageLabel.setText("Login Successful!");
                new MainPage().setVisible(true);
                dispose();
            } else {
                messageLabel.setText("Invalid credentials!");
            }
        });

        resetBtn.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });
    }

    public static void main(String[] args) {
        new LoginPage().setVisible(true);
    }
}
