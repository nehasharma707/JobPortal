package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegistrationPage extends JFrame {

    JTextField fullNameField, emailField;
    JPasswordField passwordField;
    JComboBox<String> roleBox;
    JButton registerButton, backButton;

    public RegistrationPage() {
        setTitle("HireMe Job Portal - Registration");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel title = new JLabel("Create New Account");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(120, 20, 300, 40);
        add(title);

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setBounds(50, 90, 120, 25);
        add(nameLabel);

        fullNameField = new JTextField();
        fullNameField.setBounds(180, 90, 200, 25);
        add(fullNameField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, 130, 120, 25);
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(180, 130, 200, 25);
        add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(50, 170, 120, 25);
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(180, 170, 200, 25);
        add(passwordField);

        JLabel roleLabel = new JLabel("Register As:");
        roleLabel.setBounds(50, 210, 120, 25);
        add(roleLabel);

        roleBox = new JComboBox<>(new String[]{"STUDENT", "RECRUITER"});
        roleBox.setBounds(180, 210, 200, 25);
        add(roleBox);

        registerButton = new JButton("Register");
        registerButton.setBounds(180, 260, 120, 30);
        add(registerButton);

        backButton = new JButton("Back to Login");
        backButton.setBounds(310, 260, 120, 30);
        add(backButton);

        registerButton.addActionListener(this::registerAction);
        backButton.addActionListener(e -> { dispose(); new LoginPage(); });

        setVisible(true);
    }

    private void registerAction(ActionEvent e) {
        String name = fullNameField.getText();
        String email = emailField.getText();
        String password = String.valueOf(passwordField.getPassword());
        String role = roleBox.getSelectedItem().toString();

        if(name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO users (full_name, email, password, role) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, password);
            pst.setString(4, role);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Account created successfully!\n\nYou can login after admin approval.");
            dispose();
            new LoginPage();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Email already registered!");
        }
    }

    public static void main(String[] args) {
        new RegistrationPage();
    }
}
