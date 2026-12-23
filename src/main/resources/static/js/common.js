const API_BASE = '/api';

// --- GHI NHẬT KÝ HỆ THỐNG ---
function log(message, isError = false) {
    const logBox = document.getElementById('log-output');
    if (!logBox) return;
    const timestamp = new Date().toLocaleTimeString();
    const colorStyle = isError ? 'color: #f87171;' : 'color: #34d399;';
    logBox.innerHTML += `<div style="${colorStyle}">[${timestamp}] ${message}</div>`;
    logBox.scrollTop = logBox.scrollHeight;
}

// --- STALE-WHILE-REVALIDATE (sessionStorage) ---
const SWR_PREFIX = 'rr_swr_';

function readSwrCache(key) {
    try {
        const raw = sessionStorage.getItem(SWR_PREFIX + key);
        if (!raw) return null;
        return JSON.parse(raw);
    } catch {
        return null;
    }
}

function writeSwrCache(key, data) {
    try {
        sessionStorage.setItem(SWR_PREFIX + key, JSON.stringify({ ts: Date.now(), data }));
    } catch {
        // Bỏ qua nếu sessionStorage đầy hoặc bị tắt
    }
}

function invalidateSwrCache(prefixes) {
    try {
        const list = Array.isArray(prefixes) ? prefixes : [prefixes];
        for (let i = sessionStorage.length - 1; i >= 0; i--) {
            const k = sessionStorage.key(i);
            if (!k || !k.startsWith(SWR_PREFIX)) continue;
            const bare = k.slice(SWR_PREFIX.length);
            if (list.some(p => bare === p || bare.startsWith(p))) {
                sessionStorage.removeItem(k);
            }
        }
    } catch {
        // ignore
    }
}

/**
 * Stale-While-Revalidate:
 * 1. Nếu có cache trong sessionStorage -> render ngay (0ms).
 * 2. Nếu chưa có cache -> gọi onEmpty() (hiển thị Skeleton).
 * 3. Luôn fetch dữ liệu mới ngầm -> chỉ re-render nếu JSON thay đổi.
 */
async function swrFetch(cacheKey, fetcher, renderFn, onEmpty) {
    const cached = readSwrCache(cacheKey);
    let cachedStr = null;

    if (cached && cached.data !== undefined) {
        cachedStr = JSON.stringify(cached.data);
        renderFn(cached.data, true);
    } else if (typeof onEmpty === 'function') {
        onEmpty();
    }

    const freshData = await fetcher();
    const freshStr = JSON.stringify(freshData);
    writeSwrCache(cacheKey, freshData);

    if (freshStr !== cachedStr) {
        renderFn(freshData, false);
    }
    return freshData;
}

// --- SKELETON LOADING UI ---
function renderTableSkeleton(tbodyId, colCount, rowCount = 5) {
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    let html = '';
    for (let r = 0; r < rowCount; r++) {
        let cells = '';
        for (let c = 0; c < colCount; c++) {
            const w = c === 0 ? 55 : (c === colCount - 1 ? 65 : 78);
            cells += `<td><span class="skeleton-bar" style="width:${w}%;"></span></td>`;
        }
        html += `<tr class="skeleton-row">${cells}</tr>`;
    }
    tbody.innerHTML = html;
}

// --- OPTIMISTIC UI DELETE HELPER ---
async function optimisticRemoveRow(rowEl, requestFn, onSuccess, onError) {
    const parent = rowEl ? rowEl.parentNode : null;
    const nextSibling = rowEl ? rowEl.nextSibling : null;

    if (rowEl) {
        rowEl.classList.add('optimistic-removing');
        rowEl.style.display = 'none';
    }

    try {
        await requestFn();
        if (rowEl && rowEl.parentNode) rowEl.parentNode.removeChild(rowEl);
        if (typeof onSuccess === 'function') onSuccess();
    } catch (err) {
        // Rollback nếu API lỗi
        if (rowEl && parent) {
            rowEl.classList.remove('optimistic-removing');
            rowEl.style.display = '';
            if (!rowEl.parentNode) {
                parent.insertBefore(rowEl, nextSibling);
            }
        }
        if (typeof onError === 'function') onError(err);
        else log(err.message, true);
    }
}

