// PAYMENT SEPAY
// --- QUẢN LÝ LỊCH SỬ THANH TOÁN (PAYMENTS API) ---
let currentPaymentsPage = 0;
let totalPaymentsPages = 1;
const PAYMENTS_PAGE_SIZE = 20;

function getSelectedPaymentsMonth() {
    const monthInput = document.getElementById('payments-month-filter');
    return monthInput && monthInput.value ? monthInput.value.trim() : '';
}

function onPaymentsMonthChange() {
    currentPaymentsPage = 0;
    fetchPayments(0);
}

function clearPaymentsMonthFilter() {
    const monthInput = document.getElementById('payments-month-filter');
    if (monthInput) monthInput.value = '';
    currentPaymentsPage = 0;
    fetchPayments(0);
}

async function fetchPayments(page = currentPaymentsPage) {
    try {
        const targetPage = Math.max(0, page);
        const selectedMonth = getSelectedPaymentsMonth();
        const monthQuery = selectedMonth ? `&month=${encodeURIComponent(selectedMonth)}` : '';
        const summaryQuery = selectedMonth ? `?month=${encodeURIComponent(selectedMonth)}` : '';

        const tbody = document.getElementById('table-payments-body');
        if (tbody && tbody.children.length === 0) {
            renderTableSkeleton('table-payments-body', 7, 6);
        }

        const [res, summaryRes] = await Promise.all([
            fetch(`${API_BASE}/payments?page=${targetPage}&size=${PAYMENTS_PAGE_SIZE}${monthQuery}`),
            fetch(`${API_BASE}/payments/summary${summaryQuery}`)
        ]);
        if (!res.ok) throw new Error('Không thể tải lịch sử giao dịch thanh toán.');
        const pageData = await res.json();
        const payments = Array.isArray(pageData) ? pageData : (pageData.content || []);

        if (!tbody) return;
        tbody.innerHTML = '';

        if (payments.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" style="text-align: center; color: var(--text-muted); padding: 2rem;">Không có giao dịch thanh toán nào${selectedMonth ? ` trong kỳ ${selectedMonth}` : ''}.</td></tr>`;
        } else {
            const rowsHtml = payments.map(p => {
                const formattedDate = new Date(p.paymentDate).toLocaleString('vi-VN');
                const roomDisplay = p.roomNumber
                    ? `Phòng ${p.roomNumber}`
                    : `<span class="status-tag maintenance" style="font-size: 0.75rem; border-radius: 4px; font-weight: bold; text-transform: uppercase;">Chưa gán phòng</span>`;

                return `
                    <tr>
                        <td data-label="Giao dịch ID" style="font-family: monospace; font-weight: 600; color: var(--text-muted);">${p.transactionId}</td>
                        <td data-label="Số phòng" style="font-weight: bold; font-family: monospace;">
                            <div style="display: flex; align-items: center; gap: 0.4rem; flex-wrap: wrap;">
                                <span>${roomDisplay}</span>
                            </div>
                        </td>
                        <td data-label="Hành động">
                            <button onclick="openAssignRoomModal(${p.id}, '${p.roomNumber || ''}')" class="btn btn-primary" style="font-size: 0.65rem; padding: 2px 6px; width: auto; display: inline-flex;">Gán phòng</button>
                        </td>
                        <td data-label="Số tiền đã đóng" style="color: var(--success); font-weight: bold;">+${parseFloat(p.amount).toLocaleString()} đ</td>
                        <td data-label="Tháng thanh toán" style="font-family: monospace; font-weight: 600;">Tháng ${p.billingMonth.substring(5)}/${p.billingMonth.substring(0,4)}</td>
                        <td data-label="Ngày giờ nhận tiền">${formattedDate}</td>
                        <td data-label="Nội dung"><span style="text-align:left!important; font-size: 0.7rem; letter-spacing: 0.05em;">${p.content || '-'}</span></td>
                    </tr>
                `;
            });
            tbody.innerHTML = rowsHtml.join('');
        }

        // Cập nhật trạng thái phân trang
        currentPaymentsPage = pageData.number ?? targetPage;
        totalPaymentsPages = Math.max(1, pageData.totalPages ?? 1);
        const totalElements = pageData.totalElements ?? payments.length;

        const pageInfoEl = document.getElementById('payments-page-info');
        if (pageInfoEl) {
            pageInfoEl.textContent = `Trang ${currentPaymentsPage + 1} / ${totalPaymentsPages} (Tổng ${totalElements} giao dịch)`;
        }
        const prevBtn = document.getElementById('btn-payments-prev');
        if (prevBtn) prevBtn.disabled = pageData.first ?? (currentPaymentsPage <= 0);
        const nextBtn = document.getElementById('btn-payments-next');
        if (nextBtn) nextBtn.disabled = pageData.last ?? (currentPaymentsPage + 1 >= totalPaymentsPages);

        // Cập nhật các thẻ thông số thống kê ở đầu trang
        if (summaryRes && summaryRes.ok) {
            const summary = await summaryRes.json();
            const revenueEl = document.getElementById('stat-total-revenue');
            if (revenueEl) revenueEl.textContent = `${Number(summary.totalRevenue || 0).toLocaleString()} đ`;
            const txEl = document.getElementById('stat-total-tx');
            if (txEl) txEl.textContent = summary.totalCount ?? totalElements;
        }

        log(`Đã tải trang ${currentPaymentsPage + 1}/${totalPaymentsPages} (${payments.length} giao dịch).`);
    } catch (err) {
        log(err.message, true);
    }
}

