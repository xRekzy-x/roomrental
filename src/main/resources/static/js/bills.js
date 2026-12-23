// --- QUẢN LÝ ĐIỆN NƯỚC TRỰC TIẾP TRÊN DÒNG (SPREADSHEET-STYLE UTILITY BILLS) ---

document.addEventListener('DOMContentLoaded', () => {
    if (document.getElementById('table-bills-body')) {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        document.getElementById('bill-month-select').value = `${year}-${month}`;
        fetchUtilityBills();
    }
});

function getPreviousMonth(monthStr) {
    const [year, month] = monthStr.split('-').map(Number);
    const prevDate = new Date(year, month - 2, 1);
    const prevYear = prevDate.getFullYear();
    const prevMonth = String(prevDate.getMonth() + 1).padStart(2, '0');
    return `${prevYear}-${prevMonth}`;
}

// Hàm tạo badge so sánh số điện mới trên bảng với chỉ số AI (meterValue)
function getInlineAiCompareHtml(roomNumber, currentNewElec, meterValue, roomPrice) {
    if (meterValue === null || meterValue === undefined || meterValue === '') return '';
    const diff = Number(currentNewElec) - Number(meterValue);
    if (diff === 0) {
        return `<div id="ai-cmp-${roomNumber}" style="font-size: 0.7rem; color: var(--success); margin-top: 3px; font-weight: 600;">✓ Khớp AI (${meterValue})</div>`;
    }
    const diffSign = diff > 0 ? `+${diff}` : `${diff}`;
    return `
        <div id="ai-cmp-${roomNumber}" style="font-size: 0.7rem; color: #d97706; background: #fef3c7; border: 1px solid #fde68a; border-radius: 4px; padding: 2px 4px; margin-top: 3px; line-height: 1.2;">
            ⚠️ AI: <b>${meterValue}</b> (${diffSign})
            <button type="button" onclick="applyAiValueToRow('${roomNumber}', ${meterValue}, ${roomPrice})"
                    style="background: #f59e0b; color: #fff; border: none; border-radius: 3px; padding: 1px 4px; font-size: 0.65rem; cursor: pointer; margin-left: 2px;">
                Lấy
            </button>
        </div>
    `;
}

function applyAiValueToRow(roomNumber, aiValue, roomPrice) {
    const newInput = document.getElementById(`new-${roomNumber}`);
    if (!newInput) return;
    newInput.value = aiValue;
    recalculateInlineRow(roomNumber, roomPrice);
}

// Lưu map meterValue và roomPrice theo phòng để cập nhật realtime khi user gõ / load tháng trước
let currentBoardMeterMap = {};
let currentBoardRoomPriceMap = {};
function renderUtilityBoard(boardData, fromCache) {
    const { rooms = [], bills = [], prevBills = [], meters = [] } = boardData || {};

    currentBoardRoomPriceMap = {};
    rooms.forEach(r => { currentBoardRoomPriceMap[r.roomNumber] = r.price; });

    const billMap = {};
    bills.forEach(b => { billMap[b.roomNumber] = b; });

    const prevBillMap = {};
    prevBills.forEach(b => { prevBillMap[b.roomNumber] = b; });

    const meterMap = {};
    currentBoardMeterMap = {};
    meters.forEach(m => {
        meterMap[m.roomNumber] = m;
        currentBoardMeterMap[m.roomNumber] = m.meterValue;
    });

    const tbody = document.getElementById('table-bills-body');
    if (!tbody) return;

    const sortedRooms = [...rooms].sort((a, b) => a.roomNumber.localeCompare(b.roomNumber));
    const rowsHtml = sortedRooms.map(r => {
        const b = billMap[r.roomNumber];
        const prevB = prevBillMap[r.roomNumber];
        const meterData = meterMap[r.roomNumber];

        let oldElec = 0;
        let newElec = 0;
        let elecFee = 3500;
        let waterFee = 15000;
        let internetFee = 100000;
        let washingMachineFee = 50000;
        let otherFee = 0;
        let totalAmount = r.price;
        let isCreated = false;
        let billId = null;

        if (b) {
            oldElec = b.oldElectricity;
            newElec = b.newElectricity;
            elecFee = b.electricityFee;
            waterFee = b.waterFee;
            internetFee = b.internetFee;
            washingMachineFee = b.washingMachineFee;
            otherFee = b.otherFee;
            totalAmount = b.totalAmount;
            isCreated = true;
            billId = b.id;
        } else {
            oldElec = (prevB && prevB.newElectricity != null) ? prevB.newElectricity : 0;
            newElec = meterData ? meterData.meterValue : oldElec;
            const elecCost = Math.max(0, newElec - oldElec) * elecFee;
            totalAmount = r.price + elecCost + waterFee + internetFee + washingMachineFee + otherFee;
        }

        const hasAiMismatch = meterData && meterData.meterValue != null && Number(newElec) !== Number(meterData.meterValue);
        const aiCompareHtml = meterData ? getInlineAiCompareHtml(r.roomNumber, newElec, meterData.meterValue, r.price) : '';
        const hasMeterImg = Boolean(meterData && meterData.imageUrl);
        const thumbUrl = hasMeterImg ? getOptimizedImageUrl(meterData.imageUrl, 100) : '';

        return `
            <tr id="row-${r.roomNumber}" style="${!isCreated ? 'background-color: #fffdf5;' : ''}">
                <td data-label="Số phòng" style="font-weight: bold; font-family: monospace;">
                    ${r.roomNumber}
                </td>
                <td data-label="Số Điện Cũ">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="old-${r.roomNumber}" value="${oldElec}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 70px;">
                    </div>
                </td>
                <td data-label="Số Điện Mới">
                    <div style="display: flex; flex-direction: column; align-items: center;">
                        <input type="number" class="inline-input" id="new-${r.roomNumber}" value="${newElec}"
                               oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})"
                               style="width: 70px; ${hasAiMismatch ? 'border-color: #f59e0b; background-color: #fffbeb;' : ''}">
                        ${aiCompareHtml}
                    </div>
                </td>
                <td data-label="Ảnh đồng hồ">
                    <div style="display: flex; gap: 4px; align-items: center; justify-content: center;">
                        ${hasMeterImg
                            ? `<a href="${meterData.imageUrl}" target="_blank" title="Xem ảnh gốc">
                                   <img src="${thumbUrl}" loading="lazy" alt="ĐH ${r.roomNumber}" style="width: 34px; height: 34px; object-fit: cover; border-radius: 4px; border: 1px solid var(--border-color);">
                               </a>`
                            : ''}
                        <button onclick="openMeterModal('${r.roomNumber}', ${r.price}, ${hasMeterImg ? `'${meterData.imageUrl}'` : 'null'}, ${meterData ? meterData.meterValue : 'null'})"
                                class="btn btn-secondary"
                                style="font-size: 0.72rem; padding: 4px 6px;">
                            ${hasMeterImg ? 'Đổi ảnh' : '+ Ảnh'}
                        </button>
                    </div>
                </td>
                <td data-label="Đơn giá điện">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="elecFee-${r.roomNumber}" value="${elecFee}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 80px;">
                    </div>
                </td>
                <td data-label="Tiền nước khoán">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="waterFee-${r.roomNumber}" value="${waterFee}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 85px;">
                    </div>
                </td>
                <td data-label="Internet">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="internet-${r.roomNumber}" value="${internetFee}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 85px;">
                    </div>
                </td>
                <td data-label="Máy giặt">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="wash-${r.roomNumber}" value="${washingMachineFee}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 80px;">
                    </div>
                </td>
                <td data-label="Rác/VS/Điện chung">
                    <div style="display: flex; gap: 4px; align-items: center;">
                        <input type="number" class="inline-input" id="other-${r.roomNumber}" value="${otherFee}" oninput="recalculateInlineRow('${r.roomNumber}', ${r.price})" style="width: 80px;">
                    </div>
                </td>
                <td data-label="Tổng hóa đơn" id="total-${r.roomNumber}" style="font-weight: bold; color: var(--primary); font-family: monospace;">
                    ${parseFloat(totalAmount).toLocaleString()}đ
                </td>
                <td data-label="Hành động">
                    <div style="display: flex; gap: 4px;">
                        <button onclick="saveInlineBill('${r.roomNumber}', ${r.price})" class="btn" id="btn-save-${r.roomNumber}" style="font-size: 0.75rem; padding: 4px 8px; width: auto; color: white; background-color: ${isCreated ? 'var(--success)' : 'var(--primary)'};">
                            ${isCreated ? 'Lưu' : 'Lập'}
                        </button>
                        ${isCreated ? `<button onclick="deleteInlineBill(${billId})" class="btn btn-danger" style="font-size: 0.75rem; padding: 4px 8px;">Xoá</button>` : ''}
                    </div>
                </td>
            </tr>
        `;
    });

    tbody.innerHTML = rowsHtml.join('');
    if (!fromCache) log(`Đã nạp bảng tính trực tiếp cho ${rooms.length} phòng.`);
}