// --- NÉN ẢNH PHÍA CLIENT TRƯỚC KHI UPLOAD (<canvas>) ---
async function compressImage(file, maxWidth = 1024, quality = 0.75) {
    if (!file || !file.type || !file.type.startsWith('image/')) return file;
    // Bỏ qua nếu ảnh đã rất nhỏ (< 120KB)
    if (file.size < 120 * 1024) return file;

    return new Promise((resolve) => {
        const img = new Image();
        const objectUrl = URL.createObjectURL(file);

        img.onload = () => {
            URL.revokeObjectURL(objectUrl);
            let { width, height } = img;
            if (width > maxWidth) {
                height = Math.round((height * maxWidth) / width);
                width = maxWidth;
            }

            const canvas = document.createElement('canvas');
            canvas.width = width;
            canvas.height = height;
            const ctx = canvas.getContext('2d');
            if (!ctx) {
                resolve(file);
                return;
            }
            ctx.drawImage(img, 0, 0, width, height);

            canvas.toBlob(
                (blob) => {
                    if (!blob || blob.size >= file.size) {
                        resolve(file);
                        return;
                    }
                    const baseName = (file.name || 'meter').replace(/\.[^.]+$/, '');
                    resolve(new File([blob], `${baseName}.jpg`, { type: 'image/jpeg' }));
                },
                'image/jpeg',
                quality
            );
        };

        img.onerror = () => {
            URL.revokeObjectURL(objectUrl);
            resolve(file);
        };

        img.src = objectUrl;
    });
}

function getOptimizedImageUrl(url, width = 100) {
    if (!url || !url.includes('/upload/')) return url;
    return url.replace('/upload/', `/upload/f_auto,q_auto,w_${width}/`);
}

// --- XỬ LÝ LỖI & FORM ---
function errorHandler(err) {
    let message = err.message || 'Đã xảy ra lỗi';
    if (message.includes('Duplicate')) {
        if (message.includes('username'))
            message = 'Tên đăng nhập đã tồn tại!';
        else if (message.includes('renter.cccd_number'))
            message = 'CCCD đã tồn tại!';
        else if (message.includes('renter.phone'))
            message = 'Số điện thoại đã tồn tại!';
        else if (message.includes('vehicle.plate_number'))
            message = 'Biển số xe đã tồn tại!';
        else
            message = 'Dữ liệu đã tồn tại!';
    }
    return message;
}

function showFormError(formId, message) {
    const errorBox = document.getElementById(`${formId}-error`);
    if (!errorBox) return;
    errorBox.textContent = message || '';
    errorBox.style.display = message ? 'block' : 'none';
}

function clearFormError(formId) {
    showFormError(formId, '');
}

async function apiFetch(url, options = {}) {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        ...(options.headers || {})
    };

    const res = await fetch(url, { ...options, headers });

    if (res.status === 401 || res.status === 403) {
        localStorage.removeItem('token');
        window.location.href = '/login.html';
        throw new Error('Phiên đăng nhập đã hết hạn, đang chuyển hướng...');
    }

    return res;
}

