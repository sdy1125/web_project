package com.expensemanager.controller;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

@WebServlet(name = "dashboardServlet", value = "/dashboard-data")
public class DashboardServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String period = request.getParameter("period");
        if (period == null) period = "month";

        Map<String, Object> data = new HashMap<>();

        // ======================
        // 1. Thu - Chi
        // ======================
        List<String> labels = new ArrayList<>();
        List<Integer> income = new ArrayList<>();
        List<Integer> expense = new ArrayList<>();

        Random random = new Random();

        if (period.equals("week")) {
            labels = Arrays.asList("Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "CN");
        } else if (period.equals("month")) {
            for (int i = 1; i <= 30; i++) labels.add("Ngày " + i);
        } else {
            labels = Arrays.asList("Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
                    "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12");
        }

        for (int i = 0; i < labels.size(); i++) {
            income.add(500000 + random.nextInt(5000000)); // 0.5tr - 5tr
            expense.add(300000 + random.nextInt(4000000)); // 0.3tr - 4tr
        }

        Map<String, Object> incomeExpense = new HashMap<>();
        incomeExpense.put("labels", labels);
        incomeExpense.put("income", income);
        incomeExpense.put("expense", expense);
        data.put("incomeExpense", incomeExpense);

        // ======================
        // 2. Phân loại chi tiêu
        // ======================
        Map<String, Object> categories = new HashMap<>();
        List<String> cateLabels = Arrays.asList("Ăn uống", "Đi lại", "Giải trí", "Mua sắm", "Học tập", "Khác");
        List<Integer> cateValues = new ArrayList<>();

        if (period.equals("week")) {
            cateValues = Arrays.asList(800000, 300000, 400000, 600000, 200000, 150000);
        } else if (period.equals("month")) {
            cateValues = Arrays.asList(3500000, 1200000, 2200000, 4100000, 1500000, 800000);
        } else { // year
            cateValues = Arrays.asList(42000000, 15000000, 18000000, 50000000, 12000000, 9000000);
        }
        categories.put("labels", cateLabels);
        categories.put("data", cateValues);
        data.put("categories", categories);

        // ======================
        // 3. Biến động số dư
        // ======================
        Map<String, Object> balance = new HashMap<>();
        List<String> balanceLabels = new ArrayList<>();
        List<Integer> balanceData = new ArrayList<>();
        int current = 5000000;

        if (period.equals("week")) {
            for (int i = 1; i <= 7; i++) {
                current += random.nextInt(1000000) - 500000;
                if (current < 0) current = 1000000;
                balanceLabels.add("Ngày " + i);
                balanceData.add(current);
            }
        } else if (period.equals("month")) {
            for (int i = 1; i <= 30; i++) {
                current += random.nextInt(1000000) - 500000;
                if (current < 0) current = 1000000;
                balanceLabels.add("Ngày " + i);
                balanceData.add(current);
            }
        } else { // year
            for (int i = 1; i <= 12; i++) {
                current += random.nextInt(5000000) - 2000000;
                if (current < 0) current = 1000000;
                balanceLabels.add("Tháng " + i);
                balanceData.add(current);
            }
        }
        balance.put("labels", balanceLabels);
        balance.put("data", balanceData);
        data.put("balance", balance);

        // ======================
        // 4. Chi tiêu nhóm
        // ======================
        Map<String, Object> groupExpenses = new HashMap<>();
        List<Map<String, Object>> details = new ArrayList<>();

        details.add(makeUserExpense("Hùng", 2500000));
        details.add(makeUserExpense("Lan", 1800000));
        details.add(makeUserExpense("Minh", 3200000));
        details.add(makeUserExpense("An", 1500000));
        details.add(makeUserExpense("Hoa", 2700000));

        int total = details.stream().mapToInt(d -> (Integer) d.get("amount")).sum();
        groupExpenses.put("total", total);
        groupExpenses.put("details", details);
        data.put("groupExpenses", groupExpenses);

        // ======================
        // Xuất JSON
        // ======================
        response.getWriter().write(gson.toJson(data));
    }

    private Map<String, Object> makeUserExpense(String user, int amount) {
        Map<String, Object> map = new HashMap<>();
        map.put("user", user);
        map.put("amount", amount);
        return map;
    }
}