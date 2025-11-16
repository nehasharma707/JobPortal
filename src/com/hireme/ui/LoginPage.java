package com.hireme.ui;
import com.formdev.flatlaf.FlatLightLaf;

import com.hireme.util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPage extends JFrame {

    JTextField emailField;
    JPasswordField passwordField;
    JButton loginButton, registerButton;

    public LoginPage() {
        setTitle("HireMe Job Portal - Login");
        setSize(420, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel title = new JLabel("HireMe Job Portal");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(110, 20, 300, 40);
        add(title);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 90, 100, 25);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(150, 90, 200, 25);
        add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 140, 100, 25);
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 140, 200, 25);
        add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setBounds(150, 190, 100, 30);
        add(loginButton);

        registerButton = new JButton("Register");
        registerButton.setBounds(260, 190, 100, 30);
        add(registerButton);

        loginButton.addActionListener(this::loginAction);

        registerButton.addActionListener(e -> {
            dispose();
            new RegistrationPage();
        });

        setVisible(true);
    }

    private void loginAction(ActionEvent e) {
        String email = emailField.getText();
        String password = String.valueOf(passwordField.getPassword());

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT id, role, approved FROM users WHERE LOWER(email) = LOWER(?) AND password = ?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, email);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String role = rs.getString("role");
                boolean approved = rs.getBoolean("approved");

                if (!approved) {
                    JOptionPane.showMessageDialog(this, "Account not approved yet.");
                    return;
                }

                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();

                switch (role) {
                    case "ADMIN":
                        new AdminDashboard();
                        break;
                    case "RECRUITER":
                        new RecruiterDashboard(userId); // (will implement)
                        break;
                    case "STUDENT":
                        new StudentDashboard(userId); // (will implement)
                        break;
                }

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();   // enable modern UI theme
        new LoginPage();
    }
}

