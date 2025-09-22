let overviewData = {};
let incomeExpenseChart, categoryChart, balanceChart;

function cleanData(data) {
    return data.map(val => (val == null || isNaN(val) ? 0 : Number(val)));
}

function initOverview() {
    // Kiểm tra contextPath
    // if (typeof window.contextPath === 'undefined') {
    //     console.error("❌ contextPath không được định nghĩa");
    //     return;
    // }
    console.log("contextPath in initOverview:", window.contextPath);

    fetch(`${window.contextPath}/dashboard-data?period=month`)
        .then(res => {
            if (!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
            return res.json();
        })
        .then(json => {
            console.log("✅ Dữ liệu từ server:", JSON.stringify(json, null, 2));
            overviewData = json;
            console.log("overviewData.incomeExpense:", overviewData.incomeExpense);
            console.log("overviewData.categories:", overviewData.categories);
            console.log("overviewData.balance:", overviewData.balance);

            // Làm sạch dữ liệu
            if (overviewData.incomeExpense) {
                overviewData.incomeExpense.income = cleanData(overviewData.incomeExpense.income);
                overviewData.incomeExpense.expense = cleanData(overviewData.incomeExpense.expense);
            }
            if (overviewData.categories) {
                overviewData.categories.data = cleanData(overviewData.categories.data);
            }
            if (overviewData.balance) {
                overviewData.balance.data = cleanData(overviewData.balance.data);
            }

            renderOverviewCharts();
        })
        .catch(err => console.error("❌ Lỗi khi fetch dữ liệu:", err));
}

function updateOverviewChart(chart, key, period) {
    // Kiểm tra contextPath
    if (typeof window.contextPath === 'undefined') {
        console.error("❌ contextPath không được định nghĩa");
        return;
    }
    console.log(`🔄 Cập nhật biểu đồ [${key}] với period=${period}`);

    fetch(`${window.contextPath}/dashboard-data?period=${period}`)
        .then(res => {
            if (!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
            return res.json();
        })
        .then(json => {
            console.log(`✅ Dữ liệu mới cho [${key}]:`, json[key]);
            overviewData[key] = json[key];

            if (key === "incomeExpense") {
                chart.data.labels = json.incomeExpense.labels;
                chart.data.datasets[0].data = cleanData(json.incomeExpense.income);
                chart.data.datasets[1].data = cleanData(json.incomeExpense.expense);
            } else if (key === "categories") {
                chart.data.labels = json.categories.labels;
                chart.data.datasets[0].data = cleanData(json.categories.data);
            } else if (key === "balance") {
                chart.data.labels = json.balance.labels;
                chart.data.datasets[0].data = cleanData(json.balance.data);
            }

            chart.update();
        })
        .catch(err => console.error("❌ Lỗi cập nhật biểu đồ:", err));
}

function renderOverviewCharts() {
    // Kiểm tra canvas
    const ctx1 = document.getElementById('incomeExpenseChart');
    const ctx2 = document.getElementById('categoryChart');
    const ctx3 = document.getElementById('balanceChart');
    console.log("Canvas incomeExpenseChart:", ctx1);
    console.log("Canvas categoryChart:", ctx2);
    console.log("Canvas balanceChart:", ctx3);

    // ========== IncomeExpense ==========
    if (ctx1 && overviewData.incomeExpense && Array.isArray(overviewData.incomeExpense.labels) &&
        Array.isArray(overviewData.incomeExpense.income) && Array.isArray(overviewData.incomeExpense.expense) &&
        overviewData.incomeExpense.labels.length > 0) {
        console.log("✅ Khởi tạo IncomeExpenseChart với dữ liệu:", overviewData.incomeExpense);
        incomeExpenseChart = new Chart(ctx1, {
            type: 'bar',
            data: {
                labels: overviewData.incomeExpense.labels,
                datasets: [
                    { label: 'Thu', data: overviewData.incomeExpense.income, backgroundColor: '#4CAF50' },
                    { label: 'Chi', data: overviewData.incomeExpense.expense, backgroundColor: '#F44336' }
                ]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
        const timePeriodIncomeExpense = document.getElementById('timePeriodIncomeExpense');
        if (timePeriodIncomeExpense) {
            timePeriodIncomeExpense.addEventListener('change', e =>
                updateOverviewChart(incomeExpenseChart, "incomeExpense", e.target.value)
            );
        }
    } else {
        console.warn("⚠️ Không thể khởi tạo IncomeExpenseChart: Dữ liệu hoặc canvas không hợp lệ");
    }

    // ========== Categories ==========
    if (ctx2 && overviewData.categories && Array.isArray(overviewData.categories.labels) &&
        Array.isArray(overviewData.categories.data) && overviewData.categories.labels.length > 0) {
        console.log("✅ Khởi tạo CategoryChart với dữ liệu:", overviewData.categories);
        categoryChart = new Chart(ctx2, {
            type: 'pie',
            data: {
                labels: overviewData.categories.labels,
                datasets: [{
                    data: overviewData.categories.data,
                    backgroundColor: ['#4CAF50', '#FFC107', '#F44336', '#2196F3', '#9C27B0', '#009688']
                }]
            },
            options: { plugins: { legend: { position: 'right' } } }
        });
        const timePeriodCategory = document.getElementById('timePeriodCategory');
        if (timePeriodCategory) {
            timePeriodCategory.addEventListener('change', e =>
                updateOverviewChart(categoryChart, "categories", e.target.value)
            );
        }
    } else {
        console.warn("⚠️ Không thể khởi tạo CategoryChart: Dữ liệu hoặc canvas không hợp lệ");
    }

    // ========== Balance ==========
    if (ctx3 && overviewData.balance && Array.isArray(overviewData.balance.labels) &&
        Array.isArray(overviewData.balance.data) && overviewData.balance.labels.length > 0) {
        console.log("✅ Khởi tạo BalanceChart với dữ liệu:", overviewData.balance);
        balanceChart = new Chart(ctx3, {
            type: 'line',
            data: {
                labels: overviewData.balance.labels,
                datasets: [
                    { label: 'Số Dư', data: overviewData.balance.data, borderColor: '#2196F3', fill: false }
                ]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
        const timePeriodBalance = document.getElementById('timePeriodBalance');
        if (timePeriodBalance) {
            timePeriodBalance.addEventListener('change', e =>
                updateOverviewChart(balanceChart, "balance", e.target.value)
            );
        }
    } else {
        console.warn("⚠️ Không thể khởi tạo BalanceChart: Dữ liệu hoặc canvas không hợp lệ");
    }
}