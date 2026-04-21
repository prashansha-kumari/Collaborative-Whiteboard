package ui;

import database.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterUI extends JFrame {

    private JTextField usernameField, emailField;
    private JPasswordField passwordField;

    public RegisterUI() {
        setTitle("Register - Whiteboard");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
    }

    private void initUI() {

        JPanel panel = new JPanel(new GridLayout(8, 1, 10, 10));
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));
        panel.setBackground(new Color(240, 255, 240)); // light green

        JLabel title = new JLabel("Register", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel userLabel = new JLabel("Username:");
        JLabel emailLabel = new JLabel("Email:");
        JLabel passLabel = new JLabel("Password:");

        userLabel.setFont(new Font("Arial", Font.BOLD, 16));
        emailLabel.setFont(new Font("Arial", Font.BOLD, 16));
        passLabel.setFont(new Font("Arial", Font.BOLD, 16));

        usernameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();

        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        emailField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Back to Login");

        registerBtn.setFont(new Font("Arial", Font.BOLD, 16));
        loginBtn.setFont(new Font("Arial", Font.BOLD, 16));

        panel.add(title);
        panel.add(userLabel);
        panel.add(usernameField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(passLabel);
        panel.add(passwordField);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(240, 255, 240));
        btnPanel.add(registerBtn);
        btnPanel.add(loginBtn);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // Actions
        registerBtn.addActionListener(e -> register());
        loginBtn.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        setVisible(true);
    }

    private void register() {

        String username = usernameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        User user = new User(username, email, password);
        UserDAO dao = new UserDAO();

        boolean success = dao.registerUser(user);

        if (success) {
            JOptionPane.showMessageDialog(this, "Registration Successful!");
            dispose();
            new LoginUI();
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed!");
        }
    }
}