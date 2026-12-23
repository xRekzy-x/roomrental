let cachedRooms = [];

function openRoomModal() {
    const modal = document.getElementById('room-modal');
    if (modal) {
        clearFormError('form-room');
        modal.style.display = 'flex';
    }
}
function closeRoomModal() {
    const modal = document.getElementById('room-modal');
    if (modal) {
        clearFormError('form-room');
        modal.style.display = 'none';
    }
}


function openEditRoomModal(roomNumber) {
    const modal = document.getElementById('editRoomModal');
    if (modal) {
        clearFormError('edit-form-room');
        modal.style.display = 'flex';
    }

    const room = cachedRooms.find(r => r.roomNumber === roomNumber);
    if (!room) {
        log('Không tìm thấy thông tin phòng cần chỉnh sửa', true);
        return;
    }

    document.getElementById("editRoomNumber").value = room.roomNumber;
    document.getElementById("editRoomArea").value = room.area || '';
    document.getElementById("editRoomPrice").value = room.price || '';
    document.getElementById("editRoomStatus").value = room.status || 'AVAILABLE';
}

function closeEditRoom(){
    const modal = document.getElementById('editRoomModal');
    if (modal) {
        clearFormError('edit-form-room');
        modal.style.display = 'none';
    }
}
async function saveRoom() {
    clearFormError('edit-form-room');
    const roomNumber = document.getElementById('editRoomNumber').value;
    const payload = {
        area: document.getElementById('editRoomArea').value ? parseFloat(document.getElementById('editRoomArea').value) : null,
        price: parseFloat(document.getElementById('editRoomPrice').value),
        status: document.getElementById('editRoomStatus').value
    };

    try {
        const res = await fetch(`${API_BASE}/rooms/${roomNumber}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Không thể cập nhật thông tin phòng');
        }

        log(`Cập nhật thành công thông tin phòng ${roomNumber}!`);
        invalidateSwrCache(['rooms', 'utilityBoard_', 'paymentRoomStatus_']);
        closeEditRoom();
        fetchRooms(); // Tải lại danh sách phòng
    } catch (err) {
        showFormError('edit-form-room', err.message);
        log(err.message, true);
    }
}


function renderRoomsTable(rooms) {
    cachedRooms = rooms;
    const tbody = document.getElementById('table-rooms-body');
    if (!tbody) return;
    tbody.innerHTML = rooms.map(room => {
        const statusClass = room.status.toLowerCase();
        return `
            <tr class="clickable-row" data-room="${room.roomNumber}">
                <td onclick="openRoomDetailModal('${room.roomNumber}')" data-label="Số phòng" style="font-family: monospace; font-weight: 600;">
                    Phòng ${room.roomNumber}
                </td>
                <td onclick="openRoomDetailModal('${room.roomNumber}')" data-label="Diện tích">${room.area || '-'} m²</td>
                <td onclick="openRoomDetailModal('${room.roomNumber}')" data-label="Giá tiền">${parseFloat(room.price).toLocaleString()} đ</td>
                <td onclick="openRoomDetailModal('${room.roomNumber}')" data-label="Trạng thái"><span class="status-tag ${statusClass}">${room.status}</span></td>
                <td data-label="Thao tác">
                    <button onclick="deleteRoom('${room.roomNumber}')" class="btn btn-danger">Xoá</button>
                    <button onclick="openEditRoomModal('${room.roomNumber}')" class="btn btn-warning">Sửa</button>
                </td>
            </tr>
        `;
    }).join('');
}

async function fetchRooms() {
    try {
        await swrFetch(
            'rooms',
            async () => {
                const res = await apiFetch(`${API_BASE}/rooms`);
                if (!res.ok) throw new Error('Không thể tải danh sách phòng');
                return res.json();
            },
            (rooms, fromCache) => {
                renderRoomsTable(rooms);
                if (!fromCache) log(`Đã tải thành công ${rooms.length} phòng.`);
            },
            () => renderTableSkeleton('table-rooms-body', 5, 6)
        );
    } catch (err) {
        log(err.message, true);
    }
}

async function createRoom(e) {
    e.preventDefault();
    clearFormError('form-room');

    const payload = {
        roomNumber: document.getElementById('roomNumber').value.trim(),
        area: document.getElementById('roomArea').value ? parseFloat(document.getElementById('roomArea').value) : null,
        price: parseFloat(document.getElementById('roomPrice').value),
        status: document.getElementById('roomStatus').value
    };
    console.log(`${API_BASE}/rooms`);
    try {
        const res = await fetch(`${API_BASE}/rooms`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const message = await res.text();
            throw new Error(message || 'Không thể tạo phòng mới');
        }
        log('Tạo phòng mới thành công!');
        invalidateSwrCache(['rooms', 'utilityBoard_', 'paymentRoomStatus_']);
        document.getElementById('form-room').reset();
        closeRoomModal();
        fetchRooms();
    } catch (err) {
        let message = errorHandler(err);
        showFormError('form-room', err.message);
        log(err.message, true);
    }
}

async function deleteRoom(roomNumber) {
    if (!confirm(`Bạn có muốn xoá phòng ${roomNumber}?`)) return;
    const rowEl = document.querySelector(`#table-rooms-body tr[data-room="${CSS.escape(roomNumber)}"]`);
    await optimisticRemoveRow(
        rowEl,
        async () => {
            const res = await fetch(`${API_BASE}/rooms/${roomNumber}`, { method: 'DELETE' });
            if (!res.ok) throw new Error('Không thể xoá phòng');
        },
        () => {
            cachedRooms = cachedRooms.filter(r => r.roomNumber !== roomNumber);
            invalidateSwrCache(['rooms', 'utilityBoard_', 'paymentRoomStatus_']);
            log(`Đã xoá phòng: ${roomNumber}`);
        },
        (err) => log(err.message, true)
    );
}

async function openRoomDetailModal(roomNumber) {
    const modal = document.getElementById('room-detail-modal');
    if (!modal) return;

    modal.style.display = 'flex';

    // Đặt trạng thái chờ tải dữ liệu
    document.getElementById('detail-room-number').textContent = roomNumber;
    document.getElementById('detail-room-area').textContent = '...';
    document.getElementById('detail-room-price').textContent = '...';
    document.getElementById('detail-room-status').innerHTML = '...';
    document.getElementById('detail-room-renters-count').textContent = '...';
    document.getElementById('detail-renters-tbody').innerHTML = '<tr><td colspan="3" style="text-align:center;">Đang tải...</td></tr>';
    document.getElementById('detail-vehicles-tbody').innerHTML = '<tr><td colspan="2" style="text-align:center;">Đang tải...</td></tr>';

    try {
        const res = await fetch(`${API_BASE}/rooms/${roomNumber}/details`);
        if (!res.ok) throw new Error('Không thể tải thông tin chi tiết phòng');
        const data = await res.json();

        // Nạp thông tin phòng
        document.getElementById('detail-room-area').textContent = data.area || '-';
        document.getElementById('detail-room-price').textContent = parseFloat(data.price).toLocaleString();
        
        const statusClass = data.status.toLowerCase();
        document.getElementById('detail-room-status').innerHTML = `<span class="status-tag ${statusClass}">${data.status}</span>`;
        document.getElementById('detail-room-renters-count').textContent = data.currentRenters || 0;

        // Nạp bảng khách thuê
        const rentersTbody = document.getElementById('detail-renters-tbody');
        rentersTbody.innerHTML = '';
        if (data.renters && data.renters.length > 0) {
            data.renters.forEach(r => {
                rentersTbody.innerHTML += `
                    <tr>
                        <td>${r.fullName}</td>
                        <td style="font-family: monospace;">${r.cccd}</td>
                        <td>${r.phone}</td>
                    </tr>
                `;
            });
        } else {
            rentersTbody.innerHTML = '<tr><td colspan="3" style="text-align:center; color: var(--text-muted);">Không có thành viên nào.</td></tr>';
        }

        // Nạp bảng phương tiện
        const vehiclesTbody = document.getElementById('detail-vehicles-tbody');
        vehiclesTbody.innerHTML = '';
        if (data.vehicles && data.vehicles.length > 0) {
            data.vehicles.forEach(v => {
                vehiclesTbody.innerHTML += `
                    <tr>
                        <td style="font-family: monospace; font-weight: 600;">${v.plateNumber}</td>
                        <td>${v.vehicleType}</td>
                    </tr>
                `;
            });
        } else {
            vehiclesTbody.innerHTML = '<tr><td colspan="2" style="text-align:center; color: var(--text-muted);">Không có phương tiện nào.</td></tr>';
        }
        const metersTbody = document.getElementById('detail-meters-tbody');
        if (metersTbody) {
            metersTbody.innerHTML = '<tr><td colspan="3" style="text-align:center;">Đang tải...</td></tr>';
            const meterRes = await fetch(`${API_BASE}/rooms/${roomNumber}/electric-meters`);
            if (meterRes.ok) {
                const meters = await meterRes.json();
                metersTbody.innerHTML = '';
                if (meters.length > 0) {
                    meters.forEach(m => {
                        metersTbody.innerHTML += `
                            <tr>
                                <td style="font-family: monospace; font-weight: 600;">${m.billingMonth}</td>
                                <td style="font-family: monospace;">${m.meterValue}</td>
                                <td>
                                    <a href="${m.imageUrl}" target="_blank" class="btn btn-secondary" style="font-size: 0.75rem; padding: 2px 8px;">Xem ảnh</a>
                                </td>
                            </tr>
                        `;
                    });
                } else {
                    metersTbody.innerHTML = '<tr><td colspan="3" style="text-align:center; color: var(--text-muted);">Chưa có ảnh đồng hồ nào.</td></tr>';
                }
            }
        }
    } catch (err) {
        log(err.message, true);
    }
}

function closeRoomDetailModal() {
    const modal = document.getElementById('room-detail-modal');
    if (modal) {
        modal.style.display = 'none';
    }
}


document.addEventListener('DOMContentLoaded', () => {
    const formRoom = document.getElementById('form-room');
    if (formRoom) formRoom.addEventListener('submit', createRoom);
    if (document.getElementById('table-rooms-body')) fetchRooms();
});