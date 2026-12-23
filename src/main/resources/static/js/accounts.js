let cachedAccounts = [];

function openAccountModal() {
    const modal = document.getElementById('account-modal');
    if (modal) {
        clearFormError('form-account');
        modal.style.display = 'flex';
    }
}
function closeAccountModal() {
    const modal = document.getElementById('account-modal');
    if (modal) {
        clearFormError('form-account');
        modal.style.display = 'none';
    }
}

function closeEditAccount() {
    const modal = document.getElementById('editAccountModal');
    if (modal) {
        clearFormError('edit-form-account');
        modal.style.display = 'none';
    }
}

function renderAccountsTable(accounts) {
    cachedAccounts = accounts;
    const tbody = document.getElementById('table-accounts-body');
    if (!tbody) return;
    tbody.innerHTML = accounts.map(acc => {
        const roomNum = acc.roomNumber || (acc.room ? acc.room.roomNumber : '-');
        return `
            <tr data-id="${acc.id}">
                <td style="font-family: monospace;">${acc.id}</td>
                <td style="font-weight: 600;">${acc.username}</td>
                <td><span class="status-tag" style="background-color: #e0f2fe; color: #0369a1;">${acc.role}</span></td>
                <td style="font-weight: bold; font-family: monospace;">${roomNum}</td>
                <td>
                    <button onclick="deleteAccount(${acc.id})" class="btn btn-danger">Xoá</button>
                    <button onclick="openEditAccountModal('${acc.id}')" class="btn btn-warning">Sửa</button>
                </td>
            </tr>
        `;
    }).join('');
}

async function fetchAccounts() {
    try {
        await swrFetch(
            'accounts',
            async () => {
                const res = await fetch(`${API_BASE}/accounts`);
                if (!res.ok) throw new Error('Không thể tải danh sách tài khoản');
                return res.json();
            },
            (accounts, fromCache) => {
                renderAccountsTable(accounts);
                if (!fromCache) log(`Đã tải thành công ${accounts.length} tài khoản.`);
            },
            () => renderTableSkeleton('table-accounts-body', 5, 5)
        );
    } catch (err) {
        log(err.message, true);
    }
}

async function createAccount(e) {
    e.preventDefault();
    clearFormError('form-account');

    const payload = {
        username: document.getElementById('username').value.trim(),
        password: document.getElementById('password').value,
        role: document.getElementById('role').value,
        roomNumber: document.getElementById('accountRoomNumber').value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/accounts`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const message = await res.text();
            throw new Error(message || 'Không thể tạo tài khoản');
        }
        log('Tạo tài khoản thành công!');
        invalidateSwrCache('accounts');
        document.getElementById('form-account').reset();
        closeAccountModal();
        fetchAccounts();
    } catch (err) {
        let message = errorHandler(err);
        showFormError('form-account', message);
        log(message, true);
    }
}

function openEditAccountModal(id) {
    const modal = document.getElementById('editAccountModal');
    if (modal) {
        clearFormError('edit-form-account');
        modal.style.display = 'flex';
    }
    try {
        const acc = cachedAccounts.find(item => String(item.id) === String(id));
        if (!acc) return;

        document.getElementById('editAccountId').value = acc.id;
        document.getElementById('editUsername').value = acc.username || '';
        document.getElementById('editPassword').value = '';
        document.getElementById('editRole').value = acc.role || 'RENTER';
        document.getElementById('editAccountRoomNumber').value = acc.roomNumber || (acc.room ? acc.room.roomNumber : '');
    } catch (err) {
        log(err.message, true);
    }
}

async function saveAccount() {
    clearFormError('edit-form-account');
    const id = document.getElementById('editAccountId').value;
    const payload = {
        username: document.getElementById('editUsername').value.trim(),
        password: document.getElementById('editPassword').value.trim() || null,
        role: document.getElementById('editRole').value,
        roomNumber: document.getElementById('editAccountRoomNumber').value.trim() || null
    };

    try {
        const res = await fetch(`${API_BASE}/accounts/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            const errorText = await res.text();
            throw new Error(errorText || 'Không thể cập nhật thông tin tài khoản');
        }
        log(`Cập nhật thành công tài khoản ID: ${id}!`);
        invalidateSwrCache('accounts');
        closeEditAccount();
        fetchAccounts();
    } catch (err) {
        showFormError('edit-form-account', err.message);
        log(err.message, true);
    }
}
async function deleteAccount(id) {
    if (!confirm(`Xoá tài khoản ID ${id}?`)) return;
    const rowEl = document.querySelector(`#table-accounts-body tr[data-id="${id}"]`);
    await optimisticRemoveRow(
        rowEl,
        async () => {
            const res = await fetch(`${API_BASE}/accounts/${id}`, { method: 'DELETE' });
            if (!res.ok) throw new Error('Không thể xoá tài khoản');
        },
        () => {
            cachedAccounts = cachedAccounts.filter(a => String(a.id) !== String(id));
            invalidateSwrCache('accounts');
            log(`Đã xoá tài khoản ID: ${id}`);
        },
        (err) => log(err.message, true)
    );
}



document.addEventListener('DOMContentLoaded', () => {
    const formAccount = document.getElementById('form-account');
    if (formAccount) formAccount.addEventListener('submit', createAccount);
    if (document.getElementById('table-accounts-body')) fetchAccounts();
});