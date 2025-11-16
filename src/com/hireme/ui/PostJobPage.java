package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class PostJobPage extends JFrame {

    JTextField titleField, companyField, locationField, salaryField;
    JTextArea descriptionArea;
    JButton postBtn;
    int recruiterId;

    public PostJobPage(int recruiterId) {
        this.recruiterId = recruiterId;

        setTitle("Post New Job");
        setSize(500, 520);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Post New Job");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBounds(150, 20, 300, 40);
        add(title);

        JLabel titleLbl = new JLabel("Job Title:");
        titleLbl.setBounds(50, 90, 120, 25);
        add(titleLbl);

        titleField = new JTextField();
        titleField.setBounds(180, 90, 250, 25);
        add(titleField);

        JLabel companyLbl = new JLabel("Company:");
        companyLbl.setBounds(50, 130, 120, 25);
        add(companyLbl);

        companyField = new JTextField();
        companyField.setBounds(180, 130, 250, 25);
        add(companyField);

        JLabel locLbl = new JLabel("Location:");
        locLbl.setBounds(50, 170, 120, 25);
        add(locLbl);

        locationField = new JTextField();
        locationField.setBounds(180, 170, 250, 25);
        add(locationField);

        JLabel salaryLbl = new JLabel("Salary:");
        salaryLbl.setBounds(50, 210, 120, 25);
        add(salaryLbl);

        salaryField = new JTextField();
        salaryField.setBounds(180, 210, 250, 25);
        add(salaryField);

        JLabel descLbl = new JLabel("Description:");
        descLbl.setBounds(50, 250, 120, 25);
        add(descLbl);

        descriptionArea = new JTextArea();
        descriptionArea.setBounds(180, 250, 250, 120);
        add(descriptionArea);

        postBtn = new JButton("Post Job");
        postBtn.setBounds(190, 390, 120, 35);
        add(postBtn);

        postBtn.addActionListener(e -> postJob());

        setVisible(true);
    }

    private void postJob() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO jobs (title, company_name, location, description, salary, posted_by) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, titleField.getText());
            pst.setString(2, companyField.getText());
            pst.setString(3, locationField.getText());
            pst.setString(4, descriptionArea.getText());
            pst.setString(5, salaryField.getText());
            pst.setInt(6, recruiterId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Job Posted Successfully!");
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
