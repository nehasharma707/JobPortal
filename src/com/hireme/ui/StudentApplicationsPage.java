package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentApplicationsPage extends JFrame {

    JTable table;
    DefaultTableModel model;
    int studentId;

    public StudentApplicationsPage(int studentId) {
        this.studentId = studentId;

        setTitle("My Applications - HireMe Job Portal");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("My Job Applications", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Application ID", "Job Title", "Company", "Applied On", "Status"
        }, 0);

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadApplications();
        setVisible(true);
    }

    private void loadApplications() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = """
                    SELECT a.id, j.title, j.company_name, a.applied_at, a.status
                    FROM applications a
                    JOIN jobs j ON a.job_id = j.id
                    WHERE a.student_id = ?
                    ORDER BY a.applied_at DESC
                    """;

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("company_name"),
                        rs.getTimestamp("applied_at"),
                        rs.getString("status")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