// --- HEADER, NAVIGATION & MOBILE MENU ---
function injectSharedHeaderAndNav() {
    const headerElement = document.querySelector('header');
    const navContainer = document.querySelector('.nav-container');
    const currentPath = window.location.pathname;

    const getActiveClass = (pagePattern) => {
        if (Array.isArray(pagePattern)) {
            return pagePattern.some(pattern => currentPath.includes(pattern)) ? 'active' : '';
        }
        return currentPath.includes(pagePattern) ? 'active' : '';
    };

    const isHomePage = currentPath === '/' || currentPath.endsWith('/') || currentPath.includes('index.html');

    if (headerElement) {
        headerElement.innerHTML = `
            <button class="menu-toggle" onclick="toggleMobileMenu()">
                <span class="bar"></span>
                <span class="bar"></span>
                <span class="bar"></span>
            </button>
            <div class="header-container">
                <h1>Room Rental Console</h1>
                <div style="display: flex; align-items: center; gap: 0.75rem;">
                    <span class="badge">Spring Boot Backend</span>
                    <a href="/api/auth/logout" class="btn" style="background: rgba(255,255,255,0.18); color: #fff; padding: 0.35rem 0.75rem; font-size: 0.8rem; text-decoration: none;">
                        Đăng xuất
                    </a>
                </div>
            </div>
        `;
    }

    if (navContainer) {
        navContainer.innerHTML = `
            <nav class="nav-tabs" id="nav-tabs">
                <a href="index.html" class="nav-link ${isHomePage ? 'active' : ''}">Phòng trọ</a>
                <a href="renters.html" class="nav-link ${getActiveClass('renters.html')}">Khách thuê</a>
                <a href="vehicles.html" class="nav-link ${getActiveClass('vehicles.html')}">Phương tiện</a>
                <a href="accounts.html" class="nav-link ${getActiveClass('accounts.html')}">Tài khoản</a>
                <a href="payments.html" class="nav-link ${getActiveClass(['payments.html', 'payment-rooms.html'])}">Thanh toán</a>
                <a href="utility-bills.html" class="nav-link ${getActiveClass('utility-bills.html')}">Hóa đơn</a>
            </nav>
        `;
    }
}

function toggleMobileMenu() {
    const menuToggle = document.querySelector('.menu-toggle');
    const navTabs = document.getElementById('nav-tabs');
    if (menuToggle && navTabs) {
        menuToggle.classList.toggle('active');
        navTabs.classList.toggle('show');
    }
}

// --- BỘ LỌC TÌM KIẾM THỜI GIAN THỰC ---
function filterTable(tbodyId) {
    const input = document.getElementById('search-input');
    if (!input) return;
    const filter = input.value.toLowerCase().trim();
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    const rows = tbody.getElementsByTagName('tr');

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];
        if (row.cells.length === 1 && row.cells[0].getAttribute('colspan')) continue;
        let matchFound = false;
        for (let j = 0; j < row.cells.length; j++) {
            if (row.cells[j].innerText.toLowerCase().includes(filter)) {
                matchFound = true;
                break;
            }
        }
        row.style.display = matchFound ? '' : 'none';
    }
}

function filterPaymentRooms() {
    const input = document.getElementById('search-input');
    if (!input) return;
    const filter = input.value.toLowerCase().trim();

    ['table-unpaid-body', 'table-paid-body'].forEach(tbodyId => {
        const tbody = document.getElementById(tbodyId);
        if (!tbody) return;
        const rows = tbody.getElementsByTagName('tr');
        for (let i = 0; i < rows.length; i++) {
            const row = rows[i];
            if (row.cells.length === 1 && row.cells[0].getAttribute('colspan')) continue;
            let matchFound = false;
            for (let j = 0; j < row.cells.length; j++) {
                if (row.cells[j].innerText.toLowerCase().includes(filter)) {
                    matchFound = true;
                    break;
                }
            }
            row.style.display = matchFound ? '' : 'none';
        }
    });
}

// Đóng Modal khi click ra vùng trống bên ngoài
window.addEventListener('click', (e) => {
    const modalClosers = [
        ['room-modal', 'closeRoomModal'],
        ['renter-modal', 'closeRenterModal'],
        ['vehicle-modal', 'closeVehicleModal'],
        ['account-modal', 'closeAccountModal'],
        ['editRoomModal', 'closeEditRoom'],
        ['editRenterModal', 'closeEditRenter'],
        ['editVehicleModal', 'closeEditVehicleModal'],
        ['room-bill-modal', 'closeRoomBillModal'],
        ['editAccountModal', 'closeEditAccount'],
        ['assignRoomModal', 'closeAssignRoomModal'],
        ['room-detail-modal', 'closeRoomDetailModal'],
        ['meter-photo-modal', 'closeMeterModal']
    ];
    for (const [id, fnName] of modalClosers) {
        const el = document.getElementById(id);
        if (el && e.target === el && typeof window[fnName] === 'function') {
            window[fnName]();
        }
    }
});

document.addEventListener('DOMContentLoaded', () => {
    injectSharedHeaderAndNav();
});
