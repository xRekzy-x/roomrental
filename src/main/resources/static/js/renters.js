let cachedRenters = [];

function openEditRenterModal(id){
    const modal = document.getElementById('editRenterModal');
    if (modal) {
        clearFormError('edit-form-renter');
        modal.style.display = 'flex';
    }

    const renter = cachedRenters.find(r => r.id === id);

    if(!renter) return;

    document.getElementById("editRenterId").value=id;

    document.getElementById("editFullName").value=renter.fullName;

    document.getElementById("editPhone").value=renter.phone;

    document.getElementById("editRoomNumber").value=renter.roomNumber;

    document.getElementById("editRenterModal")
            .classList.remove("hidden");
}

function closeEditRenter(){
    const modal = document.getElementById('editRenterModal');
    if (modal) {
        clearFormError('edit-form-renter');
        modal.style.display = 'none';
    }
}


function openRenterModal() {
    const modal = document.getElementById('renter-modal');
    if (modal) {
        clearFormError('form-renter');
        modal.style.display = 'flex';
    }
}
function closeRenterModal() {
    const modal = document.getElementById('renter-modal');
    if (modal) {
        clearFormError('form-renter');
        modal.style.display = 'none';
    }
}


function renderRentersTable(renters) {
    cachedRenters = renters;
    const tbody = document.getElementById('table-renters-body');
    if (!tbody) return;
    tbody.innerHTML = renters.map(renter => `
        <tr data-id="${renter.id}">
            <td data-label="ID" style="font-family: monospace;">${renter.id}</td>
            <td data-label="Tên khách" style="font-weight: 600;">${renter.fullName}</td>
            <td data-label="CCCD" style="font-family: monospace;">${renter.cccdNumber}</td>
            <td data-label="SĐT">${renter.phone || '-'}</td>
            <td data-label="Phòng" style="font-weight: bold; font-family: monospace;">${renter.roomNumber || '-'}</td>
            <td data-label="Thao tác">
                <button onclick="deleteRenter('${renter.id}')" class="btn btn-danger">Xoá</button>
                <button onclick="openEditRenterModal('${renter.id}')" class="btn btn-warning">Sửa</button>
            </td>
        </tr>
    `).join('');
}

async function fetchRenters() {
    try {
        await swrFetch(
            'renters',
            async () => {
                const res = await fetch(`${API_BASE}/renters`);
                if (!res.ok) throw new Error('Không thể tải danh sách khách thuê');
                return res.json();
            },
            (renters, fromCache) => {
                renderRentersTable(renters);
                if (!fromCache) log(`Đã tải thành công ${renters.length} khách thuê.`);
            },
            () => renderTableSkeleton('table-renters-body', 6, 6)
        );
    } catch (err) {
        log(err.message, true);
    }
}


async function createRenter(e) {
    e.preventDefault();
    clearFormError('form-renter');

    const roomNumber = document.getElementById('renterRoomNumber').value.trim();
    if (!roomNumber) {
        const message = 'Vui lòng nhập số phòng trước khi lưu khách thuê.';
        showFormError('form-renter', message);
        log(message, true);
        return;
    }

    const payload = {
        fullName: document.getElementById('renterName').value.trim(),
        cccdNumber: document.getElementById('renterCccd').value.trim(),
        phone: document.getElementById('renterPhone').value.trim() || null,
        dob: document.getElementById('renterDob').value || null,
        roomNumber: roomNumber
    };

    try {
        const res = await fetch(`${API_BASE}/renters`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        let errorMessage = 'Không thể thêm khách thuê mới';
        if (!res.ok) {
            try {
                const data = await res.text();
                if (data) errorMessage = data;
            } catch {
                // Ignore parse issue
            }
            throw new Error(errorMessage);
        }

        log('Thêm khách thuê thành công!');
        invalidateSwrCache(['renters', 'rooms', 'utilityBoard_']);
        document.getElementById('form-renter').reset();
        closeRenterModal();
        fetchRenters();
    } catch (err) {
        let message = errorHandler(err);
        showFormError('form-renter', message);
        log(message, true);
    }
}

async function deleteRenter(id) {
    if (!confirm(`Bạn có chắc chắn muốn xoá khách thuê ${id}?`)) return;
    const rowEl = document.querySelector(`#table-renters-body tr[data-id="${CSS.escape(id)}"]`);
    await optimisticRemoveRow(
        rowEl,
        async () => {
            const res = await fetch(`${API_BASE}/renters/${id}`, { method: 'DELETE' });
            if (!res.ok) throw new Error('Không thể xoá khách thuê. Kiểm tra xem tài khoản liên quan có chặn không.');
        },
        () => {
            cachedRenters = cachedRenters.filter(r => r.id !== id);
            invalidateSwrCache(['renters', 'rooms', 'utilityBoard_']);
            log(`Đã xoá khách thuê ID: ${id}`);
        },
        (err) => log(err.message, true)
    );
}

async function saveRenter() {
    clearFormError('edit-form-renter');
    const id = document.getElementById('editRenterId').value;
    const payload = {
        fullName: document.getElementById('editFullName').value.trim(),
        phone: document.getElementById('editPhone').value.trim() || null,
        roomNumber: document.getElementById('editRoomNumber').value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/renters/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Không thể cập nhật thông tin khách thuê');
        }

        log(`Cập nhật thành công thông tin khách thuê ${id}!`);
        invalidateSwrCache(['renters', 'rooms', 'utilityBoard_']);
        closeEditRenter();
        fetchRenters();
    } catch (err) {
        showFormError('edit-form-renter', err.message);
        log(err.message, true);
    }
}


document.addEventListener('DOMContentLoaded', () => {
    const formRenter = document.getElementById('form-renter');
    if (formRenter) formRenter.addEventListener('submit', createRenter);
    if (document.getElementById('table-renters-body')) fetchRenters();
});