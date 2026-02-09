package app.gui;

import app.auth.AuthService;
import app.db.Db;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame() {
        setTitle("Quiz App - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 220);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> doLogin());
        form.add(new JLabel());
        form.add(loginBtn);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        root.add(form, BorderLayout.CENTER);

        statusLabel.setForeground(Color.RED);
        root.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void doLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());

        if (u.isBlank() || p.isBlank()) {
            statusLabel.setText("Enter username and password.");
            return;
        }

        try (Connection conn = Db.getConnection()) {
            boolean ok = AuthService.login(conn, u, p);
            if (ok) {
                dispose(); // close login window
                new MainMenuFrame().setVisible(true); // open next GUI
            } else {
                statusLabel.setText("Invalid credentials.");
            }
        } catch (Exception ex) {
            statusLabel.setText("Login error: " + ex.getMessage());
        }
    }
}