function changePaymentsPage(delta) {
    const nextPage = currentPaymentsPage + delta;
    if (nextPage < 0 || nextPage >= totalPaymentsPages) return;
    fetchPayments(nextPage);
}

// Khởi tạo trang theo dõi trạng thái thanh toán phòng
function initPaymentRoomsPage() {
    const monthInput = document.getElementById('billing-month-input');
    if (monthInput) {
        // Gán giá trị tháng hiện tại cho input month (Định dạng YYYY-MM)
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        monthInput.value = `${year}-${month}`;
        
        fetchPaymentRoomsStatus();
    }
}

function renderPaymentRoomsStatus(data, selectedMonth, fromCache) {
    const unpaidBody = document.getElementById('table-unpaid-body');
    const paidBody = document.getElementById('table-paid-body');
    const unpaidCount = document.getElementById('unpaid-count');
    const paidCount = document.getElementById('paid-count');
    const partialPaidCount = document.getElementById('partial-paid-count');

    if (!unpaidBody || !paidBody) return;

    const unpaidRows = [];
    const paidRows = [];
    let unpaidNum = 0;
    let paidNum = 0;
    let partialPaidNum = 0;

    data.forEach(item => {
        const isPaid = item.totalPaid > 0;
        const isPartialPaid = item.totalPaid > 0 && item.totalPaid < item.price;
        const amountText = parseFloat(item.totalPaid).toLocaleString() + " đ";
        const priceText = parseFloat(item.price).toLocaleString() + " đ";
        const remaining = item.price - item.totalPaid;
        const cashButtonHTML = remaining > 0
            ? `<button onclick="event.stopPropagation(); payWithCash('${item.roomNumber}', ${remaining})" class="btn" style="font-size: 0.75rem; padding: 4px 8px; width: auto; color: white; background-color: var(--success); line-height: 1;">Cash</button>`
            : `<button onclick="event.stopPropagation(); cancelPayments('${item.roomNumber}')" class="btn btn-danger" style="font-size: 0.75rem; padding: 4px 8px; width: auto; line-height: 1;">Hủy</button>`;
        const rowHTML = `
            <tr class="clickable-row" onclick="openRoomBillModal('${item.roomNumber}')">
                <td style="font-weight: bold; font-family: monospace;">Phòng ${item.roomNumber}</td>
                <td>${priceText}</td>
                <td style="font-family: monospace; font-weight: bold; color: ${isPaid ? isPartialPaid ? 'var(--warning)' : 'var(--success)' : 'var(--danger)'}">
                    ${amountText}
                </td>
                <td style="text-align: center;">
                    ${cashButtonHTML}
                </td>
            </tr>
        `;

        if (isPaid) {
            paidRows.push(rowHTML);
            if (isPartialPaid) partialPaidNum++;
            else paidNum++;
        } else {
            unpaidRows.push(rowHTML);
            unpaidNum++;
        }
    });

    paidBody.innerHTML = (paidNum === 0 && partialPaidNum === 0)
        ? `<tr><td colspan="4" style="text-align: center; color: var(--text-muted); padding: 2rem;">Chưa có phòng nào đóng tiền</td></tr>`
        : paidRows.join('');
    unpaidBody.innerHTML = (unpaidNum === 0)
        ? `<tr><td colspan="4" style="text-align: center; color: var(--text-muted); padding: 2rem;">Tất cả các phòng đã đóng đủ tiền</td></tr>`
        : unpaidRows.join('');

    if (unpaidCount) unpaidCount.textContent = unpaidNum;
    if (paidCount) paidCount.textContent = paidNum;
    if (partialPaidCount) partialPaidCount.textContent = partialPaidNum;

    if (!fromCache) log(`Đã tải trạng thái đóng tiền của các phòng trong kỳ ${selectedMonth}.`);
}