async function fetchUtilityBills() {
    const month = document.getElementById('bill-month-select').value;

    try {
        await swrFetch(
            `utilityBoard_${month}`,
            async () => {
                const res = await fetch(`${API_BASE}/utility-bills/board?month=${encodeURIComponent(month)}`);
                if (!res.ok) throw new Error("Không thể tải dữ liệu bảng hóa đơn.");
                return res.json();
            },
            (boardData, fromCache) => renderUtilityBoard(boardData, fromCache),
            () => renderTableSkeleton('table-bills-body', 11, 6)
        );
    } catch (err) {
        log(err.message, true);
    }
}

// Hàm tính toán tức thì ngay khi người dùng gõ số (không cần load lại trang)
function recalculateInlineRow(roomNumber, roomPrice) {
    const oldElec = parseInt(document.getElementById(`old-${roomNumber}`).value) || 0;
    const newInput = document.getElementById(`new-${roomNumber}`);
    const newElec = parseInt(newInput.value) || 0;
    const elecFee = parseFloat(document.getElementById(`elecFee-${roomNumber}`).value) || 0;
    const waterFee = parseFloat(document.getElementById(`waterFee-${roomNumber}`).value) || 0;
    const internetFee = parseFloat(document.getElementById(`internet-${roomNumber}`).value) || 0;
    const washingMachineFee = parseFloat(document.getElementById(`wash-${roomNumber}`).value) || 0;
    const otherFee = parseFloat(document.getElementById(`other-${roomNumber}`).value) || 0;

    const elecUsage = Math.max(0, newElec - oldElec);
    const elecCost = elecUsage * elecFee;

    const total = roomPrice + elecCost + waterFee + internetFee + washingMachineFee + otherFee;

    document.getElementById(`total-${roomNumber}`).textContent = total.toLocaleString() + "đ";

    // Cập nhật realtime trạng thái so sánh với số AI
    const aiVal = currentBoardMeterMap[roomNumber];
    const cmpContainer = document.getElementById(`ai-cmp-${roomNumber}`);
    if (aiVal !== null && aiVal !== undefined && cmpContainer) {
        cmpContainer.outerHTML = getInlineAiCompareHtml(roomNumber, newElec, aiVal, roomPrice);
        if (Number(newElec) !== Number(aiVal)) {
            newInput.style.borderColor = '#f59e0b';
            newInput.style.backgroundColor = '#fffbeb';
        } else {
            newInput.style.borderColor = '';
            newInput.style.backgroundColor = '';
        }
    }

    const saveBtn = document.getElementById(`btn-save-${roomNumber}`);
    if (saveBtn) {
        saveBtn.style.boxShadow = "0 0 8px var(--warning)";
    }
}
function renderBulkComparisonBox(roomNumber) {
    const state = bulkRoomStates[roomNumber];
    if (!state) return '';

    const existingNew = state.existingNewElec;
    const inputEl = document.getElementById(`bulk-val-${roomNumber}`);
    const aiOrInputVal = inputEl ? inputEl.value.trim() : String(state.meterValue ?? '');

    if (existingNew === null || existingNew === undefined || existingNew === '') {
        return `<div id="bulk-cmp-${roomNumber}" style="margin-top: 6px; font-size: 12px; color: #64748b;">
            Số điện mới trên hóa đơn: <i>Chưa lập hóa đơn</i>
        </div>`;
    }

    if (aiOrInputVal === '') {
        return `<div id="bulk-cmp-${roomNumber}" style="margin-top: 6px; font-size: 12px; color: #0369a1; background: #f0f9ff; padding: 5px 8px; border-radius: 6px; border: 1px solid #bae6fd;">
            📄 Số điện mới trên hóa đơn: <strong>${existingNew} kWh</strong>
        </div>`;
    }

    const diff = Number(aiOrInputVal) - Number(existingNew);
    if (diff === 0) {
        return `<div id="bulk-cmp-${roomNumber}" style="margin-top: 6px; font-size: 12px; color: #059669; background: #ecfdf5; padding: 5px 8px; border-radius: 6px; border: 1px solid #a7f3d0; font-weight: 600;">
            ✅ Khớp với số điện mới trên hóa đơn (${existingNew} kWh)
        </div>`;
    }

    const sign = diff > 0 ? `+${diff}` : `${diff}`;
    return `<div id="bulk-cmp-${roomNumber}" style="margin-top: 6px; font-size: 12px; color: #b45309; background: #fffbeb; padding: 6px 8px; border-radius: 6px; border: 1px solid #fde68a; display: flex; justify-content: space-between; align-items: center; gap: 6px;">
        <span>⚠️ Lệch hóa đơn: <strong>${existingNew} kWh</strong> (Chênh <b>${sign} kWh</b>)</span>
        <button type="button" onclick="useExistingBillElecInBulk('${roomNumber}')"
                style="background: #fff; border: 1px solid #f59e0b; color: #b45309; border-radius: 4px; padding: 2px 6px; font-size: 11px; font-weight: 600; cursor: pointer; white-space: nowrap;">
            Dùng ${existingNew}
        </button>
    </div>`;
}
function updateBulkComparison(roomNumber) {
    const box = document.getElementById(`bulk-cmp-${roomNumber}`);
    if (box) {
        box.outerHTML = renderBulkComparisonBox(roomNumber);
    }
}

