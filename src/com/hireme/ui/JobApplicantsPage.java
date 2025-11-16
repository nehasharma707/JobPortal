package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class JobApplicantsPage extends JFrame {

    JTable table;
    DefaultTableModel model;

    public JobApplicantsPage(int jobId) {
        setTitle("Job Applicants");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Applicants for Selected Job", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Application ID", "Student Name", "Email", "Status"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadApplicants(jobId);
        setVisible(true);
    }

    private void loadApplicants(int jobId) {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = """
                    SELECT a.id, u.full_name, u.email, a.status
                    FROM applications a
                    JOIN users u ON a.student_id = u.id
                    WHERE a.job_id = ?
                    """;

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, jobId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("status")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
