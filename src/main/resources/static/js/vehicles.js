let cachedVehicles = [];

function openVehicleModal() {
    const modal = document.getElementById('vehicle-modal');
    if (modal) {
        clearFormError('form-vehicle');
        modal.style.display = 'flex';
    }
}
function closeVehicleModal() {
    const modal = document.getElementById('vehicle-modal');
    if (modal) {
        clearFormError('form-vehicle');
        modal.style.display = 'none';
    }
}

function openEditVehicleModal(id) {
    const modal = document.getElementById('editVehicleModal');
    if (modal) {
        clearFormError('edit-form-vehicle');
        modal.style.display = 'flex';
    }

    try {
        const vehicle = cachedVehicles.find(v => v.id === id);

        if (!vehicle) {
            log('Không tìm thấy thông tin phương tiện cần chỉnh sửa', true);
            return;
        }

        document.getElementById('editVehicleId').value = vehicle.id;
        document.getElementById('editPlateNumber').value = vehicle.plateNumber || '';
        document.getElementById('editVehicleType').value = vehicle.vehicleType || '';
        document.getElementById('editVehicleRoomNumber').value = vehicle.roomNumber || (vehicle.room ? vehicle.room.roomNumber : '');
    } catch (err) {
        log(err.message, true);
    }
}

function closeEditVehicleModal() {
    const modal = document.getElementById('editVehicleModal');
    if (modal) {
        clearFormError('edit-form-vehicle');
        modal.style.display = 'none';
    }
}


function renderVehiclesTable(vehicles) {
    cachedVehicles = vehicles;
    const tbody = document.getElementById('table-vehicles-body');
    if (!tbody) return;
    tbody.innerHTML = vehicles.map(v => {
        const roomNum = v.roomNumber || (v.room ? v.room.roomNumber : '-');
        return `
            <tr data-id="${v.id}">
                <td data-label="ID" style="font-family: monospace;">${v.id}</td>
                <td data-label="Biển số" style="font-weight: 600;">${v.plateNumber}</td>
                <td data-label="Loại xe">${v.vehicleType || '-'}</td>
                <td data-label="Số phòng" style="font-weight: bold; font-family: monospace;">${roomNum}</td>
                <td data-label="Thao tác">
                    <button onclick="deleteVehicle('${v.id}')" class="btn btn-danger">Xoá</button>
                    <button onclick="openEditVehicleModal('${v.id}')" class="btn btn-warning">Sửa</button>
                </td>
            </tr>
        `;
    }).join('');
}

async function fetchVehicles() {
    try {
        await swrFetch(
            'vehicles',
            async () => {
                const res = await fetch(`${API_BASE}/vehicles`);
                if (!res.ok) throw new Error('Không thể tải danh sách phương tiện');
                return res.json();
            },
            (vehicles, fromCache) => {
                renderVehiclesTable(vehicles);
                if (!fromCache) log(`Đã tải thành công ${vehicles.length} phương tiện.`);
            },
            () => renderTableSkeleton('table-vehicles-body', 5, 6)
        );
    } catch (err) {
        log(err.message, true);
    }
}

async function createVehicle(e) {
    e.preventDefault();
    clearFormError('form-vehicle');

    const roomNumber = document.getElementById('vehicleRoomNumber').value.trim();
    if (!roomNumber) {
        const message = 'Vui lòng nhập số phòng trước khi đăng ký phương tiện.';
        showFormError('form-vehicle', message);
        log(message, true);
        return;
    }

    const payload = {
        plateNumber: document.getElementById('plateNumber').value.trim(),
        vehicleType: document.getElementById('vehicleType').value.trim() || null,
        roomNumber: document.getElementById('vehicleRoomNumber').value.trim()
    };

    try {
        const res = await fetch(`${API_BASE}/vehicles`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        let errorMessage = 'Không thể đăng ký phương tiện';
        if (!res.ok) {
            try {
                const data = await res.text(); // Nhận thông tin chi tiết (ví dụ: "Phòng trọ mang số X không tồn tại!")
                if (data) errorMessage = data;
            } catch {}
            throw new Error(errorMessage);
        }

        log('Đăng ký phương tiện thành công!');
        invalidateSwrCache(['vehicles', 'rooms']);
        document.getElementById('form-vehicle').reset();
        closeVehicleModal();
        fetchVehicles();
    } catch (err) {
        let message = errorHandler(err);
        showFormError('form-vehicle', message);
        log(message, true);
    }
}

async function saveVehicle() {
    clearFormError('edit-form-vehicle');
    const id = document.getElementById('editVehicleId').value;
    const payload = {
        plateNumber: document.getElementById('editPlateNumber').value.trim(),
        vehicleType: document.getElementById('editVehicleType').value.trim() || null,
        roomNumber: document.getElementById('editVehicleRoomNumber').value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/vehicles/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Không thể cập nhật thông tin phương tiện');
        }

        log(`Cập nhật thành công thông tin phương tiện ${id}!`);
        invalidateSwrCache(['vehicles', 'rooms']);
        closeEditVehicleModal();
        fetchVehicles();
    } catch (err) {
        showFormError('edit-form-vehicle', err.message);
        log(err.message, true);
    }
}

async function deleteVehicle(id) {
    if (!confirm(`Xoá phương tiện ${id}?`)) return;
    const rowEl = document.querySelector(`#table-vehicles-body tr[data-id="${CSS.escape(id)}"]`);
    await optimisticRemoveRow(
        rowEl,
        async () => {
            const res = await fetch(`${API_BASE}/vehicles/${id}`, { method: 'DELETE' });
            if (!res.ok) throw new Error('Không thể xoá phương tiện');
        },
        () => {
            cachedVehicles = cachedVehicles.filter(v => v.id !== id);
            invalidateSwrCache(['vehicles', 'rooms']);
            log(`Đã xoá phương tiện ID: ${id}`);
        },
        (err) => log(err.message, true)
    );
}


document.addEventListener('DOMContentLoaded', () => {
    const formVehicle = document.getElementById('form-vehicle');
    if (formVehicle) formVehicle.addEventListener('submit', createVehicle);
    if (document.getElementById('table-vehicles-body')) fetchVehicles();
});