function useExistingBillElecInBulk(roomNumber) {
    const state = bulkRoomStates[roomNumber];
    const inputEl = document.getElementById(`bulk-val-${roomNumber}`);
    if (!state || !inputEl || state.existingNewElec == null) return;
    inputEl.value = state.existingNewElec;
    updateBulkComparison(roomNumber);
}
// Gửi yêu cầu lưu dữ liệu của dòng xuống Backend
async function saveInlineBill(roomNumber, roomPrice) {
    const month = document.getElementById('bill-month-select').value;
    
    const payload = {
        roomNumber: roomNumber,
        billingMonth: month,
        oldElectricity: parseInt(document.getElementById(`old-${roomNumber}`).value) || 0,
        newElectricity: parseInt(document.getElementById(`new-${roomNumber}`).value) || 0,
        electricityFee: parseFloat(document.getElementById(`elecFee-${roomNumber}`).value) || 0,
        waterFee: parseFloat(document.getElementById(`waterFee-${roomNumber}`).value) || 0,
        internetFee: parseFloat(document.getElementById(`internet-${roomNumber}`).value) || 0,
        washingMachineFee: parseFloat(document.getElementById(`wash-${roomNumber}`).value) || 0,
        otherFee: parseFloat(document.getElementById(`other-${roomNumber}`).value) || 0,
        roomPrice: roomPrice,
    };

    if (payload.newElectricity < payload.oldElectricity) {
        alert(`Lỗi phòng ${roomNumber}: Số điện mới không được nhỏ hơn số điện cũ.`);
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/utility-bills`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errText = await res.text();
            throw new Error(errText || "Lỗi máy chủ.");
        }

        log(`Đã lưu thành công hóa đơn phòng ${roomNumber} kỳ ${month}.`);
        invalidateSwrCache([`utilityBoard_${month}`, `paymentRoomStatus_${month}`]);
        
        // Tải lại bảng để cập nhật trạng thái màu dòng và ID hóa đơn mới
        fetchUtilityBills();
    } catch (err) {
        alert(`Lỗi lưu hóa đơn phòng ${roomNumber}: ` + err.message);
        log(err.message, true);
    }
}

async function deleteInlineBill(billId) {
    if (!confirm("Bạn chắc chắn muốn xóa hóa đơn này?")) return;
    const month = document.getElementById('bill-month-select')?.value || '';
    try {
        const res = await fetch(`${API_BASE}/utility-bills/${billId}`, { method: 'DELETE' });
        if (!res.ok) throw new Error("Không thể xóa.");
        invalidateSwrCache([`utilityBoard_${month}`, `paymentRoomStatus_${month}`]);
        log("Đã xóa hóa đơn thành công.");
        fetchUtilityBills();
    } catch (err) {
        log(err.message, true);
    }
}

function closeBillModal() {
    const modal = document.getElementById('bill-modal');
    if (modal) modal.style.display = 'none';
}

// Nạp số điện mới tháng trước -> số điện cũ tháng này (kèm đơn giá & phí định kỳ tháng trước)
async function loadPreviousMonthFees() {
    const monthSelect = document.getElementById('bill-month-select');
    const currentMonth = monthSelect ? monthSelect.value : '';
    if (!currentMonth) {
        alert('Vui lòng chọn kỳ thanh toán trước.');
        return;
    }

    const prevMonth = getPreviousMonth(currentMonth);
    log(`Đang tải dữ liệu từ kỳ ${prevMonth}...`);

    try {
        const res = await fetch(`${API_BASE}/utility-bills?month=${encodeURIComponent(prevMonth)}`);
        if (!res.ok) throw new Error(`Không thể tải dữ liệu hóa đơn kỳ ${prevMonth}.`);
        const prevBills = await res.json();

        if (!Array.isArray(prevBills) || prevBills.length === 0) {
            alert(`Không tìm thấy hóa đơn nào của kỳ trước (${prevMonth}).`);
            return;
        }

        let updatedCount = 0;
        for (const pb of prevBills) {
            const rNum = pb.roomNumber;
            const oldInput = document.getElementById(`old-${rNum}`);
            if (!oldInput) continue;

            if (pb.newElectricity !== null && pb.newElectricity !== undefined) {
                oldInput.value = pb.newElectricity;
            }

            const elecFeeInput = document.getElementById(`elecFee-${rNum}`);
            if (elecFeeInput && pb.electricityFee !== null && pb.electricityFee !== undefined) {
                elecFeeInput.value = pb.electricityFee;
            }
            const waterFeeInput = document.getElementById(`waterFee-${rNum}`);
            if (waterFeeInput && pb.waterFee !== null && pb.waterFee !== undefined) {
                waterFeeInput.value = pb.waterFee;
            }
            const internetInput = document.getElementById(`internet-${rNum}`);
            if (internetInput && pb.internetFee !== null && pb.internetFee !== undefined) {
                internetInput.value = pb.internetFee;
            }
            const washInput = document.getElementById(`wash-${rNum}`);
            if (washInput && pb.washingMachineFee !== null && pb.washingMachineFee !== undefined) {
                washInput.value = pb.washingMachineFee;
            }
            const otherInput = document.getElementById(`other-${rNum}`);
            if (otherInput && pb.otherFee !== null && pb.otherFee !== undefined) {
                otherInput.value = pb.otherFee;
            }

            const roomPrice = currentBoardRoomPriceMap[rNum] ?? pb.roomPrice ?? 0;
            recalculateInlineRow(rNum, roomPrice);
            updatedCount++;
        }

        log(`Đã nạp số điện mới kỳ ${prevMonth} vào số điện cũ kỳ ${currentMonth} (kèm phí định kỳ) cho ${updatedCount} phòng.`);
        alert(`Đã nạp số điện cũ & phí từ kỳ ${prevMonth} cho ${updatedCount} phòng! Hãy kiểm tra và bấm Lưu / Lập tất cả.`);
    } catch (err) {
        alert('Lỗi tải dữ liệu tháng trước: ' + err.message);
        log(err.message, true);
    }
}

// Lưu / Lập hóa đơn đồng loạt cho tất cả các phòng đang hiển thị trên bảng
async function saveAllInlineBills() {
    const monthSelect = document.getElementById('bill-month-select');
    const month = monthSelect ? monthSelect.value : '';
    if (!month) {
        alert('Vui lòng chọn kỳ thanh toán trước.');
        return;
    }

    const roomNumbers = Object.keys(currentBoardRoomPriceMap).filter(rNum => document.getElementById(`old-${rNum}`));
    if (roomNumbers.length === 0) {
        alert('Chưa có danh sách phòng trên bảng để lập hóa đơn.');
        return;
    }

    if (!confirm(`Xác nhận lập / lưu hóa đơn cho tất cả ${roomNumbers.length} phòng trong kỳ ${month}?`)) {
        return;
    }

    const btn = document.getElementById('btn-save-all-bills');
    const originalText = btn ? btn.textContent : 'Lập tất cả';
    if (btn) {
        btn.disabled = true;
        btn.textContent = `Đang lưu 0/${roomNumbers.length}...`;
    }

    let successCount = 0;
    let doneCount = 0;
    const failedRooms = [];

    const saveOne = async (rNum) => {
        const oldElec = parseInt(document.getElementById(`old-${rNum}`).value, 10) || 0;
        const newElec = parseInt(document.getElementById(`new-${rNum}`).value, 10) || 0;
        const payload = {
            roomNumber: rNum,
            billingMonth: month,
            oldElectricity: oldElec,
            newElectricity: newElec,
            electricityFee: parseFloat(document.getElementById(`elecFee-${rNum}`).value) || 0,
            waterFee: parseFloat(document.getElementById(`waterFee-${rNum}`).value) || 0,
            internetFee: parseFloat(document.getElementById(`internet-${rNum}`).value) || 0,
            washingMachineFee: parseFloat(document.getElementById(`wash-${rNum}`).value) || 0,
            otherFee: parseFloat(document.getElementById(`other-${rNum}`).value) || 0,
            roomPrice: currentBoardRoomPriceMap[rNum]
        };

        if (payload.newElectricity < payload.oldElectricity) {
            failedRooms.push(`${rNum} (điện mới < điện cũ)`);
            return;
        }

        try {
            const res = await fetch(`${API_BASE}/utility-bills`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const errText = await res.text().catch(() => res.statusText);
                failedRooms.push(`${rNum} (${errText})`);
            } else {
                successCount++;
            }
        } catch (err) {
            failedRooms.push(`${rNum} (${err.message})`);
        } finally {
            doneCount++;
            if (btn) btn.textContent = `Đang lưu ${doneCount}/${roomNumbers.length}...`;
        }
    };

    // Chạy theo batch 4 phòng song song để nhanh và ổn định
    const BATCH_SIZE = 4;
    for (let i = 0; i < roomNumbers.length; i += BATCH_SIZE) {
        const batch = roomNumbers.slice(i, i + BATCH_SIZE);
        await Promise.all(batch.map(saveOne));
    }

    if (btn) {
        btn.disabled = false;
        btn.textContent = originalText;
    }

    invalidateSwrCache([`utilityBoard_${month}`, `paymentRoomStatus_${month}`]);
    await fetchUtilityBills();

    if (failedRooms.length === 0) {
        log(`Đã lập / lưu thành công hóa đơn cho tất cả ${successCount}/${roomNumbers.length} phòng kỳ ${month}.`);
        alert(`✅ Đã lập / lưu thành công hóa đơn cho tất cả ${successCount} phòng kỳ ${month}!`);
    } else {
        log(`Đã lưu ${successCount}/${roomNumbers.length} phòng. Lỗi: ${failedRooms.join(', ')}`, true);
        alert(`⚠️ Đã lưu ${successCount}/${roomNumbers.length} phòng.\nCác phòng chưa lưu được:\n- ${failedRooms.join('\n- ')}`);
    }
}
async function downloadAllInvoices() {
    const monthSelect = document.getElementById('bill-month-select');
    const month = monthSelect ? monthSelect.value : '';

    if (!month) {
        alert('Vui lòng chọn kỳ thanh toán trước khi tải.');
        return;
    }

    if (!confirm(`Xác nhận kết xuất hóa đơn kỳ ${month} để in / lưu PDF?`)) {
        return;
    }

    log(`Đang khởi tạo hóa đơn kỳ ${month}...`);

    try {
        const billsRes = await fetch(`${API_BASE}/utility-bills?month=${month}`);
        if (!billsRes.ok) throw new Error("Không thể tải danh sách hóa đơn.");
        const bills = await billsRes.json();

        if (bills.length === 0) {
            alert(`Không tìm thấy hóa đơn nào đã lập trong kỳ ${month} để tải về.`);
            return;
        }

        const rentersRes = await fetch(`${API_BASE}/renters`);
        const renters = rentersRes.ok ? await rentersRes.json() : [];

        const renterMap = {};
        renters.forEach(r => {
            if (r.roomNumber) {
                if (!renterMap[r.roomNumber]) renterMap[r.roomNumber] = [];
                renterMap[r.roomNumber].push(`${r.fullName} - ${r.phone || '-'}`);
            }
        });

        bills.sort((a, b) => a.roomNumber.localeCompare(b.roomNumber));

        const [year, monthVal] = month.split('-');
        const monthDisplay = parseInt(monthVal);

        let pagesHtml = '';
        bills.forEach(bill => {
            const roomNumber = bill.roomNumber;
            const tenants = renterMap[roomNumber];
            const tenantDisplay = tenants && tenants.length > 0
                ? tenants.join(', ')
                : `Phòng ${roomNumber} -`;

            const oldElec = bill.oldElectricity !== null ? bill.oldElectricity : 0;
            const newElec = bill.newElectricity !== null ? bill.newElectricity : 0;
            const elecUsage = Math.max(0, newElec - oldElec);
            const elecCost = elecUsage * (bill.electricityFee || 3500);
            const totalAmountRounded = Math.max(0, Math.round(Number(bill.totalAmount) || 0));
            const transferContent = `GODAU ${roomNumber} ${monthVal}${year}`;
            const qrUrl = `https://qr.sepay.vn/img?acc=SEP194GODAU&bank=OCB&amount=${totalAmountRounded}&des=${encodeURIComponent(transferContent)}&template=compact`;

            pagesHtml += `
                <div class="invoice-pdf-page">
                    <div class="header-right">
                        Điện thoại liên hệ<br>
                        0852.306.726 (chú Văn)
                        <div class="underline"></div>
                    </div>

                    <div class="address-title">Nhà 194/14 Gò Dầu</div>

                    <div class="main-title">PHIẾU THANH TOÁN TIỀN PHÒNG THÁNG ${monthDisplay} / ${year}</div>
                    <div class="room-title">PHÒNG : ${roomNumber}</div>
                    <div class="payment-period">
                        (Thời gian thanh toán từ 1/${monthDisplay} đến ngày 5/${monthDisplay},<br>
                        Ưu tiên nhận tiền mặt tại phòng đối diện 101)
                    </div>

                    <div class="tenant-info">Họ tên: ${tenantDisplay}</div>

                    <table>
                        <thead>
                            <tr>
                                <th style="width: 8%;">STT</th>
                                <th style="width: 38%;">Nội dung chi phí</th>
                                <th style="width: 17%;">Chỉ số cũ</th>
                                <th style="width: 17%;">Chỉ số mới</th>
                                <th style="width: 20%;">Thành Tiền</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td class="row-stt">1</td>
                                <td class="row-label">Tiền phòng</td>
                                <td></td>
                                <td></td>
                                <td class="price-cell">${parseFloat(bill.roomPrice).toLocaleString()} đ</td>
                            </tr>
                            <tr>
                                <td class="row-stt">2</td>
                                <td class="row-label">Tiền điện</td>
                                <td>${elecUsage > 0 ? oldElec : ''}</td>
                                <td>${elecUsage > 0 ? newElec : ''}</td>
                                <td class="price-cell">${elecUsage > 0 ? parseFloat(elecCost).toLocaleString() + ' đ' : ''}</td>
                            </tr>
                            <tr>
                                <td class="row-stt">3</td>
                                <td class="row-label">Tiền nước</td>
                                <td></td>
                                <td></td>
                                <td class="price-cell">${bill.waterFee > 0 ? parseFloat(bill.waterFee).toLocaleString() + ' đ' : ''}</td>
                            </tr>
                            <tr>
                                <td class="row-stt">4</td>
                                <td class="row-label">Tiền internet</td>
                                <td></td>
                                <td></td>
                                <td class="price-cell">${bill.internetFee > 0 ? parseFloat(bill.internetFee).toLocaleString() + ' đ' : ''}</td>
                            </tr>
                            <tr>
                                <td class="row-stt">5</td>
                                <td class="row-label">Tiền rác + VS + điện chung</td>
                                <td></td>
                                <td></td>
                                <td class="price-cell">${bill.otherFee > 0 ? parseFloat(bill.otherFee).toLocaleString() + ' đ' : ''}</td>
                            </tr>
                            <tr>
                                <td class="row-stt">6</td>
                                <td class="row-label">Tiền máy giặt</td>
                                <td></td>
                                <td></td>
                                <td class="price-cell">${bill.washingMachineFee > 0 ? parseFloat(bill.washingMachineFee).toLocaleString() + ' đ' : ''}</td>
                            </tr>
                            <tr>
                                <td></td>
                                <td class="row-total">TỔNG</td>
                                <td></td>
                                <td></td>
                                <td class="total-cell">${parseFloat(bill.totalAmount).toLocaleString()} đ</td>
                            </tr>
                        </tbody>
                    </table>

                    <div class="footer-warning">*Lưu ý: Quét mã QR bên dưới để thanh toán đúng số tiền và giữ nguyên nội dung chuyển khoản.</div>
                    <div class="footer-bank-title">*THANH TOÁN QUA TÀI KHOẢN (QUÉT MÃ QR):</div>
                    <div class="footer-qr-box">
                        <img class="qr-img" src="${qrUrl}" alt="QR thanh toán phòng ${roomNumber}" />
                        <div class="footer-qr-info">
                            <div>● Ngân hàng: <b>OCB (Ngân hàng Phương Đông)</b></div>
                            <div>● Số tài khoản (VA): <b>SEP194GODAU</b></div>
                            <div>● Số tiền: <b style="color: #ff0000;">${totalAmountRounded.toLocaleString()} đ</b></div>
                            <div>● Nội dung CK: <b style="color: #ff0000;">${transferContent}</b></div>
                        </div>
                    </div>
                </div>
            `;
        });

        const printWindow = window.open('', '_blank');
        if (!printWindow) {
            alert('Trình duyệt đã chặn cửa sổ pop-up. Vui lòng cho phép pop-up cho trang này (biểu tượng bị chặn trên thanh địa chỉ) rồi thử lại.');
            return;
        }

        printWindow.document.write(`
            <!DOCTYPE html>
            <html lang="vi">
            <head>
                <meta charset="UTF-8">
                <title>Hoa_Don_Tong_Hop_Ky_${month}</title>
                <style>
                    @page { size: A4; margin: 15mm; }
                    * { box-sizing: border-box; }
                    body { font-family: Arial, sans-serif; color: #000; margin: 0; background: #fff; }
                    .invoice-pdf-page {
                        page-break-after: always;
                        padding: 10px;
                    }
                    .invoice-pdf-page:last-child { page-break-after: avoid; }
                    .header-right {
                        text-align: right; font-size: 14px; font-weight: bold;
                        color: #0020ff; line-height: 1.4;
                    }
                    .underline { width: 220px; height: 2px; background-color: #0020ff; margin: 4px 0 4px auto; }
                    .address-title {
                        font-size: 24px; font-weight: bold; color: #ff0000;
                        text-align: center; text-decoration: underline;
                        margin-top: 10px; margin-bottom: 20px;
                    }
                    .main-title, .room-title {
                        font-size: 18px; font-weight: bold; color: #ff0000;
                        text-align: center; margin-bottom: 6px;
                    }
                    .payment-period {
                        font-size: 14px; font-weight: bold; color: #ff0000;
                        text-align: center; margin-bottom: 20px;
                    }
                    .tenant-info { font-size: 15px; font-weight: bold; color: #0020ff; margin-bottom: 12px; }
                    table { width: 100%; border-collapse: collapse; margin-bottom: 20px; background: #fff; }
                    th, td { border: 2px solid #000; padding: 8px; text-align: center; font-size: 14px; color: #000; }
                    th { font-weight: bold; color: #ff0000; }
                    .row-stt { font-weight: bold; color: #ff0000; }
                    .row-label { font-weight: bold; color: #ff0000; text-align: left; }
                    .row-total { font-weight: bold; color: #ff0000; font-size: 15px; }
                    .price-cell { text-align: right; padding-right: 12px; font-weight: bold; }
                    .total-cell { text-align: right; padding-right: 12px; font-weight: bold; color: #ff0000; font-size: 15px; }
                    .footer-warning { font-size: 14px; font-weight: bold; color: #ff0000; margin-bottom: 10px; }
                    .footer-bank-title { font-size: 14px; font-weight: bold; color: #0020ff; margin-bottom: 8px; }
                    .footer-qr-box { display: flex; align-items: center; gap: 18px; margin-left: 12px; }
                    .qr-img { width: 150px; height: 150px; object-fit: contain; border: 1px solid #cbd5e1; border-radius: 6px; padding: 4px; background: #fff; }
                    .footer-qr-info { font-size: 14px; font-weight: bold; color: #0020ff; line-height: 1.7; }
                </style>
            </head>
            <body>
                ${pagesHtml}
            </body>
            </html>
        `);
        printWindow.document.close();

        printWindow.onload = () => {
            const imgs = Array.from(printWindow.document.images || []);
            Promise.all(imgs.map(img => img.complete
                ? Promise.resolve()
                : new Promise(resolve => { img.onload = resolve; img.onerror = resolve; })
            )).then(() => {
                printWindow.focus();
                printWindow.print();
            });
        };

        log(`Đã mở cửa sổ in hóa đơn kỳ ${month}. Trong hộp thoại in, chọn máy in là "Save as PDF" / "Lưu dưới dạng PDF" để tải về máy.`);

    } catch (err) {
        alert("Lỗi khi xuất hóa đơn: " + err.message);
        log(err.message, true);
    }
}
async function exportAsExcel() {
    const monthSelect = document.getElementById('bill-month-select');
    const month = monthSelect ? monthSelect.value : '';

    if (!month) {
        alert('Vui lòng chọn kỳ thanh toán trước khi xuất Excel.');
        return;
    }

    try {
        // 1. Tải dữ liệu hóa đơn của kỳ được chọn từ API
        const billsRes = await fetch(`${API_BASE}/utility-bills?month=${month}`);
        if (!billsRes.ok) throw new Error("Không thể tải danh sách hóa đơn.");
        const bills = await billsRes.json();

        if (bills.length === 0) {
            alert(`Không tìm thấy hóa đơn nào đã lập trong kỳ ${month} để xuất Excel.`);
            return;
        }

        // Sắp xếp danh sách hóa đơn theo số phòng tăng dần
        bills.sort((a, b) => a.roomNumber.localeCompare(b.roomNumber));

        // 2. Nội dung CSV (chuỗi thuần túy không chứa ký tự \uFEFF ở đầu)
        let csvContent = "";
        
        const headers = [
            "Số phòng",
            "Chỉ số điện cũ",
            "Chỉ số điện mới",
            "Điện năng tiêu thụ (kWh)",
            "Đơn giá điện (đ/kWh)",
            "Thành tiền điện (đ)",
            "Tiền nước khoán (đ)",
            "Tiền Internet (đ)",
            "Tiền Máy giặt (đ)",
            "Phát sinh khác (đ)",
            "Tiền phòng cơ bản (đ)",
            "Tổng hóa đơn (đ)"
        ];
        
        csvContent += headers.join(",") + "\n";

        bills.forEach(b => {
            const oldElec = b.oldElectricity !== null ? b.oldElectricity : 0;
            const newElec = b.newElectricity !== null ? b.newElectricity : 0;
            const usage = Math.max(0, newElec - oldElec);
            const elecCost = usage * (b.electricityFee || 3500);

            const row = [
                `"${b.roomNumber}"`, // Đặt trong dấu ngoặc kép kép để tránh lỗi định dạng tự động của Excel
                oldElec,
                newElec,
                usage,
                b.electricityFee || 3500,
                elecCost,
                b.waterFee || 0,
                b.internetFee || 0,
                b.washingMachineFee || 0,
                b.otherFee || 0,
                b.roomPrice,
                b.totalAmount
            ];
            csvContent += row.join(",") + "\n";
        });

        // 3. SỬA LỖI PHÔNG CHỮ: Truyền trực tiếp 3 Byte vật lý của UTF-8 BOM: 0xEF, 0xBB, 0xBF
        // Việc này đảm bảo trình duyệt tải về tệp tin có Byte dấu hiệu UTF-8 ở đầu tệp tin một cách chính xác nhất
        const bom = new Uint8Array([0xEF, 0xBB, 0xBF]);
        const blob = new Blob([bom, csvContent], { type: 'text/csv;charset=utf-8;' });
        
        const link = document.createElement("a");
        const url = URL.createObjectURL(blob);
        
        link.setAttribute("href", url);
        link.setAttribute("download", `Bao_Cao_Dien_Nuoc_Ky_${month}.csv`);
        link.style.visibility = 'hidden';
        
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        
        log(`Đã xuất báo cáo Excel kỳ ${month} (Đã xử lý hiển thị phông chữ tiếng Việt có dấu).`);

    } catch (err) {
        alert("Lỗi khi xuất tệp Excel: " + err.message);
        log(err.message, true);
    }
}
// Kích hoạt hộp thoại chọn tệp tin của hệ thống
function importExcel() {
    const fileInput = document.getElementById('import-excel-file');
    if (fileInput) fileInput.click();
}