// Gọi API lấy thông tin đóng/chưa đóng của các phòng
async function fetchPaymentRoomsStatus() {
    const monthInput = document.getElementById('billing-month-input');
    if (!monthInput) return;
    const selectedMonth = monthInput.value; // định dạng YYYY-MM

    try {
        await swrFetch(
            `paymentRoomStatus_${selectedMonth}`,
            async () => {
                const res = await fetch(`${API_BASE}/payments/room-status?month=${selectedMonth}`);
                if (!res.ok) throw new Error('Không thể tải trạng thái đóng tiền phòng.');
                return res.json();
            },
            (data, fromCache) => renderPaymentRoomsStatus(data, selectedMonth, fromCache),
            () => {
                renderTableSkeleton('table-unpaid-body', 4, 4);
                renderTableSkeleton('table-paid-body', 4, 4);
            }
        );
    } catch (err) {
        log(err.message, true);
    }
}
async function payWithCash(roomNumber, remainingAmount) {
    const monthInput = document.getElementById('billing-month-input');
    const billingMonth = monthInput ? monthInput.value : '';

    if (!billingMonth) {
        alert("Vui lòng chọn kỳ thanh toán trước khi thu tiền mặt.");
        return;
    }

    if (!confirm(`Xác nhận thu TIỀN MẶT số tiền ${remainingAmount.toLocaleString()}đ cho phòng ${roomNumber} (Kỳ ${billingMonth})?`)) {
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/payments/cash-payment`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                roomNumber: roomNumber,
                billingMonth: billingMonth,
                amount: remainingAmount.toString()
            })
        });

        if (!res.ok) {
            const errText = await res.text();
            throw new Error(errText || "Không thể thực hiện ghi nhận tiền mặt.");
        }

        log(`Đã ghi nhận thanh toán tiền mặt ${remainingAmount.toLocaleString()}đ cho phòng ${roomNumber}.`);
        invalidateSwrCache([`paymentRoomStatus_${billingMonth}`]);
        fetchPaymentRoomsStatus(); // Tải lại bảng để cập nhật trạng thái lập tức
    } catch (err) {
        alert("Lỗi thanh toán: " + err.message);
        log(err.message, true);
    }
}
async function cancelPayments(roomNumber) {
    const monthInput = document.getElementById('billing-month-input');
    const billingMonth = monthInput ? monthInput.value : '';

    if (!billingMonth) {
        alert("Vui lòng chọn kỳ thanh toán.");
        return;
    }

    if (!confirm(`Xác nhận HỦY tất cả trạng thái thanh toán của phòng ${roomNumber} trong kỳ ${billingMonth}?\n\n- Giao dịch Tiền mặt (Cash) sẽ bị XÓA hoàn toàn.\n- Giao dịch Ngân hàng (SePay) sẽ bị GỠ GÁN PHÒNG về trạng thái tự do.`)) {
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/payments/room/${roomNumber}/cancel-payments?month=${billingMonth}`, {
            method: 'POST'
        });

        if (!res.ok) {
            const errText = await res.text();
            throw new Error(errText || "Không thể thực hiện hủy trạng thái thanh toán.");
        }

        log(`Đã hủy trạng thái thanh toán của phòng ${roomNumber} trong kỳ ${billingMonth}.`);
        invalidateSwrCache([`paymentRoomStatus_${billingMonth}`]);
        fetchPaymentRoomsStatus(); // Tải lại bảng để cập nhật giao diện ngay lập tức
    } catch (err) {
        alert("Lỗi khi hủy thanh toán: " + err.message);
        log(err.message, true);
    }
}
async function openRoomBillModal(roomNumber) {
    const monthInput = document.getElementById('billing-month-input');
    const selectedMonth = monthInput ? monthInput.value : '';

    const modal = document.getElementById('room-bill-modal');
    if (!modal) return;

    modal.style.display = 'flex';

    // Đặt lại dữ liệu chờ
    document.getElementById('bill-modal-room').textContent = roomNumber;
    document.getElementById('bill-modal-month').textContent = selectedMonth;
    document.getElementById('bill-modal-renters').textContent = 'Đang tải...';
    document.getElementById('bill-modal-price').textContent = '0 đ';
    document.getElementById('bill-modal-total-paid').textContent = '0 đ';
    document.getElementById('bill-modal-status').innerHTML = '-';
    document.getElementById('bill-modal-payments-body').innerHTML = `<tr><td colspan="4" style="text-align:center;">Đang tải dữ liệu...</td></tr>`;

    try {
        const res = await fetch(`${API_BASE}/payments/room-details?roomNumber=${roomNumber}&month=${selectedMonth}`);
        if (!res.ok) throw new Error('Không thể tải thông tin chi tiết hóa đơn.');
        const data = await res.json();

        // Hiển thị danh sách khách thuê
        if (data.renters && data.renters.length > 0) {
            const rentersStr = data.renters.map(r => `${r.fullName} (${r.phone})`).join(', ');
            document.getElementById('bill-modal-renters').textContent = rentersStr;
        } else {
            document.getElementById('bill-modal-renters').textContent = 'Chưa có thông tin';
        }

        // Giá phòng & Tổng tiền đã đóng
        document.getElementById('bill-modal-price').textContent = parseFloat(data.price).toLocaleString() + ' đ';
        document.getElementById('bill-modal-total-paid').textContent = parseFloat(data.totalPaid).toLocaleString() + ' đ';

        // Hiển thị nhãn trạng thái
        const statusEl = document.getElementById('bill-modal-status');
        if (data.isPaid) {
            if (data.totalPaid > data.price) {
                const extra = data.totalPaid - data.price;
                statusEl.innerHTML = `<span class="status-tag available">Đã đóng dư (${parseFloat(extra).toLocaleString()} đ)</span>`;
            } else {
                statusEl.innerHTML = `<span class="status-tag available">Đã đóng đủ</span>`;
            }
        } else if (data.totalPaid > 0) {
            statusEl.innerHTML = `<span class="status-tag occupied">Còn thiếu ${parseFloat(data.remaining).toLocaleString()} đ</span>`;
        } else {
            statusEl.innerHTML = `<span class="status-tag maintenance">Chưa đóng</span>`;
        }

        // Bảng lịch sử các giao dịch
        const tbody = document.getElementById('bill-modal-payments-body');
        tbody.innerHTML = '';

        if (data.payments && data.payments.length > 0) {
            data.payments.forEach(p => {
                const dateStr = new Date(p.paymentDate).toLocaleString('vi-VN');
                tbody.innerHTML += `
                    <tr>
                        <td style="font-family: monospace; font-weight: 600;">${p.transactionId}</td>
                        <td style="font-size: 0.85rem;">${dateStr}</td>
                        <td style="color: var(--success); font-weight: bold; font-family: monospace;">+${parseFloat(p.amount).toLocaleString()} đ</td>
                        <td style="font-size: 0.85rem; word-break: break-word;">${p.content || '-'}</td>
                    </tr>
                `;
            });
        } else {
            tbody.innerHTML = `<tr><td colspan="4" style="text-align:center; color: var(--text-muted); padding: 1.5rem;">Chưa có giao dịch chuyển khoản nào trong kỳ này.</td></tr>`;
        }

        log(`Đã tải chi tiết hóa đơn phòng ${roomNumber} kỳ ${selectedMonth}.`);
    } catch (err) {
        log(err.message, true);
    }
}

