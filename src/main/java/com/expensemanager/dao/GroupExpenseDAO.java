package com.expensemanager.dao;

import com.expensemanager.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GroupExpenseDAO {

    public Map<String, Object> getGroupExpenses(String userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        try {
            UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid userId format: " + userId, e);
        }

        List<Map<String, Object>> details = new ArrayList<>();
        double total = 0.0;

        String sql = "SELECT g.name AS group_name, ge.description, ge.amount AS total_amount, " +
                "ges.share_amount, ges.status, ge.expense_date " +
                "FROM group_expenses ge " +
                "JOIN groups g ON ge.group_id = g.id " +
                "JOIN group_expense_shares ges ON ge.id = ges.expense_id " +
                "WHERE ges.user_id = ? " +
                "ORDER BY ge.expense_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(userId));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("group_name", rs.getString("group_name"));
                    detail.put("description", rs.getString("description"));
                    detail.put("total_amount", rs.getDouble("total_amount"));
                    detail.put("share_amount", rs.getDouble("share_amount"));
                    detail.put("status", rs.getString("status"));
                    detail.put("expense_date", rs.getTimestamp("expense_date").toString());
                    details.add(detail);

                    total += rs.getDouble("share_amount");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching group expenses: " + e.getMessage(), e);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("details", details);
        return result;
    }

}