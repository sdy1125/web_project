<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">

<div class="container overview-page">
    <h2>Tổng Quan</h2>
    <p>Chào mừng đến với <strong>BudgetBuddy</strong> - Ứng dụng quản lý chi tiêu cá nhân!</p>

    <section class="charts-grid">
        <!-- Biểu đồ Thu - Chi -->
        <div class="chart-card">
            <h3>Biểu đồ Thu - Chi</h3>
            <select id="timePeriodIncomeExpense" class="customize">
                <option value="week">Tuần</option>
                <option value="month" selected>Tháng</option>
                <option value="year">Năm</option>
            </select>
            <canvas id="incomeExpenseChart"></canvas>
        </div>

        <!-- Biểu đồ Phân loại -->
        <div class="chart-card">
            <h3>Biểu đồ Phân Loại Chi Tiêu</h3>
            <select id="timePeriodCategory" class="customize">
                <option value="week">Tuần</option>
                <option value="month" selected>Tháng</option>
                <option value="year">Năm</option>
            </select>
            <canvas id="categoryChart"></canvas>
        </div>

        <!-- Biểu đồ số dư -->
        <div class="chart-card wide">
            <h3>Biến Động Số Dư</h3>
            <select id="timePeriodBalance" class="customize">
                <option value="week">Tuần</option>
                <option value="month" selected>Tháng</option>
                <option value="year">Năm</option>
            </select>
            <canvas id="balanceChart"></canvas>
        </div>
    </section>
</div>
<script src="${pageContext.request.contextPath}/assets/js/overview.js" defer></script>