// Xử lý đọc tệp tin Excel/CSV và nạp dữ liệu hàng loạt vào hệ thống
async function handleExcelImport(event) {
    const file = event.target.files[0];
    if (!file) return;

    const monthSelect = document.getElementById('bill-month-select');
    const month = monthSelect ? monthSelect.value : '';

    if (!month) {
        alert('Vui lòng chọn kỳ thanh toán trước khi nhập Excel.');
        event.target.value = ''; // Reset file input
        return;
    }

    if (!confirm(`Xác nhận nhập dữ liệu hóa đơn từ tệp "${file.name}" vào kỳ ${month}?`)) {
        event.target.value = '';
        return;
    }

    const reader = new FileReader();
    reader.onload = async function(e) {
        const text = e.target.result;
        const lines = text.split(/\r?\n/).filter(line => line.trim() !== '');

        if (lines.length <= 1) {
            alert("Tệp tin trống hoặc định dạng không hợp lệ.");
            event.target.value = '';
            return;
        }

        // Tự động bỏ qua dòng định cấu hình dấu tách "sep=" và dòng Tiêu đề cột nếu có
        let startIndex = 0;
        if (lines[0].toLowerCase().includes("sep=")) {
            startIndex = 2; // Bỏ qua dòng cấu hình sep= và dòng header
        } else if (lines[0].toLowerCase().includes("số phòng") || lines[0].toLowerCase().includes("so phong")) {
            startIndex = 1; // Bỏ qua dòng header
        }

        let successCount = 0;
        let errorCount = 0;
        const promises = [];

        log(`Đang phân tích tệp Excel và truyền dữ liệu...`);

        for (let i = startIndex; i < lines.length; i++) {
            const line = lines[i];
            
            // Nhận diện vạch chia cột động (CSV dấu phẩy hoặc dấu chấm phẩy của Excel vùng Châu Âu)
            const delimiter = line.includes(';') ? ';' : ',';
            const cols = line.split(delimiter).map(col => col.trim().replace(/^["']|["']$/g, ''));

            if (cols.length < 11) continue; // Bỏ qua nếu dòng không đủ cấu trúc cột tối thiểu

            const roomNumber = cols[0];
            const oldElec = parseInt(cols[1]) || 0;
            const newElec = parseInt(cols[2]) || 0;
            const elecFee = parseFloat(cols[4]) || 3500;
            const waterFee = parseFloat(cols[6]) || 0;
            const internetFee = parseFloat(cols[7]) || 0;
            const washingMachineFee = parseFloat(cols[8]) || 0;
            const otherFee = parseFloat(cols[9]) || 0;
            const roomPrice = parseFloat(cols[10]) || 0;

            // Kiểm tra tính hợp lệ cơ bản của chỉ số điện
            if (newElec < oldElec) {
                log(`⚠️ Lỗi dữ liệu phòng ${roomNumber}: Chỉ số mới (${newElec}) nhỏ hơn chỉ số cũ (${oldElec}). Bỏ qua phòng này.`, true);
                errorCount++;
                continue;
            }

            const payload = {
                roomNumber: roomNumber,
                billingMonth: month,
                oldElectricity: oldElec,
                newElectricity: newElec,
                electricityFee: elecFee,
                waterFee: waterFee,
                internetFee: internetFee,
                washingMachineFee: washingMachineFee,
                otherFee: otherFee,
                roomPrice: roomPrice
            };

            // Đưa các fetch request vào danh sách để gửi song song lên máy chủ
            const promise = fetch(`${API_BASE}/utility-bills`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            }).then(async res => {
                if (res.ok) {
                    successCount++;
                } else {
                    const errMsg = await res.text();
                    log(`❌ Lỗi nhập liệu phòng ${roomNumber}: ${errMsg}`, true);
                    errorCount++;
                }
            }).catch(err => {
                log(`❌ Sự cố kết nối khi nạp phòng ${roomNumber}: ${err.message}`, true);
                errorCount++;
            });

            promises.push(promise);
        }

        // Chờ toàn bộ các tiến trình truyền dữ liệu hoàn tất
        await Promise.all(promises);

        alert(`Kết quả nhập dữ liệu Excel kỳ ${month}:\n- Thành công: ${successCount} phòng\n- Thất bại/Bỏ qua: ${errorCount} phòng`);
        log(`Hoàn tất nạp dữ liệu từ Excel kỳ ${month}: Thành công ${successCount}, Thất bại/Bỏ qua ${errorCount}.`);
        
        // Làm sạch bộ chọn file và tải lại bảng dữ liệu trên màn hình
        event.target.value = '';
        fetchUtilityBills();
    };

    // Đọc tệp tin dưới dạng mã hóa UTF-8 để bảo toàn phông chữ tiếng Việt
    reader.readAsText(file, "UTF-8");
}
function openMeterModal(roomNumber, roomPrice, existingImageUrl, existingMeterValue) {
    const modal = document.getElementById('meter-photo-modal');
    if (!modal) return;

    const aiStatus = document.getElementById('meter-ai-status');
    if (aiStatus) aiStatus.style.display = 'none';

    const month = document.getElementById('bill-month-select').value;
    clearFormError('form-meter-photo');
    document.getElementById('form-meter-photo').reset();

    document.getElementById('meter-modal-room').textContent = roomNumber;
    document.getElementById('meter-modal-month').textContent = month;
    document.getElementById('meterModalRoomInput').value = roomNumber;
    document.getElementById('meterModalRoomPriceInput').value = roomPrice;

    // Ưu tiên lấy số điện từ DB đồng hồ, nếu chưa có thì lấy số đang gõ trên bảng
    const currentInputVal = document.getElementById(`new-${roomNumber}`)?.value || 0;
    document.getElementById('meterModalValueInput').value = existingMeterValue !== null ? existingMeterValue : currentInputVal;

    const imgEl = document.getElementById('meter-preview-img');
    const noImgText = document.getElementById('meter-no-img-text');

    if (existingImageUrl) {
        imgEl.src = existingImageUrl;
        imgEl.style.display = 'block';
        noImgText.style.display = 'none';
    } else {
        imgEl.src = '';
        imgEl.style.display = 'none';
        noImgText.style.display = 'block';
    }

    modal.style.display = 'flex';
}

function closeMeterModal() {
    const modal = document.getElementById('meter-photo-modal');
    if (modal) {
        clearFormError('form-meter-photo');
        modal.style.display = 'none';
    }
}

// Hàm dùng chung để nén ảnh và gọi Gemini AI đọc chỉ số đồng hồ điện
async function recognizeElectricMeterByAi(roomNumber, file, { oldValue = null, maxDiff = 1000 } = {}) {
    const compressedFile = await compressImage(file, 1024, 0.75);
    const formData = new FormData();
    formData.append('image', compressedFile);
    if (oldValue !== null && oldValue !== undefined && oldValue !== '') {
        formData.append('oldValue', oldValue);
    }
    formData.append('maxDiff', maxDiff);

    const res = await fetch(`${API_BASE}/rooms/${encodeURIComponent(roomNumber)}/electric-meters/ai-recognize`, {
        method: 'POST',
        body: formData
    });
    const data = await res.json().catch(() => ({}));
    if (!res.ok) {
        throw new Error(data.error || 'Không thể nhận diện tự động');
    }

    const hasValue = data.meterValue !== '' && data.meterValue !== null && data.meterValue !== undefined;
    return {
        success: hasValue,
        meterValue: hasValue ? data.meterValue : null,
        message: data.message || 'Không nhận ra chỉ số hợp lệ, vui lòng nhập tay'
    };
}

async function previewSelectedMeterImage(event) {
    const file = event.target.files[0];
    if (!file) return;

    const imgEl = document.getElementById('meter-preview-img');
    const noImgText = document.getElementById('meter-no-img-text');
    const aiStatus = document.getElementById('meter-ai-status');
    const valueInput = document.getElementById('meterModalValueInput');
    const roomNumber = document.getElementById('meterModalRoomInput').value;

    // 1. Hiển thị ảnh preview ngay lập tức
    imgEl.src = URL.createObjectURL(file);
    imgEl.style.display = 'block';
    noImgText.style.display = 'none';

    // 2. Gọi chung hàm nhận diện AI giống chức năng đọc đồng hồ điện hàng loạt
    if (aiStatus) {
        aiStatus.style.display = 'block';
        aiStatus.style.color = 'var(--primary)';
        aiStatus.textContent = '⏳ Gemini AI đang đọc chỉ số trên đồng hồ...';
    }

    try {
        const oldElecEl = document.getElementById(`old-${roomNumber}`);
        const oldValue = oldElecEl && oldElecEl.value !== '' ? oldElecEl.value : null;

        const result = await recognizeElectricMeterByAi(roomNumber, file, { oldValue, maxDiff: 1000 });

        if (result.success) {
            valueInput.value = result.meterValue;
            if (aiStatus) {
                aiStatus.style.color = 'var(--success)';
                aiStatus.textContent = `✅ AI đã đọc được chỉ số: ${result.meterValue} kWh (Vui lòng kiểm tra lại trước khi lưu)`;
            }
            log(`Gemini AI nhận diện chỉ số phòng ${roomNumber}: ${result.meterValue} kWh`);
        } else {
            valueInput.value = '';
            if (aiStatus) {
                aiStatus.style.color = 'var(--warning)';
                aiStatus.textContent = `⚠️ ${result.message}`;
            }
        }
    } catch (err) {
        if (aiStatus) {
            aiStatus.style.color = 'var(--danger)';
            aiStatus.textContent = '❌ Lỗi AI: ' + err.message;
        }
        log(err.message, true);
    }
}

async function uploadMeterPhoto() {
    clearFormError('form-meter-photo');

    const roomNumber = document.getElementById('meterModalRoomInput').value;
    const roomPrice = parseFloat(document.getElementById('meterModalRoomPriceInput').value) || 0;
    const billingMonth = document.getElementById('bill-month-select').value;
    const meterValue = document.getElementById('meterModalValueInput').value;
    const fileInput = document.getElementById('meterModalFileInput');
    const submitBtn = document.getElementById('btn-submit-meter');

    if (!fileInput.files || fileInput.files.length === 0) {
        showFormError('form-meter-photo', 'Vui lòng chọn hoặc chụp ảnh đồng hồ điện.');
        return;
    }

    submitBtn.disabled = true;
    submitBtn.textContent = 'Đang nén & tải ảnh lên...';

    try {
        const compressedFile = await compressImage(fileInput.files[0], 1024, 0.75);
        const formData = new FormData();
        formData.append('billingMonth', billingMonth);
        formData.append('meterValue', meterValue);
        formData.append('source', 'web');
        formData.append('image', compressedFile);

        const res = await fetch(`${API_BASE}/rooms/${roomNumber}/electric-meters`, {
            method: 'POST',
            body: formData
        });

        if (!res.ok) {
            const errData = await res.json().catch(() => ({}));
            throw new Error(errData.error || 'Không thể tải ảnh đồng hồ điện lên.');
        }

        const saved = await res.json();
        log(`Đã lưu ảnh đồng hồ điện phòng ${roomNumber} kỳ ${billingMonth} (Chỉ số: ${saved.meterValue}).`);

        // Tự động cập nhật thẳng số điện mới vào hóa đơn phòng trong DB
        const billPayload = {
            roomNumber: roomNumber,
            billingMonth: billingMonth,
            oldElectricity: parseInt(document.getElementById(`old-${roomNumber}`)?.value, 10) || 0,
            newElectricity: parseInt(saved.meterValue, 10) || 0,
            electricityFee: parseFloat(document.getElementById(`elecFee-${roomNumber}`)?.value) || 3500,
            waterFee: parseFloat(document.getElementById(`waterFee-${roomNumber}`)?.value) || 15000,
            internetFee: parseFloat(document.getElementById(`internet-${roomNumber}`)?.value) || 100000,
            washingMachineFee: parseFloat(document.getElementById(`wash-${roomNumber}`)?.value) || 50000,
            otherFee: parseFloat(document.getElementById(`other-${roomNumber}`)?.value) || 0,
            roomPrice: roomPrice
        };
        await fetch(`${API_BASE}/utility-bills`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(billPayload)
        });

        invalidateSwrCache([`utilityBoard_${billingMonth}`, `paymentRoomStatus_${billingMonth}`]);

        // Đồng bộ luôn chỉ số điện mới vào dòng hóa đơn tương ứng và tính lại tiền
        const newElecInput = document.getElementById(`new-${roomNumber}`);
        if (newElecInput) {
            newElecInput.value = saved.meterValue;
            recalculateInlineRow(roomNumber, roomPrice);
        }

        closeMeterModal();
        fetchUtilityBills();
    } catch (err) {
        showFormError('form-meter-photo', err.message);
        log(err.message, true);
    } finally {
        submitBtn.disabled = false;
        submitBtn.textContent = 'Lưu ảnh & Cập nhật số điện';
    }
}
// Lưu trữ file ảnh mới chọn theo từng phòng: { "101": File, "102": File }
let bulkNewFiles = {};
// Lưu trữ dữ liệu hiện tại của từng phòng: { "101": { existingImageUrl, oldElectric, meterValue } }
let bulkRoomStates = {};


async function openBulkMeterModal() {
    const modal = document.getElementById('bulkMeterReaderModal');
    const container = document.getElementById('bulkMeterRoomsContainer');
    const globalStatus = document.getElementById('bulkMeterGlobalStatus');
    if (!modal || !container) return;

    bulkNewFiles = {};
    bulkRoomStates = {};
    globalStatus.style.display = 'none';

    const monthInput = document.getElementById('bill-month-select') || document.querySelector('input[type="month"]');
    const billingMonth = monthInput && monthInput.value ? monthInput.value : new Date().toISOString().slice(0, 7);
    document.getElementById('bulkMeterMonthLabel').textContent = `Kỳ thanh toán: ${billingMonth}`;

    container.innerHTML = '<div style="text-align:center; padding: 30px; color:#64748b;">⏳ Đang tải danh sách tất cả các phòng...</div>';
    modal.style.display = 'flex';

    try {
        const res = await fetch(`${API_BASE}/utility-bills/board?month=${encodeURIComponent(billingMonth)}`);
        if (!res.ok) throw new Error('Không thể tải dữ liệu từ máy chủ');
        const { rooms = [], bills = [], prevBills = [], meters = [] } = await res.json();

        if (!Array.isArray(rooms) || rooms.length === 0) {
            container.innerHTML = '<div style="text-align:center; padding: 30px; color:#ef4444;">Chưa có phòng nào trong hệ thống.</div>';
            return;
        }

        rooms.sort((a, b) => String(a.roomNumber).localeCompare(String(b.roomNumber), undefined, { numeric: true }));

        const billMap = {};
        bills.forEach(b => { billMap[b.roomNumber] = b; });

        const prevBillMap = {};
        prevBills.forEach(b => { prevBillMap[b.roomNumber] = b; });

        const meterMap = {};
        meters.forEach(m => { meterMap[m.roomNumber] = m; });

        rooms.forEach(room => {
            const rNum = room.roomNumber;
            let oldElec = 0;

            if (billMap[rNum] && billMap[rNum].oldElectricity != null) {
                oldElec = billMap[rNum].oldElectricity;
            } else if (prevBillMap[rNum] && prevBillMap[rNum].newElectricity != null) {
                oldElec = prevBillMap[rNum].newElectricity;
            }

            const existingNewElec = (billMap[rNum] && billMap[rNum].newElectricity != null)
                ? billMap[rNum].newElectricity
                : null;

            const mData = meterMap[rNum];
            bulkRoomStates[rNum] = {
                roomNumber: rNum,
                roomPrice: room.price,
                existingBill: billMap[rNum] || null,
                existingImageUrl: mData ? (mData.imageUrl || null) : null,
                meterValue: mData && mData.meterValue != null ? mData.meterValue : '',
                oldElectric: oldElec,
                existingNewElec: existingNewElec
            };
        });

        container.innerHTML = rooms.map(room => {
            const rNum = room.roomNumber;
            const state = bulkRoomStates[rNum];
            const hasImg = Boolean(state.existingImageUrl);
            const oldElecText = (state.oldElectric !== null && state.oldElectric !== undefined)
                ? `${state.oldElectric} kWh`
                : 'Chưa có dữ liệu';

            return `
            <div id="bulk-row-${rNum}" style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; background: #ffffff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 14px; align-items: center;">
                <div style="border: 2px dashed #cbd5e1; border-radius: 10px; background: #f8fafc; min-height: 170px; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 10px; position: relative;">
                    <img id="bulk-img-${rNum}" src="${hasImg ? state.existingImageUrl : ''}" alt="Đồng hồ phòng ${rNum}"
                         style="display: ${hasImg ? 'block' : 'none'}; max-width: 100%; max-height: 160px; object-fit: contain; border-radius: 6px; margin-bottom: 8px;" />

                    <div id="bulk-placeholder-${rNum}" style="display: ${hasImg ? 'none' : 'block'}; text-align: center; color: #94a3b8; margin-bottom: 8px;">
                        <div style="font-size: 28px;">📷</div>
                        <div style="font-size: 13px;">Chưa có ảnh đồng hồ</div>
                    </div>

                    <label for="bulk-file-${rNum}"
                           style="background: #ffffff; border: 1px solid #cbd5e1; padding: 6px 12px; border-radius: 6px; font-size: 12px; font-weight: 600; color: #1e293b; cursor: pointer; display: inline-flex; align-items: center; gap: 4px;">
                        📸 ${hasImg ? 'Chụp / Đổi ảnh khác' : 'Chụp / Chọn ảnh'}
                    </label>
                    <input type="file" id="bulk-file-${rNum}" accept="image/*" capture="environment" style="display: none;"
                           onchange="handleBulkRowFileSelect(event, '${rNum}')" />
                </div>

                <div style="display: flex; flex-direction: column; gap: 10px;">
                    <div style="display: flex; align-items: center; justify-content: space-between;">
                        <span style="font-size: 13px; color: #64748b; font-weight: 600;">SỐ PHÒNG</span>
                        <span style="background: #eff6ff; color: #1d4ed8; font-weight: 700; font-size: 16px; padding: 4px 12px; border-radius: 6px; border: 1px solid #bfdbfe;">
                            Phòng ${rNum}
                        </span>
                    </div>

                    <div>
                        <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 6px;">
                            Chỉ số điện mới (kWh)
                        </label>
                        <input type="number" id="bulk-val-${rNum}" value="${state.meterValue}" placeholder="Nhập chỉ số kWh..."
                               oninput="updateBulkComparison('${rNum}')"
                               style="width: 100%; padding: 10px 12px; border: 1px solid #cbd5e1; border-radius: 8px; font-size: 18px; font-weight: 700; color: #0f172a; box-sizing: border-box;" />
                        <div style="margin-top: 5px; font-size: 12px; color: #64748b;">
                            Chỉ số điện cũ: <strong style="color: #0f172a; font-family: monospace;">${oldElecText}</strong>
                        </div>
                        ${renderBulkComparisonBox(rNum)}
                    </div>

                    <div id="bulk-status-${rNum}" style="font-size: 12px; min-height: 18px; color: #64748b;">
                        ${hasImg ? 'Đã có ảnh đồng hồ trên hệ thống' : 'Chưa có ảnh — bấm Chụp / Chọn ảnh bên trái'}
                    </div>
                </div>
            </div>`;
        }).join('');

    } catch (err) {
        container.innerHTML = `<div style="text-align:center; padding: 30px; color:#ef4444;">❌ Lỗi tải danh sách phòng: ${err.message}</div>`;
    }
}

function handleBulkRowFileSelect(event, roomNumber) {
    const file = event.target.files[0];
    if (!file) return;

    bulkNewFiles[roomNumber] = file;

    const imgEl = document.getElementById(`bulk-img-${roomNumber}`);
    const placeholderEl = document.getElementById(`bulk-placeholder-${roomNumber}`);
    const statusEl = document.getElementById(`bulk-status-${roomNumber}`);

    imgEl.src = URL.createObjectURL(file);
    imgEl.style.display = 'block';
    placeholderEl.style.display = 'none';
    statusEl.innerHTML = '<span style="color:#2563eb;">Đã chọn ảnh mới. Bấm <b>ĐIỀN BẰNG AI</b> ở trên để đọc số.</span>';
}

async function runBulkAiFill() {
    const btnAi = document.getElementById('btnBulkAiFill');
    const globalStatus = document.getElementById('bulkMeterGlobalStatus');
    const roomNumbers = Object.keys(bulkRoomStates);

    const roomsWithImages = roomNumbers.filter(rNum => bulkNewFiles[rNum] || bulkRoomStates[rNum].existingImageUrl);

    if (roomsWithImages.length === 0) {
        globalStatus.style.display = 'block';
        globalStatus.innerHTML = '<span style="color:#ef4444;">⚠️ Chưa có phòng nào có ảnh đồng hồ để AI đọc!</span>';
        return;
    }

    btnAi.disabled = true;
    btnAi.style.opacity = '0.7';
    globalStatus.style.display = 'block';
    globalStatus.innerHTML = `<span style="color:#2563eb;">✨ Gemini AI đang quét chỉ số cho ${roomsWithImages.length} phòng có ảnh...</span>`;

    let successCount = 0;

    for (const rNum of roomsWithImages) {
        const statusEl = document.getElementById(`bulk-status-${rNum}`);
        const valInput = document.getElementById(`bulk-val-${rNum}`);
        statusEl.innerHTML = '<span style="color:#2563eb;">⏳ AI đang đọc số...</span>';

        try {
            let fileToSend = bulkNewFiles[rNum];

            if (!fileToSend && bulkRoomStates[rNum].existingImageUrl) {
                const imgResp = await fetch(bulkRoomStates[rNum].existingImageUrl);
                const blob = await imgResp.blob();
                fileToSend = new File([blob], `meter_${rNum}.jpg`, { type: blob.type || 'image/jpeg' });
            }

            const oldElectric = bulkRoomStates[rNum].oldElectric;
            const result = await recognizeElectricMeterByAi(rNum, fileToSend, {
                oldValue: oldElectric,
                maxDiff: 1000
            });

            if (result.success) {
                valInput.value = result.meterValue;
                statusEl.innerHTML = `<span style="color:#10b981; font-weight:600;">✅ AI đọc được: ${result.meterValue} kWh</span>`;
                updateBulkComparison(rNum);
                successCount++;
            } else {
                valInput.value = '';
                statusEl.innerHTML = `<span style="color:#ef4444; font-weight:600;">❌ ${result.message}</span>`;
                updateBulkComparison(rNum);
            }
        } catch (err) {
            statusEl.innerHTML = `<span style="color:#ef4444;">❌ Lỗi AI: ${err.message}</span>`;
        }
    }

    btnAi.disabled = false;
    btnAi.style.opacity = '1';
    globalStatus.innerHTML = `<span style="color:#10b981; font-weight:600;">✅ Hoàn tất quét AI: Đọc thành công ${successCount}/${roomsWithImages.length} phòng. Kiểm tra đối chiếu rồi bấm "Lưu tất cả".</span>`;
}

async function saveAllBulkMeters() {
    const btnSave = document.getElementById('btnBulkSaveAll');
    const globalStatus = document.getElementById('bulkMeterGlobalStatus');
    const monthInput = document.getElementById('bill-month-select') || document.querySelector('input[type="month"]');
    const billingMonth = monthInput && monthInput.value ? monthInput.value : new Date().toISOString().slice(0, 7);

    const roomNumbers = Object.keys(bulkRoomStates);
    const roomsToSave = roomNumbers.filter(rNum => {
        const el = document.getElementById(`bulk-val-${rNum}`);
        return el && el.value.trim() !== '';
    });

    if (roomsToSave.length === 0) {
        globalStatus.style.display = 'block';
        globalStatus.innerHTML = '<span style="color:#f59e0b;">⚠️ Chưa có phòng nào nhập chỉ số điện để lưu!</span>';
        return;
    }

    btnSave.disabled = true;
    globalStatus.style.display = 'block';
    globalStatus.innerHTML = `<span style="color:#2563eb;">💾 Đang lưu dữ liệu & cập nhật số điện cho ${roomsToSave.length} phòng...</span>`;

    for (const rNum of roomsToSave) {
        const statusEl = document.getElementById(`bulk-status-${rNum}`);
        const meterValue = document.getElementById(`bulk-val-${rNum}`).value.trim();
        const parsedMeterVal = parseInt(meterValue, 10);
        const state = bulkRoomStates[rNum];

        const formData = new FormData();
        formData.append('billingMonth', billingMonth);
        formData.append('meterValue', meterValue);
        formData.append('source', 'web');
        if (bulkNewFiles[rNum]) {
            const compressedFile = await compressImage(bulkNewFiles[rNum], 1024, 0.75);
            formData.append('image', compressedFile);
        }

        try {
            const res = await fetch(`${API_BASE}/rooms/${encodeURIComponent(rNum)}/electric-meters`, {
                method: 'POST',
                body: formData
            });
            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                statusEl.innerHTML = `<span style="color:#ef4444;">❌ Lỗi lưu đồng hồ: ${errData.error || res.statusText}</span>`;
                continue;
            }

            // Tự động cập nhật luôn số điện mới vào hóa đơn phòng
            const existingBill = state.existingBill;
            const oldElecInput = document.getElementById(`old-${rNum}`);
            const elecFeeInput = document.getElementById(`elecFee-${rNum}`);
            const waterFeeInput = document.getElementById(`waterFee-${rNum}`);
            const internetInput = document.getElementById(`internet-${rNum}`);
            const washInput = document.getElementById(`wash-${rNum}`);
            const otherInput = document.getElementById(`other-${rNum}`);

            const billPayload = {
                roomNumber: rNum,
                billingMonth: billingMonth,
                oldElectricity: oldElecInput ? (parseInt(oldElecInput.value, 10) || 0) : (state.oldElectric || 0),
                newElectricity: parsedMeterVal,
                electricityFee: elecFeeInput ? (parseFloat(elecFeeInput.value) || 0) : (existingBill?.electricityFee ?? 3500),
                waterFee: waterFeeInput ? (parseFloat(waterFeeInput.value) || 0) : (existingBill?.waterFee ?? 15000),
                internetFee: internetInput ? (parseFloat(internetInput.value) || 0) : (existingBill?.internetFee ?? 100000),
                washingMachineFee: washInput ? (parseFloat(washInput.value) || 0) : (existingBill?.washingMachineFee ?? 50000),
                otherFee: otherInput ? (parseFloat(otherInput.value) || 0) : (existingBill?.otherFee ?? 0),
                roomPrice: existingBill?.roomPrice ?? state.roomPrice
            };

            const billRes = await fetch(`${API_BASE}/utility-bills`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(billPayload)
            });

            if (billRes.ok) {
                const newElecInput = document.getElementById(`new-${rNum}`);
                if (newElecInput) {
                    newElecInput.value = parsedMeterVal;
                    recalculateInlineRow(rNum, billPayload.roomPrice);
                }
                statusEl.innerHTML = '<span style="color:#10b981; font-weight:600;">✅ Đã lưu & cập nhật số điện vào phòng!</span>';
            } else {
                const errText = await billRes.text().catch(() => '');
                statusEl.innerHTML = `<span style="color:#f59e0b;">⚠️ Đã lưu đồng hồ, lỗi cập nhật hóa đơn: ${errText || billRes.statusText}</span>`;
            }
        } catch (err) {
            statusEl.innerHTML = `<span style="color:#ef4444;">❌ Lỗi kết nối: ${err.message}</span>`;
        }
    }

    btnSave.disabled = false;
    invalidateSwrCache([`utilityBoard_${billingMonth}`, `paymentRoomStatus_${billingMonth}`]);
    globalStatus.innerHTML = '<span style="color:#10b981; font-weight:600;">✅ Đã cập nhật xong! Đang tải lại bảng hóa đơn...</span>';

    setTimeout(() => {
        closeBulkMeterModal();
        if (typeof fetchUtilityBills === 'function') {
            fetchUtilityBills();
        } else {
            location.reload();
        }
    }, 1000);
}

function closeBulkMeterModal() {
    const modal = document.getElementById('bulkMeterReaderModal');
    if (modal) modal.style.display = 'none';
}
