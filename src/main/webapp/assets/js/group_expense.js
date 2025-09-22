function initGroupPage() {
    const ctxPath = window.contextPath || '';
    console.log("contextPath in initGroupPage:", ctxPath);
    if (!ctxPath) {
        console.warn("⚠️ contextPath rỗng, sử dụng URL tương đối");
    }

    // Thêm loading spinner
    const listEl = document.getElementById("groupList");
    if (listEl) {
        listEl.innerHTML = '<div class="loading">Đang tải...</div>';
    }

    // Sử dụng URL tương đối nếu contextPath rỗng
    const baseUrl = ctxPath || window.location.pathname.split('/').slice(0, -1).join('/');
    fetch(`${baseUrl}/dashboard-data?period=month`)
        .then(res => {
            if (!res.ok) throw new Error(`HTTP error! Status: ${res.status}`);
            return res.json();
        })
        .then(json => {
            const groupData = json.groupExpenses;
            console.log("Group data:", groupData);
            renderGroupPage(groupData);
        })
        .catch(err => {
            console.error("❌ Error fetch group data:", err);
            if (listEl) {
                listEl.innerHTML = '<div class="error">Lỗi khi tải dữ liệu: ' + err.message + '</div>';
            }
        });
}

function renderGroupPage(groupData) {
    const listEl = document.getElementById("groupList");
    if (listEl) {
        listEl.innerHTML = ''; // Xóa loading hoặc lỗi
    }

    if (!groupData) {
        if (listEl) {
            listEl.innerHTML = '<div class="error">Không có dữ liệu nhóm</div>';
        }
        return;
    }

    // Tổng chi tiêu nhóm
    const totalEl = document.getElementById("groupTotal");
    if (totalEl) {
        totalEl.textContent = formatCurrency(groupData.total);
    }

    // Danh sách chi tiết
    if (!listEl) return;

    groupData.details.forEach(detail => {
        const card = document.createElement("div");
        card.className = "group-card";
        card.innerHTML = `
            <h3>${detail.user}</h3>
            <p>Tổng chi: <strong>${formatCurrency(detail.amount)}</strong></p>
            <div class="group-members">
                <span class="member-badge">${detail.user}</span>
            </div>
            <div class="group-actions">
                <button class="btn-view">Xem</button>
                <button class="btn-edit">Sửa</button>
                <button class="btn-delete">Xóa</button>
            </div>
        `;
        listEl.appendChild(card);
    });
}

function formatCurrency(amount) {
    return amount.toLocaleString("vi-VN") + " VND";
}