// Đóng Modal hóa đơn
function closeRoomBillModal() {
    const modal = document.getElementById('room-bill-modal');
    if (modal) {
        modal.style.display = 'none';
    }
}

async function openAssignRoomModal(paymentId, currentRoom) {
    const modal = document.getElementById('assignRoomModal');
    if (modal) {
        clearFormError('form-assign-room');
        modal.style.display = 'flex';
    }
    
    document.getElementById('assignPaymentId').value = paymentId;
    
    const select = document.getElementById('assignRoomNumber');
    if (!select) return;
    
    select.innerHTML = '<option value="">-- Đang tải danh sách phòng --</option>';

    try {
        // Tải danh sách phòng từ database để đưa vào ô Select thả xuống
        const res = await fetch(`${API_BASE}/rooms`);
        if (!res.ok) throw new Error('Không thể tải danh sách phòng để gán');
        const rooms = await res.json();
        
        select.innerHTML = '<option value="">-- Chọn số phòng gán --</option>';
        rooms.forEach(r => {
            const isSelected = r.roomNumber === currentRoom ? 'selected' : '';
            select.innerHTML += `<option value="${r.roomNumber}" ${isSelected}>Phòng ${r.roomNumber}</option>`;
        });
    } catch (err) {
        select.innerHTML = '<option value="">Lỗi tải dữ liệu phòng</option>';
        log(err.message, true);
    }
}

