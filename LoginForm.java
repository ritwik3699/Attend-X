import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    public LoginForm() {

        setTitle("Teacher Login");
        setSize(380, 220);
        setLayout(new GridLayout(3, 2, 10, 10)); // Add gaps
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); // Add padding

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        add(loginBtn);
        add(registerBtn);

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> register());

        setVisible(true);
    }

    private void login() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        if (DatabaseUtil.authenticateTeacher(user, pass)) {
            new Dashboard(user);
            dispose();
            return;
        }

        JOptionPane.showMessageDialog(this, "Invalid Credentials");
    }

    private void register() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty!");
            return;
        }
        
        if (DatabaseUtil.teacherExists(user)) {
            JOptionPane.showMessageDialog(this, "Teacher username already exists!");
            return;
        }
        
        if (DatabaseUtil.registerTeacher(user, pass)) {
            JOptionPane.showMessageDialog(this, "Teacher Registered!");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed!");
        }
    }
}
