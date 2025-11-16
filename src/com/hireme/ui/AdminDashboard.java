package com.hireme.ui;

import com.hireme.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDashboard extends JFrame {

    JTable userTable;
    DefaultTableModel model;
    JButton approveBtn, deleteBtn, refreshBtn, logoutBtn;

    public AdminDashboard() {
        setTitle("Admin Dashboard - HireMe Job Portal");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Pending User Approvals", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Full Name", "Email", "Role"}, 0);
        userTable = new JTable(model);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        approveBtn = new JButton("Approve");
        deleteBtn = new JButton("Delete");
        refreshBtn = new JButton("Refresh");
        logoutBtn = new JButton("Logout");

        btnPanel.add(approveBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);
        btnPanel.add(logoutBtn);

        add(btnPanel, BorderLayout.SOUTH);

        approveBtn.addActionListener(this::approveUser);
        deleteBtn.addActionListener(this::deleteUser);
        refreshBtn.addActionListener(e -> loadUsers());
        logoutBtn.addActionListener(e -> { dispose(); new LoginPage(); });

        loadUsers();
        setVisible(true);
    }

    private void loadUsers() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("SELECT id, full_name, email, role FROM users WHERE approved = FALSE");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void approveUser(ActionEvent e) {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first!");
            return;
        }
        int userId = Integer.parseInt(model.getValueAt(row, 0).toString());
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("UPDATE users SET approved = TRUE WHERE id = ?");
            pst.setInt(1, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "User Approved Successfully!");
            loadUsers();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteUser(ActionEvent e) {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first!");
            return;
        }
        int userId = Integer.parseInt(model.getValueAt(row, 0).toString());
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement pst = con.prepareStatement("DELETE FROM users WHERE id = ?");
            pst.setInt(1, userId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "User Deleted!");
            loadUsers();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new AdminDashboard();
    }
}
