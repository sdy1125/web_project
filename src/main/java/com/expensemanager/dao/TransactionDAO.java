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

public class TransactionDAO {
    public Map<String, Object> getIncomeExpense(String userId, String period) {
        if (userId == null || period == null || !period.matches("week|month|year")) {
            throw new IllegalArgumentException("Invalid userId or period");
        }

        Map<String, Object> result = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> income = new ArrayList<>();
        List<Double> expense = new ArrayList<>();

        String groupBy;
        String dateFilter;
        switch (period) {
            case "week":
                groupBy = "DATE_TRUNC('week', transaction_date)";
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 month'";
                break;
            case "year":
                groupBy = "DATE_TRUNC('year', transaction_date)";
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 year'";
                break;
            default:
                groupBy = "DATE_TRUNC('month', transaction_date)";
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 year'";
                break;
        }

        String sql = "SELECT " + groupBy + " as period, " +
                "SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income, " +
                "SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense " +
                "FROM transactions " +
                "WHERE user_id = ? AND " + dateFilter + " " +
                "GROUP BY period ORDER BY period";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(userId));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    labels.add(rs.getString("period"));
                    income.add(rs.getDouble("income"));
                    expense.add(rs.getDouble("expense"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching income/expense data: " + e.getMessage(), e);
        }

        result.put("labels", labels);
        result.put("income", income);
        result.put("expense", expense);
        return result;
    }

    public Map<String, Object> getCategories(String userId, String period) {
        if (userId == null || period == null || !period.matches("week|month|year")) {
            throw new IllegalArgumentException("Invalid userId or period");
        }

        Map<String, Object> result = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        String dateFilter;
        switch (period) {
            case "week":
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 week'";
                break;
            case "year":
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 year'";
                break;
            default:
                dateFilter = "transaction_date >= CURRENT_DATE - INTERVAL '1 month'";
                break;
        }

        String sql = "SELECT category, SUM(amount) as total " +
                "FROM transactions " +
                "WHERE user_id = ? AND type = 'EXPENSE' AND " + dateFilter + " " +
                "GROUP BY category ORDER BY total DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, UUID.fromString(userId));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    labels.add(rs.getString("category"));
                    data.add(rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching categories data: " + e.getMessage(), e);
        }

        result.put("labels", labels);
        result.put("data", data);
        return result;
    }
}