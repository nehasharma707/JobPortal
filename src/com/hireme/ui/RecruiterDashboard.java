package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RecruiterDashboard extends JFrame {

    JTable jobTable;
    DefaultTableModel model;
    JButton addJobBtn, viewApplicantsBtn, logoutBtn;
    int recruiterId;

    public RecruiterDashboard(int recruiterId) {
        this.recruiterId = recruiterId;

        setTitle("Recruiter Dashboard - HireMe Job Portal");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("My Posted Jobs", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Title", "Company", "Location", "Salary", "Status"}, 0);
        jobTable = new JTable(model);
        add(new JScrollPane(jobTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        addJobBtn = new JButton("Post New Job");
        viewApplicantsBtn = new JButton("View Applicants");
        logoutBtn = new JButton("Logout");

        btnPanel.add(addJobBtn);
        btnPanel.add(viewApplicantsBtn);
        btnPanel.add(logoutBtn);

        add(btnPanel, BorderLayout.SOUTH);

        addJobBtn.addActionListener(e -> new PostJobPage(recruiterId));
        viewApplicantsBtn.addActionListener(this::openApplicants);
        logoutBtn.addActionListener(e -> { dispose(); new LoginPage(); });

        loadJobs();
        setVisible(true);
    }

    private void loadJobs() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement(
                    "SELECT * FROM jobs WHERE posted_by = ?"
            );
            pst.setInt(1, recruiterId);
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
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Something went wrong: " + ex.getMessage());
             }
    }

    private void openApplicants(ActionEvent e) {
        int row = jobTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a job first!");
            return;
        }
        int jobId = Integer.parseInt(model.getValueAt(row, 0).toString());
        new JobApplicantsPage(jobId);
    }
}
