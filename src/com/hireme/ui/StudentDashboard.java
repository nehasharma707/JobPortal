package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentDashboard extends JFrame {

    JTable jobTable;
    DefaultTableModel model;
    JButton applyBtn, viewApplicationsBtn, logoutBtn;
    int studentId;

    public StudentDashboard(int studentId) {
        this.studentId = studentId;

        setTitle("Student Dashboard - HireMe Job Portal");
        setSize(800, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Available Jobs", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Title", "Company", "Location", "Salary", "Status"}, 0);
        jobTable = new JTable(model);
        add(new JScrollPane(jobTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        applyBtn = new JButton("Apply for Job");
        viewApplicationsBtn = new JButton("View Applied Jobs");
        logoutBtn = new JButton("Logout");

        btnPanel.add(applyBtn);
        btnPanel.add(viewApplicationsBtn);
        btnPanel.add(logoutBtn);

        add(btnPanel, BorderLayout.SOUTH);

        applyBtn.addActionListener(this::applyForJob);
        viewApplicationsBtn.addActionListener(e -> new StudentApplicationsPage(studentId));
        logoutBtn.addActionListener(e -> { dispose(); new LoginPage(); });

        loadJobs();
        setVisible(true);
    }

    private void loadJobs() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("SELECT * FROM jobs WHERE status = 'OPEN'");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("company_name"),
                        rs.getString("location"),
                        rs.getString("salary"),
                        rs.getString("status")
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void applyForJob(ActionEvent e) {
        int row = jobTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a job first!");
            return;
        }

        int jobId = Integer.parseInt(model.getValueAt(row, 0).toString());

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                    "INSERT INTO applications (job_id, student_id) VALUES (?, ?)"
            );
            pst.setInt(1, jobId);
            pst.setInt(2, studentId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Job Applied Successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Already Applied!");
        }
    }
}