function closeAssignRoomModal() {
    const modal = document.getElementById('assignRoomModal');
    if (modal) {
        clearFormError('form-assign-room');
        modal.style.display = 'none';
    }
}

async function saveAssignRoom() {
    clearFormError('form-assign-room');
    const paymentId = document.getElementById('assignPaymentId').value;
    const roomNumber = document.getElementById('assignRoomNumber').value;

    try {
        const res = await fetch(`${API_BASE}/payments/${paymentId}/assign-room?roomNumber=${roomNumber}`, {
            method: 'PUT'
        });
        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Không thể thực hiện gán phòng cho giao dịch này');
        }
        log(`Đã gán thành công phòng ${roomNumber} cho giao dịch ID: ${paymentId}!`);
        invalidateSwrCache(['paymentRoomStatus_']);
        closeAssignRoomModal();
        fetchPayments(); // Tải lại danh sách lịch sử giao dịch để áp dụng thay đổi hiển thị
    } catch (err) {
        showFormError('form-assign-room', err.message);
        log(err.message, true);
    }
}


document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('table-payments-body')) {
        const monthInput = document.getElementById('payments-month-filter');
        if (monthInput && !monthInput.value) {
            const now = new Date();
            monthInput.value = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
        }
        fetchPayments(0);
    }
    if (document.getElementById('table-unpaid-body')) initPaymentRoomsPage();
});