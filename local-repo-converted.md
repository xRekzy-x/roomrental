Complete Directory Structure:

└── ./
    └── src
        ├── main
        │   ├── java
        │   │   └── com
        │   │       └── hung
        │   │           └── roomrental
        │   │               ├── config
        │   │               │   ├── CloudinaryConfig.java ✓
        │   │               │   └── SecurityConfig.java ✓
        │   │               ├── controller
        │   │               │   ├── accountController.java ✓
        │   │               │   ├── ElectricMeterController.java ✓
        │   │               │   ├── pingController.java ✓
        │   │               │   ├── renterController.java ✓
        │   │               │   ├── roomController.java ✓
        │   │               │   ├── sepayWebhookController.java ✓
        │   │               │   ├── syncController.java ✓
        │   │               │   ├── utilityBillController.java ✓
        │   │               │   └── vehicleController.java ✓
        │   │               ├── dto
        │   │               │   ├── sepayWebhookRequest.java ✓
        │   │               │   └── SyncPushRequest.java ✓
        │   │               ├── entity
        │   │               │   ├── account.java ✓
        │   │               │   ├── ElectricMeterReading.java ✓
        │   │               │   ├── payment.java ✓
        │   │               │   ├── renter.java ✓
        │   │               │   ├── role.java ✓
        │   │               │   ├── room.java ✓
        │   │               │   ├── roomStatus.java ✓
        │   │               │   ├── utilityBill.java ✓
        │   │               │   └── vehicle.java ✓
        │   │               ├── repository
        │   │               │   ├── accountRepository.java ✓
        │   │               │   ├── ElectricMeterReadingRepository.java ✓
        │   │               │   ├── paymentRepository.java ✓
        │   │               │   ├── renterRepository.java ✓
        │   │               │   ├── RoomRepository.java ✓
        │   │               │   ├── utilityBillRepository.java ✓
        │   │               │   └── vehicleRepository.java ✓
        │   │               ├── service
        │   │               │   ├── ElectricMeterService.java ✓
        │   │               │   └── RoomSequenceService.java ✓
        │   │               └── RoomrentalApplication.java ✓
        │   └── resources
        │       ├── db
        │       │   └── migration
        │       │       ├── V1__init_schema.sql ✓
        │       │       ├── V2__insert_sample_data.sql ✓
        │       │       ├── V3__create_payment_table.sql ✓
        │       │       ├── V4__add_content_to_payment.sql ✓
        │       │       ├── V5__create_electric_meter_readings.sql ✓
        │       │       └── V6__add_performance_indexes.sql ✓
        │       └── static
        │           ├── css
        │           │   └── style.css ✓
        │           ├── js
        │           │   └── app.js ✓
        │           ├── accounts.html ✓
        │           ├── index.html ✓
        │           ├── login.html ✓
        │           ├── nav.html ✓
        │           ├── payment-rooms.html ✓
        │           ├── payments.html ✓
        │           ├── renters.html ✓
        │           ├── utility-bills.html ✓
        │           └── vehicles.html ✓
        └── test
            └── java
                └── com
                    └── hung
                        └── roomrental
                            └── RoomrentalApplicationTests.java ✓



--- src/test/java/com/hung/roomrental/RoomrentalApplicationTests.java ---

package com.hung.roomrental;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RoomrentalApplicationTests {

	@Test
	void contextLoads() {
	}

}


--- src/main/resources/static/accounts.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Tài khoản</title>
    <link rel="stylesheet" href="/css/style.css?v=3">
    <script src="/js/app.js?v=6"></script>
</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <div class="search-box-container">
                    <input type="text" id="search-input" placeholder="Tìm tên đăng nhập..." oninput="filterTable('table-accounts-body')" class="search-input">
                </div>
                <h2>Danh sách tài khoản</h2>
                <div style="display: flex; gap: 0.5rem;">
                    <button onclick="openAccountModal()" class="btn btn-primary" style="width: auto; padding: 0.5rem 1rem;">Thêm tài khoản</button>
                    <button onclick="fetchAccounts()" class="btn btn-secondary">Làm mới</button>
                </div>
            </div>
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Username</th>
                            <th>Vai trò</th>
                            <th>Số phòng</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody id="table-accounts-body">
                        <!-- JS load data -->
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Modal Thêm Tài khoản -->
        <div id="account-modal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeAccountModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Thêm tài khoản</h2>
                <form id="form-account">
                    <div class="form-group">
                        <label>Tên đăng nhập *</label>
                        <input type="text" id="username" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Mật khẩu *</label>
                        <input type="password" id="password" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Vai trò *</label>
                        <select id="role" class="form-control">
                            <option value="RENTER">Khách thuê (RENTER)</option>
                            <option value="ADMIN">Quản trị viên (ADMIN)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Số phòng</label>
                        <input type="text" id="accountRoomNumber" class="form-control" placeholder="Bỏ trống nếu là ADMIN (VD: 101)">
                    </div>
                    <div id="form-account-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu tài khoản</button>
                </form>
            </div>
        </div>

        <!-- Modal Sửa Tài khoản -->
        <div id="editAccountModal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeEditAccount()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Chỉnh sửa tài khoản</h2>
                <form id="edit-form-account" onsubmit="event.preventDefault(); saveAccount();">
                    <input type="hidden" id="editAccountId">
                    <div class="form-group">
                        <label>Tên đăng nhập *</label>
                        <input type="text" id="editUsername" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Mật khẩu mới (Bỏ trống nếu giữ nguyên)</label>
                        <input type="password" id="editPassword" class="form-control" placeholder="Nhập mật khẩu mới nếu muốn đổi">
                    </div>
                    <div class="form-group">
                        <label>Vai trò *</label>
                        <select id="editRole" class="form-control">
                            <option value="RENTER">Khách thuê (RENTER)</option>
                            <option value="ADMIN">Quản trị viên (ADMIN)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Số phòng</label>
                        <input type="text" id="editAccountRoomNumber" class="form-control" placeholder="Bỏ trống nếu là ADMIN (VD: 101)">
                    </div>
                    <div id="edit-form-account-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu thay đổi</button>
                </form>
            </div>
        </div>
    </main>

    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/index.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Quản lý phòng</title>
    <link rel="stylesheet" href="/css/style.css?v=4">
    <script src="/js/app.js?v=5"></script>

</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <!-- Card Danh sách phòng hiển thị rộng 100% -->
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <div class="search-box-container">
                        <input type="text" id="search-input" placeholder="Tìm số phòng, giá..." oninput="filterTable('table-rooms-body')" class="search-input">
                    </div>
                <h2>Danh sách phòng</h2>
                <div style="display: flex; gap: 0.5rem;">
                    <!-- Nút bấm mở Form thêm phòng -->
                    <button onclick="openRoomModal()" class="btn btn-primary" style="width: auto; padding: 0.5rem 1rem;">Thêm phòng mới</button>
                    <button onclick="fetchRooms()" class="btn btn-secondary">Làm mới</button>
                </div>
            </div>
            <div class="table-wrapper">
                <table class="responsive-table">
                    <thead>
                        <tr>
                            <th>Số phòng</th>
                            <th>Diện tích</th>
                            <th>Giá tiền</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody id="table-rooms-body">
                        <!-- JS load data -->
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) chứa Form thêm phòng -->
        <div id="room-modal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeRoomModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Thêm phòng mới</h2>
                <form id="form-room">
                    <div class="form-group">
                        <label>Số phòng *</label>
                        <input type="text" id="roomNumber" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Diện tích (m²)</label>
                        <input type="number" step="0.1" id="roomArea" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Giá phòng (VNĐ) *</label>
                        <input type="number" id="roomPrice" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Trạng thái</label>
                        <select id="roomStatus" class="form-control">
                            <option value="AVAILABLE">Trống (AVAILABLE)</option>
                            <option value="OCCUPIED">Đã thuê (OCCUPIED)</option>
                            <option value="MAINTENANCE">Bảo trì (MAINTENANCE)</option>
                        </select>
                    </div>
                    <div id="form-room-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu phòng</button>
                </form>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) chứa Form sửa phòng -->
        <div id="editRoomModal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeEditRoom()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Chỉnh sửa phòng</h2>
                <form id="edit-form-room" onsubmit="event.preventDefault(); saveRoom();">
                    <div class="form-group">
                        <label>Số phòng</label>
                        <input type="text" id="editRoomNumber" readonly class="form-control" style="background-color: #f3f4f6; cursor: not-allowed;">
                    </div>
                    <div class="form-group">
                        <label>Diện tích (m²)</label>
                        <input type="number" step="0.1" id="editRoomArea" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Giá phòng (VNĐ) *</label>
                        <input type="number" id="editRoomPrice" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Trạng thái</label>
                        <select id="editRoomStatus" class="form-control">
                            <option value="AVAILABLE">Trống (AVAILABLE)</option>
                            <option value="OCCUPIED">Đã thuê (OCCUPIED)</option>
                            <option value="MAINTENANCE">Bảo trì (MAINTENANCE)</option>
                        </select>
                    </div>
                    <div id="edit-form-room-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu thay đổi</button>
                </form>
            </div>
        </div>
       <!-- Hộp thoại nổi (Modal) xem chi tiết phòng -->
        <div id="room-detail-modal" class="modal">
            <div class="modal-content" style="max-width: 600px;">
                <span class="close-btn" onclick="closeRoomDetailModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem; color: var(--primary);">
                    Chi tiết phòng <span id="detail-room-number"></span>
                </h2>

                <div style="background-color: #f8fafc; border: 1px solid var(--border-color); border-radius: 8px; padding: 1rem; margin-bottom: 1.25rem;">
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; font-size: 0.9rem;">
                        <div><strong>Diện tích:</strong> <span id="detail-room-area">-</span> m²</div>
                        <div><strong>Giá thuê:</strong> <span id="detail-room-price">-</span> đ</div>
                        <div><strong>Trạng thái:</strong> <span id="detail-room-status">-</span></div>
                        <div><strong>Số lượng khách hiện tại:</strong> <span id="detail-room-renters-count">0</span></div>
                    </div>
                </div>

                <h3 style="font-size: 0.95rem; font-weight: 700; margin-bottom: 0.5rem; color: var(--text-main);">
                    Thành viên trong phòng
                </h3>
                <div class="table-wrapper" style="margin-bottom: 1rem; max-height: 150px; overflow-y: auto;">
                    <table>
                        <thead>
                            <tr>
                                <th>Họ và tên</th>
                                <th>CCCD</th>
                                <th>SĐT</th>
                            </tr>
                        </thead>
                        <tbody id="detail-renters-tbody">
                            <!-- JS load dữ liệu -->
                        </tbody>
                    </table>
                </div>

                <h3 style="font-size: 0.95rem; font-weight: 700; margin-bottom: 0.5rem; color: var(--text-main);">
                    Danh sách phương tiện
                </h3>
                <div class="table-wrapper" style="max-height: 150px; overflow-y: auto;">
                    <table>
                        <thead>
                            <tr>
                                <th>Biển số xe</th>
                                <th>Loại xe</th>
                            </tr>
                        </thead>
                        <tbody id="detail-vehicles-tbody">
                            <!-- JS load dữ liệu -->
                        </tbody>
                    </table>
                </div>
                <h3 style="font-size: 0.95rem; font-weight: 700; margin: 1rem 0 0.5rem 0; color: var(--text-main);">
                    Lịch sử ảnh đồng hồ điện
                </h3>
                <div class="table-wrapper" style="max-height: 180px; overflow-y: auto;">
                    <table>
                        <thead>
                            <tr>
                                <th>Kỳ tháng</th>
                                <th>Chỉ số (kWh)</th>
                                <th>Ảnh chụp</th>
                            </tr>
                        </thead>
                        <tbody id="detail-meters-tbody">
                            <!-- JS load dữ liệu -->
                        </tbody>
                    </table>
                </div>
                <div style="margin-top: 1.25rem; text-align: right;">
                    <button class="btn btn-secondary" onclick="closeRoomDetailModal()" style="width: auto;">Đóng</button>
                </div>
            </div>
        </div>
    </main>



    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động kiểm thử...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/login.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Đăng nhập</title>
    <link rel="stylesheet" href="/css/style.css">
    <style>
        .password-wrapper {
            position: relative;
            display: flex;
            align-items: center;
        }
        .password-wrapper input {
            padding-right: 2.5rem;
        }
        .toggle-password-btn {
            position: absolute;
            right: 0.65rem;
            background: transparent;
            border: none;
            cursor: pointer;
            color: var(--text-muted);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 0.25rem;
            border-radius: 4px;
            transition: color 0.15s ease;
        }
        .toggle-password-btn:hover {
            color: var(--primary);
        }
    </style>
</head>
<body style="justify-content: center; align-items: center; background: #f1f5f9;">

    <div class="card" style="width: 100%; max-width: 400px; height: auto; padding: 2rem;">
        <h2 style="text-align: center; color: var(--primary); margin-bottom: 0.5rem;">Room Rental Console</h2>
        <p style="text-align: center; font-size: 0.85rem; color: var(--text-muted); margin-bottom: 1.5rem;">
            Đăng nhập để quản lý hệ thống nhà trọ
        </p>

        <div id="login-alert" class="form-error" style="display: none;"></div>

        <form method="POST" action="/api/auth/login">
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" required autofocus class="form-control" placeholder="Nhập username...">
            </div>
            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <div class="password-wrapper">
                    <input type="password" id="password" name="password" required class="form-control" placeholder="Nhập mật khẩu...">
                    <button type="button" id="togglePassword" class="toggle-password-btn" aria-label="Hiện/ẩn mật khẩu" title="Hiện mật khẩu">
                        <svg id="eyeIcon" xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                            <circle cx="12" cy="12" r="3"></circle>
                        </svg>
                    </button>
                </div>
            </div>
            <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Đăng nhập</button>
        </form>
    </div>

    <script>
        const params = new URLSearchParams(window.location.search);
        const alertBox = document.getElementById('login-alert');
        if (params.has('error')) {
            alertBox.textContent = 'Sai tên đăng nhập hoặc mật khẩu (hoặc tài khoản không có quyền Quản trị)!';
            alertBox.style.display = 'block';
        } else if (params.has('logout')) {
            alertBox.style.backgroundColor = 'var(--success-bg)';
            alertBox.style.borderColor = 'var(--success)';
            alertBox.style.color = 'var(--success)';
            alertBox.textContent = 'Đã đăng xuất thành công.';
            alertBox.style.display = 'block';
        }

        const toggleBtn = document.getElementById('togglePassword');
        const passwordInput = document.getElementById('password');
        const eyeIcon = document.getElementById('eyeIcon');

        toggleBtn.addEventListener('click', () => {
            const isHidden = passwordInput.type === 'password';
            passwordInput.type = isHidden ? 'text' : 'password';
            toggleBtn.title = isHidden ? 'Ẩn mật khẩu' : 'Hiện mật khẩu';
            eyeIcon.innerHTML = isHidden
                ? `<path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path><line x1="1" y1="1" x2="23" y2="23"></line>`
                : `<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path><circle cx="12" cy="12" r="3"></circle>`;
        });
    </script>
</body>
</html>

--- src/main/resources/static/nav.html ---

<div class="nav-container">
        <!-- Nút 3 gạch cho Mobile -->
        <button class="menu-toggle" onclick="toggleMobileMenu()">
            <span class="bar"></span>
            <span class="bar"></span>
            <span class="bar"></span>
        </button>

        <nav class="nav-tabs" id="nav-tabs">
            <a href="index.html" class="nav-link">Phòng trọ</a>
            <a href="renters.html" class="nav-link">Khách thuê</a>
            <a href="vehicles.html" class="nav-link">Phương tiện</a>
            <a href="accounts.html" class="nav-link">Tài khoản</a>
            <a href="payments.html" class="nav-link active">Thanh toán</a>
        </nav>
    </div>

--- src/main/resources/static/payment-rooms.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Trạng thái đóng tiền phòng</title>
    <link rel="stylesheet" href="/css/style.css">
    <script src="/js/app.js?v=4"></script>
</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <!-- Bộ lọc tháng -->
        <div class="card" style="width: 100%; margin-bottom: 1.5rem;">
            <div class="card-header-flex" style="margin-bottom: 0;">
                <h2>Trạng thái thanh toán theo kỳ</h2>
                <div style="display: flex; gap: 0.5rem; align-items: center;">
                    <div class="search-box-container">
                        <input type="text" id="search-input" placeholder="Tìm số phòng..." oninput="filterPaymentRooms()" class="search-input">
                    </div>
                    <label for="billing-month-input" style="font-weight: 600; font-size: 0.9rem;">Tháng thanh toán:</label>
                    <input type="month" id="billing-month-input" class="form-control" style="width: auto;" onchange="fetchPaymentRoomsStatus()">
                </div>
            </div>
        </div>

        <div style="width: 100%;" class="grid-layout">
            <!-- Cột Chưa đóng tiền -->
            <div class="card">
                <h2 class="card-title" style="color: var(--danger); border-bottom: 2px solid var(--danger-bg); padding-bottom: 0.5rem; margin-bottom: 1rem;">
                    Chưa đóng (<span id="unpaid-count">0</span>)
                </h2>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Số phòng</th>
                                <th>Giá phòng</th>
                                <th>Đã đóng</th>
                                <th style="text-align: center;">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="table-unpaid-body">
                            <!-- JS load dữ liệu -->
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Cột Đã đóng tiền -->
            <div class="card">
                <div style="display:flex; gap:1rem;">

                    <h2 class="card-title"
                        style="flex:1; color:var(--success); border-bottom:2px solid var(--success-bg);">
                        Đã đóng hoàn tất (<span id="paid-count">0</span>)
                    </h2>

                    <h2 class="card-title"
                        style="flex:1; color:var(--warning); border-bottom:2px solid var(--warning-bg);">
                        Đóng chưa đủ (<span id="partial-paid-count">0</span>)
                    </h2>

                </div>



                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Số phòng</th>
                                <th>Giá phòng</th>
                                <th>Đã đóng</th>
                                <th style="text-align: center;">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody id="table-paid-body">
                            <!-- JS load dữ liệu -->
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div style="margin-top: 1.5rem;">
            <a href="payments.html" class="btn btn-secondary" style="display: inline-block; width: auto;">Quay lại lịch sử thanh toán</a>
        </div>
    </main>

    <!-- HỘP THOẠI NỔI (MODAL) CHI TIẾT HÓA ĐƠN VÀ LỊCH SỬ CHUYỂN KHỎAN PHÒNG -->
    <div id="room-bill-modal" class="modal">
        <div class="modal-content" style="max-width: 650px;">
            <span class="close-btn" onclick="closeRoomBillModal()">&times;</span>
            <h2 class="card-title" style="margin-bottom: 0.25rem; color: var(--primary);">
                Chi tiết hóa đơn - Phòng <span id="bill-modal-room"></span>
            </h2>
            <p style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 1rem;">
                Kỳ thanh toán: <strong id="bill-modal-month"></strong>
            </p>

            <!-- Khung thông tin tổng quan -->
            <div style="background-color: #f8fafc; border: 1px solid var(--border-color); border-radius: 8px; padding: 1rem; margin-bottom: 1.25rem;">
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; font-size: 0.9rem;">
                    <div><strong>Khách thuê:</strong> <span id="bill-modal-renters">-</span></div>
                    <div><strong>Giá phòng:</strong> <span id="bill-modal-price" style="font-weight: 600;">0 đ</span></div>
                    <div><strong>Đã thanh toán:</strong> <span id="bill-modal-total-paid" style="color: var(--success); font-weight: bold;">0 đ</span></div>
                    <div><strong>Trạng thái:</strong> <span id="bill-modal-status">-</span></div>
                </div>
            </div>

            <!-- Bảng lịch sử các đợt nhận tiền -->
            <h3 style="font-size: 0.95rem; font-weight: 700; margin-bottom: 0.5rem; color: var(--text-main);">
                Lịch sử giao dịch chuyển khoản
            </h3>
            <div class="table-wrapper" style="max-height: 250px; overflow-y: auto;">
                <table>
                    <thead>
                        <tr>
                            <th>Mã GD</th>
                            <th>Ngày giờ</th>
                            <th>Số tiền</th>
                            <th>Nội dung chuyển khoản</th>
                        </tr>
                    </thead>
                    <tbody id="bill-modal-payments-body">
                        <!-- JS load danh sách giao dịch -->
                    </tbody>
                </table>
            </div>

            <div style="margin-top: 1.25rem; text-align: right;">
                <button class="btn btn-secondary" onclick="closeRoomBillModal()">Đóng</button>
            </div>
        </div>
    </div>


    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/payments.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Lịch sử thanh toán</title>
    <link rel="stylesheet" href="/css/style.css">
    <script src="/js/app.js?v=3"></script>
</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <h2>Nhật ký thanh toán tự động (SePay)</h2>
                <div style="display: flex; gap: 0.5rem;">
                    <div class="search-box-container">
                        <input type="text" id="search-input" placeholder="Tìm mã GD, số tiền..." oninput="filterTable('table-payments-body')" class="search-input">
                    </div>
                    <!-- Thêm nút Phòng để chuyển sang trang theo dõi phòng đóng/chưa đóng -->
                    <a href="payment-rooms.html" class="btn btn-primary" style="width: auto; padding: 0.5rem 1rem;">Trạng thái đóng tiền</a>
                    <button onclick="fetchPayments()" class="btn btn-secondary">Làm mới</button>
                </div>
            </div>
        <!-- Khung thống kê nhanh doanh thu -->
        <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1.5rem; margin-bottom: 1.5rem;">
            <div class="card" style="border-left: 5px solid var(--success); background-color: #f0fdf4;">
                <h3 style="font-size: 0.8rem; text-transform: uppercase; color: var(--text-muted); letter-spacing: 0.05em;">Tổng doanh thu thực tế</h3>
                <p id="stat-total-revenue" style="font-size: 1.8rem; font-weight: 800; color: var(--success); margin-top: 0.5rem;">0 đ</p>
            </div>
            <div class="card" style="border-left: 5px solid var(--primary); background-color: #eff6ff;">
                <h3 style="font-size: 0.8rem; text-transform: uppercase; color: var(--text-muted); letter-spacing: 0.05em;">Tổng số lượt thanh toán</h3>
                <p id="stat-total-tx" style="font-size: 1.8rem; font-weight: 800; color: var(--primary); margin-top: 0.5rem;">0</p>
            </div>
        </div>

        <!-- Bảng danh sách lịch sử thanh toán -->
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <h2>Nhật ký thanh toán tự động (SePay)</h2>
                <button onclick="fetchPayments()" class="btn btn-secondary">Làm mới</button>
            </div>
            <div class="table-wrapper">
                <table class="responsive-table">
                    <thead>
                        <tr>
                            <th>Giao dịch ID</th>
                            <th>Số phòng</th>
                            <th>Hành động</th>
                            <th>Số tiền đã đóng</th>
                            <th>Tháng thanh toán</th>
                            <th>Ngày giờ nhận tiền</th>
                            <th>Nội dung</th>
                        </tr>
                    </thead>
                    <tbody id="table-payments-body">
                        <!-- Dữ liệu JS sẽ tự động điền vào đây -->
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) cho việc Gán phòng vào Giao dịch -->
        <div id="assignRoomModal" class="modal">
            <div class="modal-content" style="max-width: 400px;">
                <span class="close-btn" onclick="closeAssignRoomModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem; color: var(--primary);">Gán phòng cho giao dịch</h2>
                <form id="form-assign-room" onsubmit="event.preventDefault(); saveAssignRoom();">
                    <input type="hidden" id="assignPaymentId">
                    <div class="form-group">
                        <label>Chọn số phòng muốn gán *</label>
                        <select id="assignRoomNumber" class="form-control">
                            <!-- JS nạp danh sách phòng tự động -->
                        </select>
                    </div>
                    <div id="form-assign-room-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu gán phòng</button>
                </form>
            </div>
        </div>
    </main>

    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/renters.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Khách thuê</title>
    <link rel="stylesheet" href="/css/style.css">
    <script src="/js/app.js?v=3"></script>
</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <!-- Danh sách khách thuê rộng 100% -->
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <div class="search-box-container">
                    <input type="text" id="search-input" placeholder="Tìm tên, CCCD, SĐT..." oninput="filterTable('table-renters-body')" class="search-input">
                </div>
                <h2>Danh sách khách thuê</h2>
                <div style="display: flex; gap: 0.5rem;">
                    <button onclick="openRenterModal()" class="btn btn-primary" style="width: auto; padding: 0.5rem 1rem;">Thêm khách thuê</button>
                    <button onclick="fetchRenters()" class="btn btn-secondary">Làm mới</button>
                </div>
            </div>
            <div class="table-wrapper">
                <table class="responsive-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Tên khách</th>
                            <th>CCCD</th>
                            <th>SĐT</th>
                            <th>Phòng ID</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody id="table-renters-body">
                        <!-- JS load data -->
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) cho Khách thuê -->
        <div id="renter-modal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeRenterModal()">&times</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Thêm khách thuê</h2>
                <form id="form-renter">
                    <div class="form-group">
                        <label>Họ và tên *</label>
                        <input type="text" id="renterName" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Số CCCD *</label>
                        <input type="text" id="renterCccd" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Số điện thoại</label>
                        <input type="text" id="renterPhone" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Ngày sinh</label>
                        <input type="date" id="renterDob" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Số phòng *</label>
                        <input type="text" id="renterRoomNumber" required class="form-control" placeholder="Ví dụ: 101">
                    </div>
                    <div id="form-renter-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu khách thuê</button>
                </form>
            </div>
        </div>
    </main>
    <div id="editRenterModal" class="modal">
        <div class="modal-content">
            <span class="close-btn" onclick="closeEditRenter()">&times;</span>
            <h2 class="card-title" style="margin-bottom: 1rem;">Chỉnh sửa khách thuê</h2>

            <input type="hidden" id="editRenterId">

            <div class="form-group">
                <label>Họ và tên</label>
                <input id="editFullName" class="form-control">
            </div>

            <div class="form-group">
                <label>Số điện thoại</label>
                <input id="editPhone" class="form-control">
            </div>

            <div class="form-group">
                <label>Số phòng</label>
                <input id="editRoomNumber" class="form-control">
            </div>

            <div id="edit-form-renter-error" class="form-error" role="alert"></div>
            <div style="display: flex; gap: 0.5rem; margin-top: 0.5rem;">
                <button onclick="saveRenter()" type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu khách thuê</button>
            </div>
        </div>
    </div>

    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/utility-bills.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Ghi số Điện Nước trực tiếp</title>
    <link rel="stylesheet" href="/css/style.css?v=13">
    <script src="/js/app.js?v=14"></script>
</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <div class="card" style="width: 100%; margin-bottom: 1.5rem;">
            <div class="card-header-flex" style="margin-bottom: 0;">
                <h2>Bảng ghi số Điện Nước & Dịch vụ nhanh</h2>
                <div style="display: flex; gap: 0.5rem; align-items: center;">
                    <label for="bill-month-select" style="font-weight: 600; font-size: 0.9rem;">Kỳ thanh toán:</label>
                    <input type="month" id="bill-month-select" class="form-control" style="width: auto;" onchange="fetchUtilityBills()">
                </div>
            </div>
        </div>

       <div class="header-actions">
            <div class="search-box-container">
                <input type="text" id="search-input" placeholder="Tìm số phòng..." oninput="filterTable('table-bills-body')" class="search-input">
            </div>
            <button onclick="fetchUtilityBills()" class="btn btn-secondary">Tải lại bảng</button>
            <button onclick="loadPreviousMonthFees()" class="btn btn-secondary">Load tháng trước</button>
            <button onclick="downloadAllInvoices()" class="btn" style="background-color: #4f46e5; color: white;">In tất cả</button>
            <button onclick="exportAsExcel()" class="btn" style="background-color: #10b981; color: white;">Xuất Excel</button>
            <button onclick="importExcel()" class="btn" style="background-color: #2563eb; color: white;">Nhập Excel</button>
            <button type="button" class="btn btn-primary" onclick="openBulkMeterModal()">
                ⚡ Đọc đồng hồ điện
            </button>
            <input type="file" id="import-excel-file" accept=".csv" style="display: none;" onchange="handleExcelImport(event)">
        </div>
            <div class="table-wrapper">
                <table class="responsive-table">
                    <thead>
                        <tr>
                            <th style="width: 100px;">Số phòng</th>
                            <th style="width: 180px;">Số Điện Cũ</th>
                            <th style="width: 180px;">Số Điện Mới</th>
                            <th style="width: 110px;">Ảnh đồng hồ</th>
                            <th style="width: 100px;">Đơn giá điện</th>
                            <th style="width: 110px;">Tiền nước khoán</th>
                            <th style="width: 190px;">Internet</th>
                            <th style="width: 190px;">Máy giặt</th>
                            <th style="width: 100px;">Rác/VS/Điện chung</th>
                            <th style="width: 130px;">Tổng hóa đơn</th>
                            <th style="width: 130px;">Hành động</th>
                        </tr>
                    </thead>
                    <tbody id="table-bills-body">
                        <!-- JS tự động load toàn bộ phòng kèm ô nhập liệu -->
                    </tbody>
                </table>
            </div>
        </div>
        <!-- Modal Upload & Xem ảnh đồng hồ điện (Tích hợp Gemini AI đọc số) -->
        <div id="meter-photo-modal" class="modal">
            <div class="modal-content" style="max-width: 480px;">
                <span class="close-btn" onclick="closeMeterModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 0.25rem;">
                    Đồng hồ điện - Phòng <span id="meter-modal-room"></span>
                </h2>
                <p style="font-size: 0.85rem; color: var(--text-muted); margin-bottom: 1rem;">
                    Kỳ thanh toán: <strong id="meter-modal-month"></strong>
                </p>

                <!-- Khung hiển thị ảnh hiện có hoặc preview ảnh mới chọn -->
                <div id="meter-preview-box" style="margin-bottom: 1rem; text-align: center; background: #f8fafc; border: 1px dashed var(--border-color); border-radius: 8px; padding: 0.75rem;">
                    <img id="meter-preview-img" src="" alt="Ảnh đồng hồ điện" style="max-width: 100%; max-height: 260px; border-radius: 6px; display: none; margin: 0 auto;">
                    <p id="meter-no-img-text" style="font-size: 0.85rem; color: var(--text-muted); padding: 1.5rem 0;">Chưa có ảnh đồng hồ điện cho tháng này.</p>
                    <p id="meter-ai-status" style="font-size: 0.8rem; font-weight: 600; margin-top: 0.5rem; display: none;"></p>
                </div>

                <form id="form-meter-photo" onsubmit="event.preventDefault(); uploadMeterPhoto();">
                    <input type="hidden" id="meterModalRoomInput">
                    <input type="hidden" id="meterModalRoomPriceInput">

                    <div class="form-group">
                        <label>Chỉ số điện ghi nhận trên đồng hồ (kWh) *</label>
                        <input type="number" id="meterModalValueInput" required class="form-control" placeholder="AI tự điền hoặc nhập tay">
                    </div>

                    <div class="form-group">
                        <label>Chọn hoặc chụp ảnh đồng hồ điện *</label>
                        <input type="file" id="meterModalFileInput" accept="image/*" capture="environment" required class="form-control" onchange="previewSelectedMeterImage(event)">
                    </div>

                    <div id="form-meter-photo-error" class="form-error" role="alert"></div>
                    <button type="submit" id="btn-submit-meter" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu ảnh & Cập nhật số điện</button>
                </form>
            </div>
        </div>

<!-- Modal Tổng Hợp Đọc Đồng Hồ Điện Tất Cả Các Phòng -->
<div id="bulkMeterReaderModal" style="display: none; position: fixed; inset: 0; background: rgba(15, 23, 42, 0.7); z-index: 9999; align-items: center; justify-content: center; padding: 16px;">
    <div style="background: #ffffff; width: 100%; max-width: 960px; max-height: 90vh; border-radius: 14px; overflow: hidden; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.25); display: flex; flex-direction: column;">

        <!-- Thanh Header trên cùng cố định -->
        <div style="display: flex; align-items: center; justify-content: space-between; padding: 14px 20px; background: #f8fafc; border-bottom: 1px solid #e2e8f0; flex-shrink: 0;">
            <div>
                <h3 style="margin: 0; font-size: 18px; color: #0f172a;">⚡ Tổng hợp chỉ số đồng hồ điện</h3>
                <span id="bulkMeterMonthLabel" style="font-size: 12px; color: #64748b;">Kỳ thanh toán: --</span>
            </div>

            <div style="display: flex; align-items: center; gap: 10px;">
                <button type="button" id="btnBulkAiFill" onclick="runBulkAiFill()"
                        style="background: linear-gradient(135deg, #2563eb, #7c3aed); color: #fff; border: none; padding: 9px 16px; border-radius: 8px; font-weight: 600; cursor: pointer; display: flex; align-items: center; gap: 6px; box-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);">
                    ✨ ĐIỀN BẰNG AI
                </button>
                <button type="button" id="btnBulkSaveAll" onclick="saveAllBulkMeters()"
                        style="background: #10b981; color: #fff; border: none; padding: 9px 16px; border-radius: 8px; font-weight: 600; cursor: pointer;">
                    💾 Lưu tất cả
                </button>
                <button type="button" onclick="closeBulkMeterModal()"
                        style="background: #e2e8f0; color: #334155; border: none; width: 34px; height: 34px; border-radius: 8px; font-weight: bold; cursor: pointer;">
                    ✕
                </button>
            </div>
        </div>

        <!-- Thanh trạng thái tổng -->
        <div id="bulkMeterGlobalStatus" style="padding: 8px 20px; background: #f1f5f9; font-size: 13px; color: #334155; border-bottom: 1px solid #e2e8f0; display: none;"></div>

        <!-- Danh sách cuộn tất cả các phòng -->
        <div id="bulkMeterRoomsContainer" style="padding: 16px 20px; overflow-y: auto; display: flex; flex-direction: column; gap: 16px; background: #f8fafc;">
            <!-- JS sẽ render từng hàng (Trái: Ảnh | Phải: Số phòng + Số điện) vào đây -->
        </div>
    </div>
</div>
    </main>

    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/vehicles.html ---

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Room Rental - Phương tiện</title>
    <link rel="stylesheet" href="/css/style.css">
    <script src="/js/app.js?v=3"></script>

</head>
<body>

    <header></header>
    <div class="nav-container"></div>

    <main>
        <!-- Danh sách phương tiện rộng 100% -->
        <div class="card" style="width: 100%;">
            <div class="card-header-flex">
                <div class="search-box-container">
                    <input type="text" id="search-input" placeholder="Tìm biển số, loại xe..." oninput="filterTable('table-vehicles-body')" class="search-input">
                </div>
                <h2>Danh sách phương tiện</h2>
                <div style="display: flex; gap: 0.5rem;">
                    <button onclick="openVehicleModal()" class="btn btn-primary" style="width: auto; padding: 0.5rem 1rem;">Thêm phương tiện</button>
                    <button onclick="fetchVehicles()" class="btn btn-secondary">Làm mới</button>
                </div>
            </div>
            <div class="table-wrapper">
                <table class="responsive-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Biển số</th>
                            <th>Loại xe</th>
                            <th>Chủ xe ID</th>
                            <th>Thao tác</th>
                        </tr>
                    </thead>
                    <tbody id="table-vehicles-body">
                        <!-- JS load data -->
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) cho Phương tiện -->
        <div id="vehicle-modal" class="modal">
            <div class="modal-content">

                <span class="close-btn" onclick="closeVehicleModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Thêm phương tiện</h2>
                <form id="form-vehicle">
                    <div class="form-group">
                        <label>Biển số xe *</label>
                        <input type="text" id="plateNumber" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Loại xe (Ví dụ: Xe máy, Xe đạp)</label>
                        <input type="text" id="vehicleType" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Số phòng sở hữu phương tiện *</label>
                        <input type="text" id="vehicleRoomNumber" required class="form-control" placeholder="Ví dụ: 101">
                    </div>
                    <div id="form-vehicle-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu xe</button>
                </form>
            </div>
        </div>

        <!-- Hộp thoại nổi (Modal) sửa phương tiện -->
        <div id="editVehicleModal" class="modal">
            <div class="modal-content">
                <span class="close-btn" onclick="closeEditVehicleModal()">&times;</span>
                <h2 class="card-title" style="margin-bottom: 1rem;">Chỉnh sửa phương tiện</h2>
                <form id="edit-form-vehicle" onsubmit="event.preventDefault(); saveVehicle();">
                    <input type="hidden" id="editVehicleId">
                    <div class="form-group">
                        <label>Biển số xe *</label>
                        <input type="text" id="editPlateNumber" required class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Loại xe</label>
                        <input type="text" id="editVehicleType" class="form-control">
                    </div>
                    <div class="form-group">
                        <label>Số phòng sở hữu *</label>
                        <input type="text" id="editVehicleRoomNumber" required class="form-control" placeholder="Ví dụ: 101">
                    </div>
                    <div id="edit-form-vehicle-error" class="form-error" role="alert"></div>
                    <button type="submit" class="btn btn-primary" style="margin-top: 0.5rem;">Lưu thay đổi</button>
                </form>
            </div>
        </div>
    </main>

    <footer>
        <div class="footer-container">
            <h3>Logs / System Response:</h3>
            <div id="log-output" class="log-box">Chờ hành động...</div>
        </div>
    </footer>

</body>
</html>

--- src/main/resources/static/js/app.js ---

const API_BASE = '/api';
let cachedRooms = [];
let cachedRenters = [];
let cachedVehicles = [];
let cachedAccounts = [];
function log(message, isError = false) {
    const logBox = document.getElementById('log-output');
    if (!logBox) return;
    const timestamp = new Date().toLocaleTimeString();
    const colorStyle = isError ? 'color: #f87171;' : 'color: #34d399;';
    logBox.innerHTML += `<div style="${colorStyle}">[${timestamp}] ${message}</div>`;
    logBox.scrollTop = logBox.scrollHeight;
}

document.addEventListener('DOMContentLoaded', () => {

    injectSharedHeaderAndNav();
    bindFormEvents();

    if (document.getElementById('table-rooms-body')) fetchRooms();
    if (document.getElementById('table-renters-body')) fetchRenters();
    if (document.getElementById('table-vehicles-body')) fetchVehicles();
    if (document.getElementById('table-accounts-body')) fetchAccounts();
    if (document.getElementById('table-payments-body')) fetchPayments();
    if (document.getElementById('table-unpaid-body')) initPaymentRoomsPage();
});
function errorHandler(err) {
    let message = err.message;
    if (message.includes("Duplicate")) {
        if (message.includes("username"))
            message = "Tên đăng nhập đã tồn tại!";
        else if (message.includes("renter.cccd_number"))
            message = "CCCD đã tồn tại!";
        else if(message.includes("renter.phone"))
            message = "Số điện thoại đã tồn tại!";
        else if (message.includes("vehicle.plate_number"))
            message = "Biển số xe đã tồn tại!";
        else
            message = "Dữ liệu đã tồn tại!";
    }
    return message;
}

function bindFormEvents() {
    const formRoom = document.getElementById('form-room');
    if (formRoom) formRoom.addEventListener('submit', createRoom);

    const formRenter = document.getElementById('form-renter');
    if (formRenter) formRenter.addEventListener('submit', createRenter);

    const formVehicle = document.getElementById('form-vehicle');
    if (formVehicle) formVehicle.addEventListener('submit', createVehicle);

    const formAccount = document.getElementById('form-account');
    if (formAccount) formAccount.addEventListener('submit', createAccount);
}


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
function showFormError(formId, message) {
    const errorBox = document.getElementById(`${formId}-error`);
    if (!errorBox) return;
    errorBox.textContent = message || '';
    errorBox.style.display = message ? 'block' : 'none';
}

function clearFormError(formId) {
    showFormError(formId, '');
}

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

async function openEditRenterModal(id){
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

async function openEditRoomModal(roomNumber){
    const modal = document.getElementById('editRoomModal');
    if (modal) {
        clearFormError('edit-form-room');
        modal.style.display = 'flex';
    }

    try {
        const res = await fetch(`${API_BASE}/rooms`);
        if (!res.ok) throw new Error('Không thể tải thông tin phòng');
        const rooms = await res.json();

        const room = cachedRooms.find(r => r.roomNumber === roomNumber);
        if (!room) {
            log('Không tìm thấy thông tin phòng cần chỉnh sửa', true);
            return;
        }

        document.getElementById("editRoomNumber").value = room.roomNumber;
        document.getElementById("editRoomArea").value = room.area || '';
        document.getElementById("editRoomPrice").value = room.price || '';
        document.getElementById("editRoomStatus").value = room.status || 'AVAILABLE';
    } catch (err) {
        log(err.message, true);
    }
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
        closeEditRoom();
        fetchRooms(); // Tải lại danh sách phòng
    } catch (err) {
        showFormError('edit-form-room', err.message);
        log(err.message, true);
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

async function openEditVehicleModal(id) {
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
        document.getElementById('editVehicleRoomNumber').value = vehicle.room ? vehicle.room.roomNumber : '';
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


window.addEventListener('click', (e) => {
    const roomModal = document.getElementById('room-modal');
    const renterModal = document.getElementById('renter-modal');
    const vehicleModal = document.getElementById('vehicle-modal');
    const accountModal = document.getElementById('account-modal');
    const editRoomModal = document.getElementById('editRoomModal');
    const editRenterModal = document.getElementById('editRenterModal');
    const editVehicleModal = document.getElementById('editVehicleModal');
    const roomBillModal = document.getElementById('room-bill-modal');
    const editAccountModal = document.getElementById('editAccountModal');
    const assignRoomModal = document.getElementById('assignRoomModal');
    const roomDetailModal = document.getElementById('room-detail-modal');
    const meterPhotoModal = document.getElementById('meter-photo-modal');


    if (e.target === roomModal) closeRoomModal();
    if (e.target === renterModal) closeRenterModal();
    if (e.target === vehicleModal) closeVehicleModal();
    if (e.target === accountModal) closeAccountModal();
    if (e.target === editRoomModal) closeEditRoom();
    if (e.target === editRenterModal) closeEditRenter();
    if (e.target === editVehicleModal) closeEditVehicleModal();
    if (e.target === roomBillModal) closeRoomBillModal();
    if (e.target === editAccountModal) closeEditAccount();
    if (e.target === assignRoomModal) closeAssignRoomModal();
    if (e.target === roomDetailModal) closeRoomDetailModal();
    if (e.target === meterPhotoModal) closeMeterModal();
});

async function fetchRooms() {
    try {
        const res = await fetch(`${API_BASE}/rooms`);
        if (!res.ok) throw new Error('Không thể tải danh sách phòng');
        const rooms = await res.json();
        cachedRooms = rooms;
        const tbody = document.getElementById('table-rooms-body');
        if (!tbody) return;
        tbody.innerHTML = '';
        rooms.forEach(room => {
            const statusClass = room.status.toLowerCase();
            tbody.innerHTML += `
                <tr class="clickable-row">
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
        });
        log(`Đã tải thành công ${rooms.length} phòng.`);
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
    try {
        const res = await fetch(`${API_BASE}/rooms/${roomNumber}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Không thể xoá phòng');
        log(`Đã xoá phòng: ${roomNumber}`);
        fetchRooms();
    } catch (err) {
        log(err.message, true);
    }
}

async function openRoomDetailModal(roomNumber) {
    const modal = document.getElementById('room-detail-modal');
    if (!modal) return;

    modal.style.display = 'flex';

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

        document.getElementById('detail-room-area').textContent = data.area || '-';
        document.getElementById('detail-room-price').textContent = parseFloat(data.price).toLocaleString();

        const statusClass = data.status.toLowerCase();
        document.getElementById('detail-room-status').innerHTML = `<span class="status-tag ${statusClass}">${data.status}</span>`;
        document.getElementById('detail-room-renters-count').textContent = data.currentRenters || 0;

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

async function fetchRenters() {
    try {
        const res = await fetch(`${API_BASE}/renters`);
        if (!res.ok) throw new Error('Không thể tải danh sách khách thuê');
        const renters = await res.json();
        cachedRenters = renters; // Lưu vào cache

        const tbody = document.getElementById('table-renters-body');
        if (!tbody) return;
        tbody.innerHTML = '';
        renters.forEach(renter => {
            tbody.innerHTML += `
                <tr>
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
            `;
        });
        log(`Đã tải thành công ${renters.length} khách thuê.`);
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
            }
            throw new Error(errorMessage);
        }

        log('Thêm khách thuê thành công!');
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
    try {
        const res = await fetch(`${API_BASE}/renters/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Không thể xoá khách thuê. Kiểm tra xem tài khoản liên quan có chặn không.');
        log(`Đã xoá khách thuê ID: ${id}`);
        fetchRenters();
    } catch (err) {
        log(err.message, true);
    }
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
        closeEditRenter();
        fetchRenters();
    } catch (err) {
        showFormError('edit-form-renter', err.message);
        log(err.message, true);
    }
}

async function fetchVehicles() {
    try {
        const res = await fetch(`${API_BASE}/vehicles`);
        if (!res.ok) throw new Error('Không thể tải danh sách phương tiện');
        const vehicles = await res.json();
        cachedVehicles = vehicles;
        const tbody = document.getElementById('table-vehicles-body');
        if (!tbody) return;
        tbody.innerHTML = '';
        vehicles.forEach(v => {
            tbody.innerHTML += `
                <tr>
                    <td data-label="ID" style="font-family: monospace;">${v.id}</td>
                    <td data-label="Biển số" style="font-weight: 600;">${v.plateNumber}</td>
                    <td data-label="Loại xe">${v.vehicleType || '-'}</td>
                    <td data-label="Số phòng" style="font-weight: bold; font-family: monospace;">${v.room ? v.room.roomNumber : '-'}</td>
                    <td data-label="Thao tác">
                        <button onclick="deleteVehicle('${v.id}')" class="btn btn-danger">Xoá</button>
                        <button onclick="openEditVehicleModal('${v.id}')" class="btn btn-warning">Sửa</button>
                    </td>
                </tr>
            `;
        });
        log(`Đã tải thành công ${vehicles.length} phương tiện.`);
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
        closeEditVehicleModal();
        fetchVehicles();
    } catch (err) {
        showFormError('edit-form-vehicle', err.message);
        log(err.message, true);
    }
}

async function deleteVehicle(id) {
    if (!confirm(`Xoá phương tiện ${id}?`)) return;
    try {
        const res = await fetch(`${API_BASE}/vehicles/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Không thể xoá phương tiện');
        log(`Đã xoá phương tiện ID: ${id}`);
        fetchVehicles();
    } catch (err) {
        log(err.message, true);
    }
}

async function fetchAccounts() {
    try {
        const res = await fetch(`${API_BASE}/accounts`);
        if (!res.ok) throw new Error('Không thể tải danh sách tài khoản');
        const accounts = await res.json();
        cachedAccounts = accounts;

        const tbody = document.getElementById('table-accounts-body');
        if (!tbody) return;
        tbody.innerHTML = '';
        accounts.forEach(acc => {
            const roomNum = acc.roomNumber || (acc.room ? acc.room.roomNumber : '-');
            tbody.innerHTML += `
                <tr>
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
        });
        log(`Đã tải thành công ${accounts.length} tài khoản.`);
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
        document.getElementById('form-account').reset();
        closeAccountModal();
        fetchAccounts();
    } catch (err) {
        let message = errorHandler(err);
        showFormError('form-account', message);
        log(message, true);
    }
}

async function openEditAccountModal(id) {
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
        closeEditAccount();
        fetchAccounts();
    } catch (err) {
        showFormError('edit-form-account', err.message);
        log(err.message, true);
    }
}
async function deleteAccount(id) {
    if (!confirm(`Xoá tài khoản ID ${id}?`)) return;
    try {
        const res = await fetch(`${API_BASE}/accounts/${id}`, { method: 'DELETE' });
        if (!res.ok) throw new Error('Không thể xoá tài khoản');
        log(`Đã xoá tài khoản ID: ${id}`);
        fetchAccounts();
    } catch (err) {
        log(err.message, true);
    }
}


async function fetchPayments() {
    try {
        const res = await fetch(`${API_BASE}/payments`);
        if (!res.ok) throw new Error('Không thể tải lịch sử giao dịch thanh toán.');
        const payments = await res.json();

        const tbody = document.getElementById('table-payments-body');
        if (!tbody) return;
        tbody.innerHTML = '';

        let totalRevenue = 0;
        payments.sort((a, b) => new Date(b.paymentDate) - new Date(a.paymentDate));

        const rowsHtml = payments.map(p => {
            totalRevenue += p.amount;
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

        const revenueEl = document.getElementById('stat-total-revenue');
        if (revenueEl) revenueEl.textContent = `${totalRevenue.toLocaleString()} đ`;

        const txEl = document.getElementById('stat-total-tx');
        if (txEl) txEl.textContent = payments.length;

        log(`Đã cập nhật thành công ${payments.length} hóa đơn thanh toán.`);
    } catch (err) {
        log(err.message, true);
    }
}

function initPaymentRoomsPage() {
    const monthInput = document.getElementById('billing-month-input');
    if (monthInput) {
        const now = new Date();
        const year = now.getFullYear();
        const month = String(now.getMonth() + 1).padStart(2, '0');
        monthInput.value = `${year}-${month}`;

        fetchPaymentRoomsStatus();
    }
}

async function fetchPaymentRoomsStatus() {
    const monthInput = document.getElementById('billing-month-input');
    if (!monthInput) return;
    const selectedMonth = monthInput.value; // định dạng YYYY-MM

    try {
        const res = await fetch(`${API_BASE}/payments/room-status?month=${selectedMonth}`);
        if (!res.ok) throw new Error('Không thể tải trạng thái đóng tiền phòng.');
        const data = await res.json();

        const unpaidBody = document.getElementById('table-unpaid-body');
        const paidBody = document.getElementById('table-paid-body');
        const unpaidCount = document.getElementById('unpaid-count');
        const paidCount = document.getElementById('paid-count');
        const partialPaidCount = document.getElementById('partial-paid-count');

        if (!unpaidBody || !paidBody) return;

        unpaidBody.innerHTML = '';
        paidBody.innerHTML = '';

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
                :  `<button onclick="event.stopPropagation(); cancelPayments('${item.roomNumber}')" class="btn btn-danger" style="font-size: 0.75rem; padding: 4px 8px; width: auto; line-height: 1;">Hủy</button>`;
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
                paidBody.innerHTML += rowHTML;
                if(isPartialPaid) partialPaidNum++;
                else paidNum++;
            } else {
                unpaidBody.innerHTML += rowHTML;
                unpaidNum++;
            }
        });

        if (paidNum === 0 && partialPaidNum === 0) {
            paidBody.innerHTML = `<tr><td colspan="3" style="text-align: center; color: var(--text-muted); padding: 2rem;">Chưa có phòng nào đóng tiền</td></tr>`;
        }
        if (unpaidNum === 0) {
            unpaidBody.innerHTML = `<tr><td colspan="3" style="text-align: center; color: var(--text-muted); padding: 2rem;">Tất cả các phòng đã đóng đủ tiền</td></tr>`;
        }

        unpaidCount.textContent = unpaidNum;
        paidCount.textContent = paidNum;
        partialPaidCount.textContent = partialPaidNum;


        log(`Đã tải trạng thái đóng tiền của các phòng trong kỳ ${selectedMonth}.`);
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

        if (data.renters && data.renters.length > 0) {
            const rentersStr = data.renters.map(r => `${r.fullName} (${r.phone})`).join(', ');
            document.getElementById('bill-modal-renters').textContent = rentersStr;
        } else {
            document.getElementById('bill-modal-renters').textContent = 'Chưa có thông tin';
        }

        document.getElementById('bill-modal-price').textContent = parseFloat(data.price).toLocaleString() + ' đ';
        document.getElementById('bill-modal-total-paid').textContent = parseFloat(data.totalPaid).toLocaleString() + ' đ';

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
        closeAssignRoomModal();
        fetchPayments(); // Tải lại danh sách lịch sử giao dịch để áp dụng thay đổi hiển thị
    } catch (err) {
        showFormError('form-assign-room', err.message);
        log(err.message, true);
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


function filterTable(tbodyId) {
    const input = document.getElementById('search-input');
    if (!input) return;
    const filter = input.value.toLowerCase().trim();
    const tbody = document.getElementById(tbodyId);
    if (!tbody) return;
    const rows = tbody.getElementsByTagName('tr');

    for (let i = 0; i < rows.length; i++) {
        const row = rows[i];

        if (row.cells.length === 1 && row.cells[0].getAttribute('colspan')) {
            continue;
        }

        let matchFound = false;
        for (let j = 0; j < row.cells.length; j++) {
            const cellText = row.cells[j].innerText.toLowerCase();
            if (cellText.includes(filter)) {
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

    const bodies = ['table-unpaid-body', 'table-paid-body'];
    bodies.forEach(tbodyId => {
        const tbody = document.getElementById(tbodyId);
        if (!tbody) return;
        const rows = tbody.getElementsByTagName('tr');

        for (let i = 0; i < rows.length; i++) {
            const row = rows[i];
            if (row.cells.length === 1 && row.cells[0].getAttribute('colspan')) {
                continue;
            }

            let matchFound = false;
            for (let j = 0; j < row.cells.length; j++) {
                const cellText = row.cells[j].innerText.toLowerCase();
                if (cellText.includes(filter)) {
                    matchFound = true;
                    break;
                }
            }
            row.style.display = matchFound ? '' : 'none';
        }
    });
}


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

let currentBoardMeterMap = {};
async function fetchUtilityBills() {
    const month = document.getElementById('bill-month-select').value;

    try {
        const res = await fetch(`${API_BASE}/utility-bills/board?month=${encodeURIComponent(month)}`);
        if (!res.ok) throw new Error("Không thể tải dữ liệu bảng hóa đơn.");
        const { rooms = [], bills = [], prevBills = [], meters = [] } = await res.json();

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
        tbody.innerHTML = '';

        rooms.sort((a, b) => a.roomNumber.localeCompare(b.roomNumber));

        for (const r of rooms) {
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

            tbody.innerHTML += `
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
                            ${meterData
                                ? `<a href="${meterData.imageUrl}" target="_blank" title="Xem ảnh gốc">
                                       <img src="${meterData.imageUrl}" alt="ĐH ${r.roomNumber}" style="width: 34px; height: 34px; object-fit: cover; border-radius: 4px; border: 1px solid var(--border-color);">
                                   </a>`
                                : ''}
                            <button onclick="openMeterModal('${r.roomNumber}', ${r.price}, ${meterData ? `'${meterData.imageUrl}'` : 'null'}, ${meterData ? meterData.meterValue : 'null'})"
                                    class="btn btn-secondary"
                                    style="font-size: 0.72rem; padding: 4px 6px;">
                                ${meterData ? 'Đổi ảnh' : '+ Ảnh'}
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
        }

        log(`Đã nạp bảng tính trực tiếp cho ${rooms.length} phòng.`);
    } catch (err) {
        log(err.message, true);
    }
}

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

        fetchUtilityBills();
    } catch (err) {
        alert(`Lỗi lưu hóa đơn phòng ${roomNumber}: ` + err.message);
        log(err.message, true);
    }
}

async function deleteInlineBill(billId) {
    if (!confirm("Bạn chắc chắn muốn xóa hóa đơn này?")) return;
    try {
        const res = await fetch(`${API_BASE}/utility-bills/${billId}`, { method: 'DELETE' });
        if (!res.ok) throw new Error("Không thể xóa.");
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

            pagesHtml += `
                <div class="invoice-pdf-page">
                    <div class="header-right">
                        Điện thoại liên hệ<br>
                        0366 545 655 (A.Hà)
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

                    <div class="footer-warning">*Lưu ý: Thanh toán qua tài khoản ghi rõ SỐ PHÒNG và ĐỊA CHỈ NHÀ.</div>
                    <div class="footer-bank-title">*THANH TOÁN QUA TÀI KHOẢN:</div>
                    <div class="footer-bank-details">● STK: 1038375144 - NH VIETCOMBANK - TRAN DINH HUNG</div>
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
                    .footer-warning { font-size: 14px; font-weight: bold; color: #ff0000; margin-bottom: 12px; }
                    .footer-bank-title { font-size: 14px; font-weight: bold; color: #0020ff; margin-bottom: 6px; }
                    .footer-bank-details { font-size: 14px; font-weight: bold; color: #0020ff; margin-left: 18px; }
                </style>
            </head>
            <body>
                ${pagesHtml}
            </body>
            </html>
        `);
        printWindow.document.close();

        printWindow.onload = () => {
            printWindow.focus();
            printWindow.print();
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
        const billsRes = await fetch(`${API_BASE}/utility-bills?month=${month}`);
        if (!billsRes.ok) throw new Error("Không thể tải danh sách hóa đơn.");
        const bills = await billsRes.json();

        if (bills.length === 0) {
            alert(`Không tìm thấy hóa đơn nào đã lập trong kỳ ${month} để xuất Excel.`);
            return;
        }

        bills.sort((a, b) => a.roomNumber.localeCompare(b.roomNumber));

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
function importExcel() {
    const fileInput = document.getElementById('import-excel-file');
    if (fileInput) fileInput.click();
}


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

        await Promise.all(promises);

        alert(`Kết quả nhập dữ liệu Excel kỳ ${month}:\n- Thành công: ${successCount} phòng\n- Thất bại/Bỏ qua: ${errorCount} phòng`);
        log(`Hoàn tất nạp dữ liệu từ Excel kỳ ${month}: Thành công ${successCount}, Thất bại/Bỏ qua ${errorCount}.`);

        event.target.value = '';
        fetchUtilityBills();
    };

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

async function previewSelectedMeterImage(event) {
    const file = event.target.files[0];
    if (!file) return;

    const imgEl = document.getElementById('meter-preview-img');
    const noImgText = document.getElementById('meter-no-img-text');
    const aiStatus = document.getElementById('meter-ai-status');
    const valueInput = document.getElementById('meterModalValueInput');
    const roomNumber = document.getElementById('meterModalRoomInput').value;

    imgEl.src = URL.createObjectURL(file);
    imgEl.style.display = 'block';
    noImgText.style.display = 'none';

    if (aiStatus) {
        aiStatus.style.display = 'block';
        aiStatus.style.color = 'var(--primary)';
        aiStatus.textContent = '✨ Gemini AI đang đọc chỉ số trên đồng hồ...';
    }

    const formData = new FormData();
    formData.append('image', file);

    try {
        const res = await fetch(`${API_BASE}/rooms/${roomNumber}/electric-meters/ai-recognize`, {
            method: 'POST',
            body: formData
        });

        const data = await res.json();
        if (!res.ok) {
            throw new Error(data.error || 'Không thể nhận diện tự động');
        }

        if (data.meterValue !== '' && data.meterValue !== null && data.meterValue !== undefined) {
            valueInput.value = data.meterValue;
            if (aiStatus) {
                aiStatus.style.color = 'var(--success)';
                aiStatus.textContent = `✅ AI đã đọc được chỉ số: ${data.meterValue} kWh (Vui lòng kiểm tra lại trước khi lưu)`;
            }
            log(`Gemini AI nhận diện chỉ số phòng ${roomNumber}: ${data.meterValue} kWh`);
        } else {
            if (aiStatus) {
                aiStatus.style.color = 'var(--warning)';
                aiStatus.textContent = '⚠️ AI chưa đọc rõ số trên ảnh, bạn vui lòng nhập tay nhé.';
            }
        }
    } catch (err) {
        if (aiStatus) {
            aiStatus.style.color = 'var(--danger)';
            aiStatus.textContent = '❌ Lỗi đọc tự động: ' + err.message;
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

    const formData = new FormData();
    formData.append('billingMonth', billingMonth);
    formData.append('meterValue', meterValue);
    formData.append('image', fileInput.files[0]);

    submitBtn.disabled = true;
    submitBtn.textContent = 'Đang tải ảnh lên...';

    try {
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
let bulkNewFiles = {};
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

            const formData = new FormData();
            formData.append('image', fileToSend);
            const oldElectric = bulkRoomStates[rNum].oldElectric;
            if (oldElectric !== null && oldElectric !== undefined && oldElectric !== '') {
                formData.append('oldValue', oldElectric);
            }
            formData.append('maxDiff', 1000);

            const res = await fetch(`${API_BASE}/rooms/${encodeURIComponent(rNum)}/electric-meters/ai-recognize`, {
                method: 'POST',
                body: formData
            });
            const data = await res.json();

            if (res.ok && data.meterValue !== '' && data.meterValue !== null && data.meterValue !== undefined) {
                valInput.value = data.meterValue;
                statusEl.innerHTML = `<span style="color:#10b981; font-weight:600;">✅ AI đọc được: ${data.meterValue} kWh</span>`;
                updateBulkComparison(rNum);
                successCount++;
            } else {
                valInput.value = '';
                statusEl.innerHTML = `<span style="color:#ef4444; font-weight:600;">❌ ${data.message || 'Không nhận ra chỉ số hợp lệ, vui lòng nhập tay'}</span>`;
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
        const val = document.getElementById(`bulk-val-${rNum}`).value.trim();
        return bulkNewFiles[rNum] && val !== '';
    });

    if (roomsToSave.length === 0) {
        globalStatus.style.display = 'block';
        globalStatus.innerHTML = '<span style="color:#f59e0b;">⚠️ Chưa có phòng nào vừa có ảnh mới vừa có chỉ số để lưu!</span>';
        return;
    }

    btnSave.disabled = true;
    globalStatus.style.display = 'block';
    globalStatus.innerHTML = `<span style="color:#2563eb;">💾 Đang lưu dữ liệu cho ${roomsToSave.length} phòng...</span>`;

    for (const rNum of roomsToSave) {
        const statusEl = document.getElementById(`bulk-status-${rNum}`);
        const meterValue = document.getElementById(`bulk-val-${rNum}`).value.trim();

        const formData = new FormData();
        formData.append('billingMonth', billingMonth);
        formData.append('meterValue', meterValue);
        formData.append('image', bulkNewFiles[rNum]);

        try {
            const res = await fetch(`${API_BASE}/rooms/${encodeURIComponent(rNum)}/electric-meters`, {
                method: 'POST',
                body: formData
            });
            if (res.ok) {
                statusEl.innerHTML = '<span style="color:#10b981; font-weight:600;">✅ Đã lưu thành công!</span>';
            } else {
                const errData = await res.json();
                statusEl.innerHTML = `<span style="color:#ef4444;">❌ Lỗi lưu: ${errData.error || res.statusText}</span>`;
            }
        } catch (err) {
            statusEl.innerHTML = `<span style="color:#ef4444;">❌ Lỗi kết nối: ${err.message}</span>`;
        }
    }

    btnSave.disabled = false;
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
function getOptimizedImageUrl(url, width = 100) {
    if (!url || !url.includes('/upload/')) return url;
    return url.replace('/upload/', `/upload/f_auto,q_auto,w_${width}/`);
}


--- src/main/resources/static/css/style.css ---

@charset "UTF-8";
:root {
    --primary: #2563eb;
    --primary-hover: #1d4ed8;
    --bg-light: #f3f4f6;
    --bg-card: #ffffff;
    --text-main: #1f2937;
    --text-muted: #4b5563;
    --border-color: #d1d5db;
    --success: #10b981;
    --success-bg: #d1fae5;
    --warning: #f59e0b;
    --warning-bg: #fef3c7;
    --danger: #ef4444;
    --danger-bg: #fee2e2;
}

* {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
    list-style: none !important;
    list-style-type: none !important;
}

body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    background-color: var(--bg-light);
    color: var(--text-main);
    line-height: 1.5;
    min-height: 100vh;
    display: flex;
    flex-direction: column; /* Đã sửa lỗi flex-direction: flex */
}

th,
td {
    white-space: normal;
    word-break: break-word;
    overflow-wrap: anywhere;
}
.nav-container, .nav-tabs, .nav-link, .menu-toggle, .bar {
    list-style: none !important;
    list-style-type: none !important;
    text-decoration: none !important;
}

.nav-container::before, .nav-container::after,
.nav-tabs::before, .nav-tabs::after,
.menu-toggle::before, .menu-toggle::after {
    content: none !important;
}

header {
    background-color: var(--primary);
    color: white;
    padding: 1rem 2rem;
    box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.header-container {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.badge {
    background-color: rgba(255, 255, 255, 0.2);
    font-size: 0.75rem;
    padding: 0.25rem 0.75rem;
    border-radius: 50px;
    font-family: monospace;
}

.nav-container {
    max-width: 1200px;
    margin: 1.5rem auto 0 auto;
    padding: 0 1rem;
}

.nav-tabs {
    display: flex;
    gap: 1.5rem;
    overflow-x: auto;
    white-space: nowrap;
    -webkit-overflow-scrolling: touch;
}

.nav-tabs::-webkit-scrollbar {
    display: none; /* Ẩn thanh cuộn */
}

.nav-link {
    text-decoration: none;
    color: var(--text-muted);
    font-weight: 600;
    padding: 0.75rem 0.25rem;
    border-bottom: 3px solid transparent;
    transition: all 0.2s ease;
}

.nav-link:hover {
    color: var(--primary);
}

.nav-link.active {
    color: var(--primary);
    border-bottom-color: var(--primary);
}

.menu-toggle {
    display: none; /* Mặc định ẩn trên Desktop */
    flex-direction: column;
    justify-content: space-between;
    width: 24px;
    height: 18px;
    background: transparent;
    border: none;
    cursor: pointer;
    padding: 0;
    outline: none;
    box-shadow: none;
    z-index: 1001; /* Đặt cao hơn cả Header để luôn hiển thị trên cùng */
    position: absolute;
}

.menu-toggle .bar {
    display: block;
    width: 100%;
    height: 3px;
    background-color: var(--text-main);
    border-radius: 4px;
    transition:
        transform .45s cubic-bezier(.68,-0.6,.32,1.6),
        opacity .25s ease;
    transform-origin: center;
    will-change: transform, opacity;
}

main {
    flex-grow: 1;
    max-width: 1200px;
    width: 100%;
    margin: 0 auto;
    padding: 1.5rem 1rem;
}

.grid-layout {
    display: grid;
    grid-template-columns: 1fr 1fr; /* Chia đều 50/50 */
    gap: 1.5rem;
    align-items: stretch; /* Ép 2 cột luôn cao bằng nhau */
}

.card {
    background-color: var(--bg-card);
    border: 1px solid rgba(0,0,0,0.08);
    border-radius: 12px;
    padding: 1.5rem;
    box-shadow: 0 1px 3px rgba(0,0,0,0.05);
    display: flex;
    flex-direction: column;
    height: 100%;

}

.card-title, .card-title>h2 {
    font-size: 1.15rem;
    font-weight: 700;
    margin-bottom: 1.25rem;
    color: var(--primary);

}

.card-header-flex {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 1.25rem;
}

.card-header-flex h2 {
    font-size: 1.15rem;
    font-weight: 700;
    color: var(--text-main);
}

.table-wrapper {
    flex-grow: 1; /* Chiếm trọn không gian trống bên dưới thẻ */
    overflow-x: auto;
}
@media (min-width: 1025px) {
    .table-wrapper th,
    .table-wrapper td {
        padding: 0.5rem 0.3rem !important; /* Giảm khoảng cách giữa các cột */
        font-size: 0.8rem !important;      /* Cỡ chữ nhỏ gọn chuyên nghiệp */
        text-align: center !important;     /* Căn giữa cho cân đối */
    }

    .table-wrapper th:first-child,
    .table-wrapper td:first-child {
        text-align: left !important;
        white-space: nowrap !important; /* Giữ chữ "Phòng 101" trên 1 hàng */
    }

    .inline-input {
        padding: 4px 6px !important;
        font-size: 0.8rem !important;
        height: 28px !important;
        box-sizing: border-box;
    }

    input[id^="old-"],
    input[id^="new-"],
    input[id^="other-"] {
        max-width: 55px !important;
    }

    input[id^="elecFee-"],
    input[id^="waterFee-"],
    input[id^="internet-"],
    input[id^="wash-"] {
        max-width: 75px !important;
    }

    .table-wrapper td .btn {
        padding: 4px 6px !important;
        font-size: 0.75rem !important;
        white-space: nowrap !important;
        display: inline-block !important;
        width: auto !important;
        line-height: 1 !important;
    }

    .table-wrapper td div {
        display: flex !important;
        gap: 3px !important;
        justify-content: center;
    }
}
table {
    width: 100%;
    border-collapse: collapse;
    font-size: 0.9rem;
    min-width: 0;
}

th {
    background-color: #f9fafb;
    color: var(--text-muted);
    font-weight: 600;
    text-transform: uppercase;
    font-size: 0.75rem;
    letter-spacing: 0.05em;
    padding: 0.75rem 1rem;
    text-align: left;
    border-bottom: 1px solid var(--border-color);
}

td {
    padding: 0.75rem 1rem;
    border-bottom: 1px solid #f3f4f6;
    color: #374151;
}

tr:hover {
    background-color: #fbfbfb;
}

.status-tag {
    display: inline-block;
    font-size: 0.75rem;
    font-weight: 600;
    padding: 0.15rem 0.5rem;
    border-radius: 50px;
}

.status-tag.available { background-color: var(--success-bg); color: var(--success); }
.status-tag.occupied { background-color: var(--warning-bg); color: var(--warning); }
.status-tag.maintenance { background-color: var(--danger-bg); color: var(--danger); }

.form-group {
    margin-bottom: 1rem;
}

.form-group label {
    display: block;
    font-size: 0.85rem;
    font-weight: 600;
    color: var(--text-muted);
    margin-bottom: 0.35rem;
}

.form-control {
    width: 100%;
    padding: 0.65rem 0.75rem;
    border: 1px solid var(--border-color);
    border-radius: 8px;
    font-size: 0.9rem;
    outline: none;
    transition: border 0.15s ease;
}

.form-control:focus {
    border-color: var(--primary);
}

.form-error {
    display: none;
    margin-bottom: 1rem;
    padding: 0.75rem 0.9rem;
    border: 1px solid var(--danger);
    border-radius: 8px;
    background-color: var(--danger-bg);
    color: var(--danger);
    font-size: 0.85rem;
    line-height: 1.4;
}

.btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    padding: 0.65rem 1rem;
    font-size: 0.9rem;
    font-weight: 600;
    border-radius: 8px;
    border: none;
    cursor: pointer;
    transition: background-color 0.15s ease;
}

.btn-primary {
    background-color: var(--primary);
    color: white;
    width: 100%;
}

.btn-primary:hover {
    background-color: var(--primary-hover);
}

.btn-secondary {
    background-color: #e5e7eb;
    color: var(--text-main);
    font-size: 0.85rem;
    padding: 0.5rem 0.75rem;
}

.btn-secondary:hover {
    background-color: #d1d5db;
}

.btn-danger {
    background-color: var(--danger-bg);
    color: var(--danger);
    font-size: 0.75rem;
    padding: 0.25rem 0.5rem;
    border-radius: 4px;
}

.btn-danger:hover {
    background-color: #fca5a5;
}

.btn-warning {
    background-color: var(--warning-bg);
    color: var(--warning);
    font-size: 0.75rem;
    padding: 0.25rem 0.5rem;
    border-radius: 4px;
}

.btn-warning:hover {
    background-color: #fde047;
}

td .btn {
    margin-right: 0.25rem;
}

.modal {
    display: none;
    position: fixed;
    z-index: 1000;
    left: 0;
    top: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    align-items: center;
    justify-content: center;
    padding: 1rem;
}

.modal-content {
    background-color: var(--bg-card);
    border-radius: 12px;
    padding: 2rem;
    width: 100%;
    max-width: 500px;
    box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.2);
    position: relative;
    animation: slideDown 0.3s ease-out;
}

.close-btn {
    position: absolute;
    top: 1rem;
    right: 1.25rem;
    font-size: 1.5rem;
    font-weight: bold;
    color: var(--text-muted);
    cursor: pointer;
    transition: color 0.15s ease;
}

.close-btn:hover {
    color: var(--danger);
}

footer {
    background-color: #1f2937;
    color: #d1d5db;
    padding: 1rem;
    border-top: 1px solid #374151;
}

.footer-container {
    max-width: 1200px;
    margin: 0 auto;
}

footer h3 {
    font-size: 0.65rem;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 0.1em;
    color: #9ca3af;
    margin-bottom: 0.5rem;
}

.log-box {
    background-color: #000000;
    color: #34d399;
    font-family: monospace;
    font-size: 0.75rem;
    padding: 0.75rem;
    border-radius: 8px;
    height: 100px;
    overflow-y: auto;
    box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.6);
}

.clickable-row {
    cursor: pointer;
    transition: background-color 0.15s ease, transform 0.05s ease;
}

.clickable-row:hover {
    background-color: #f0f9ff !important;
}

.clickable-row:active {
    background-color: #e0f2fe !important;
}

.search-box-container {
    position: relative;
    display: inline-flex;
    align-items: center;
    max-width: 200px;
    width: 100%;
}

.search-box-container::before {
    content: "\1F50D";
    position: absolute;
    left: 0.65rem;
    font-size: 0.8rem;
    color: var(--text-muted);
    pointer-events: none;
}

.search-input {
    width: 100%;
    padding: 0.45rem 0.5rem 0.45rem 2rem; /* padding bên trái rộng để chừa chỗ cho kính lúp */
    border: 1px solid var(--border-color);
    border-radius: 8px;
    font-size: 0.85rem;
    outline: none;
    transition: border-color 0.15s ease;
}

.search-input:focus {
    border-color: var(--primary);
}

@media (max-width: 768px) {
    .search-box-container {
        max-width: 100% !important;
        width: 100% !important;
        margin-bottom: 0.5rem;
    }
}

@keyframes slideDown {
    from {
        transform: translateY(-20px);
        opacity: 0;
    }
    to {
        transform: translateY(0);
        opacity: 1;
    }
}

@media (max-width: 1024px) {
    .grid-layout {
        grid-template-columns: 1fr !important; /* Chuyển thành 1 cột dọc duy nhất */
    }

    header {
        padding: 1rem;
    }

    .header-container {
        flex-direction: column;
        gap: 0.5rem;
        text-align: center;
    }

    .nav-container {
        position: relative;
        margin-top: 0;
        display: flex;
        justify-content: space-between;
        align-items: center;
        background-color: var(--bg-card);
        border-bottom: 1px solid var(--border-color);
    }

    .menu-toggle {
        display: flex !important; /* Buộc hiển thị nút 3 gạch */
        position: relative;
        z-index: 1001;
        transition: transform .35s ease;
    }

    .menu-toggle.active {
        position: fixed !important;
        top: 1.5rem;
        left: 235px; /* Khoảng cách đặt nút X bên trong chiều rộng 280px của ngăn kéo */
        z-index: 2100; /* Nằm cao hơn cả hộp ngăn kéo */
        transform: translateX(12px);
    }

    .nav-tabs {
        display: flex !important; /* Buộc phải flex để hiển thị */
        flex-direction: column;
        position: fixed;
        top: 0;
        left: -280px; /* Giấu hoàn toàn hộp ngăn kéo sang lề trái ngoài màn hình */
        width: 280px; /* Độ rộng an toàn để chứa trọn độ dài của chữ */
        height: 100vh;
        background-color: var(--bg-card);
        box-shadow: 4px 0 15px rgba(0, 0, 0, 0.15);
        padding: 4.5rem 1.5rem 1.5rem 1.5rem; /* Khoảng cách phía trên rộng để chừa chỗ cho nút X */
        gap: 1.5rem;
        z-index: 2000; /* Đè lên trên toàn bộ trang web, bao gồm cả Header màu xanh */
        transition: left 0.3s ease-in-out; /* Hiệu ứng trượt êm ái */
        white-space: nowrap; /* Tuyệt đối ngăn chặn tiêu đề xuống hàng */
        overflow-x: hidden;
        border-bottom: none;
    }

    .nav-tabs.show {
        left: 0 !important;
    }

    .nav-link {
        padding: 0.5rem 0;
        border-bottom: none;
        width: 100%;
        white-space: nowrap; /* Tuyệt đối không cho chữ tự động xuống dòng */
        display: block;
    }

    .nav-link.active {
        border-bottom: none;
        color: var(--primary);
        font-weight: 700;
    }

    .menu-toggle.active .bar:nth-child(1) {
        transform: translateY(7px) rotate(45deg);
    }
    .menu-toggle.active .bar:nth-child(2) {
        opacity: 0;
    }
    .menu-toggle.active .bar:nth-child(3) {
        transform: translateY(-8px) rotate(-45deg);
    }

    .responsive-table,
    .responsive-table thead,
    .responsive-table tbody,
    .responsive-table th,
    .responsive-table td,
    .responsive-table tr {
        display: block; /* Hủy bỏ cấu trúc bảng, chuyển hết về dạng khối dọc */
    }

    .responsive-table thead {
        display: none !important;
    }

    .responsive-table tr {
        border: 1px solid var(--border-color);
        border-radius: 12px;
        margin-bottom: 1.25rem;
        padding: 1rem;
        background-color: var(--bg-card);
        box-shadow: 0 2px 4px rgba(0,0,0,0.02);
    }

    .responsive-table td {
        border: none;
        border-bottom: 1px dashed #f3f4f6; /* Đường gạch đứt mờ phân tách giữa các thuộc tính */
        padding: 0.75rem 0.5rem !important;
        text-align: right; /* Đẩy giá trị sang lề phải */
        position: relative;
        padding-left: 45% !important; /* Dành khoảng trống 45% bên trái cho nhãn */
        min-height: 42px;
        overflow: hidden;
    }

    .responsive-table td:last-child {
        border-bottom: none;
    }

    .responsive-table td::before {
        content: attr(data-label); /* Trích xuất nội dung từ thuộc tính data-label */
        position: absolute;
        left: 0.5rem;
        top: 0.75rem;
        width: 40%;
        text-align: left;
        font-weight: 700; /* Làm đậm nhãn tiêu đề */
        color: var(--text-muted);
    }
}

.inline-input {
    border: 1px solid var(--border-color);
    border-radius: 6px;
    padding: 4px 6px;
    font-size: 0.85rem;
    font-family: monospace;
    width: 100%;
    box-sizing: border-box;
    outline: none;
    background-color: #fafafa;
    transition: all 0.15s ease;
}

.inline-input:focus {
    border-color: var(--primary);
    background-color: #ffffff;
    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
}

.inline-input::-webkit-outer-spin-button,
.inline-input::-webkit-inner-spin-button {
    -webkit-appearance: none;
    margin: 0;
}
.inline-input[type=number] {
    -moz-appearance: textfield;
}

.header-actions {
    display: flex;
    gap: 0.5rem; /* Khoảng cách sát nhau tinh tế trên desktop */
    align-items: center;
    flex-wrap: wrap;
    justify-content: flex-end;
}

.header-actions .btn,
.header-actions a.btn {
    padding: 0.55rem 0.85rem;
    font-size: 0.85rem;
    border-radius: 6px;
    white-space: nowrap;
    height: 36px;
    box-sizing: border-box;
    text-decoration: none;
}

@media (max-width: 768px) {
    .card-header-flex {
        flex-direction: column;
        align-items: stretch !important;
        gap: 0.75rem;
    }

    .header-actions {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(110px, 1fr)); /* Chia lưới đều tăm tắp */
        gap: 0.5rem;
        width: 100%;
        justify-content: stretch;
    }

    .header-actions .btn,
    .header-actions a.btn {
        width: 100% !important;
        padding: 0.75rem 1rem !important; /* Phóng to vùng chạm trên điện thoại */
        height: 44px; /* Cao hơn giúp dễ bấm chạm */
        font-size: 0.85rem;
        display: flex;
        justify-content: center;
        align-items: center;
    }

    .search-box-container {
        max-width: 100% !important;
        width: 100% !important;
    }
}

--- src/main/resources/db/migration/V1__init_schema.sql ---

CREATE TABLE room (
    room_number VARCHAR(20) PRIMARY KEY,
    area DOUBLE,
    price DECIMAL(12,2) NOT NULL,
    current_renters INT DEFAULT 0,
    current_vehicles INT DEFAULT 0,
    renter_seq_counter INT DEFAULT 0,
    vehicle_seq_counter INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

CREATE TABLE renter (
    id VARCHAR(30) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    cccd_number VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(15) UNIQUE,
    dob DATE,
    room_number VARCHAR(20),
    CONSTRAINT fk_renter_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE vehicle (
    id VARCHAR(40) PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    vehicle_type VARCHAR(20),
    room_number VARCHAR(20),
    CONSTRAINT fk_vehicle_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    room_number VARCHAR(20) NULL UNIQUE,
    CONSTRAINT fk_account_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

CREATE TABLE room_seq_pool (
    room_number VARCHAR(20),
    seq_no INT,
    PRIMARY KEY (room_number, seq_no),
    CONSTRAINT fk_pool_room_seq FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE
);

CREATE TABLE room_vehicle_pool (
    room_number VARCHAR(20),
    seq_no INT,
    PRIMARY KEY (room_number, seq_no),
    CONSTRAINT fk_pool_room_vehicle FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE
);

CREATE TABLE utility_bill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    old_electricity INT DEFAULT 0,
    new_electricity INT DEFAULT 0,
    electricity_fee DECIMAL(12,2) NOT NULL DEFAULT 3500.00,
    water_fee DECIMAL(12,2) NOT NULL DEFAULT 15000.00,
    internet_fee DECIMAL(12,2) NOT NULL DEFAULT 100000.00,
    washing_machine_fee DECIMAL(12,2) NOT NULL DEFAULT 50000.00,
    other_fee DECIMAL(12,2) DEFAULT 0.00,
    room_price DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_utility_bill_room FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE,
    CONSTRAINT uq_room_month UNIQUE (room_number, billing_month)
);

--- src/main/resources/db/migration/V2__insert_sample_data.sql ---

INSERT INTO room (room_number, area, price, status) VALUES
('000', 25.0, 1800000.00, 'OCCUPIED'),
('001', 25.0, 2500000.00, 'OCCUPIED'),
('002', 25.0, 2500000.00, 'OCCUPIED'),
('003', 25.0, 2500000.00, 'OCCUPIED'),
('004', 25.0, 1500000.00, 'OCCUPIED'),
('P.lửng 3', 20.0, 1600000.00, 'OCCUPIED'),
('P.lửng 4', 20.0, 2300000.00, 'OCCUPIED'),
('P.lửng 5', 20.0, 2500000.00, 'OCCUPIED'),
('P.lửng 6', 20.0, 2200000.00, 'OCCUPIED'),
('P.lửng 7', 20.0, 2500000.00, 'OCCUPIED'),
('101', 25.0, 3500000.00, 'OCCUPIED'),
('102', 25.0, 2900000.00, 'OCCUPIED'),
('103', 30.0, 2600000.00, 'OCCUPIED'),
('104', 30.0, 2400000.00, 'OCCUPIED'),
('105', 35.0, 2600000.00, 'OCCUPIED'),
('106', 30.0, 2500000.00, 'OCCUPIED'),
('107', 25.0, 2000000.00, 'OCCUPIED'),
('201', 25.0, 3500000.00, 'OCCUPIED'),
('202', 25.0, 3500000.00, 'OCCUPIED'),
('203', 30.0, 2600000.00, 'OCCUPIED'),
('204', 30.0, 2600000.00, 'OCCUPIED'),
('205', 35.0, 2500000.00, 'OCCUPIED'),
('206', 30.0, 2400000.00, 'OCCUPIED'),
('207', 25.0, 2200000.00, 'OCCUPIED')
ON DUPLICATE KEY UPDATE price = price, status = status;

INSERT INTO utility_bill
(room_number, billing_month, old_electricity, new_electricity, electricity_fee, water_fee, internet_fee, washing_machine_fee, other_fee, room_price, total_amount)
VALUES
('000', '2026-07', 0, 0, 3500.00, 60000.00, 50000.00, 0.00, 30000.00, 1800000.00, 1940000.00),
('001', '2026-07', 13350, 13561, 3500.00, 120000.00, 80000.00, 0.00, 30000.00, 2500000.00, 3469000.00),
('002', '2026-07', 10828, 11008, 3500.00, 0.00, 80000.00, 0.00, 30000.00, 2500000.00, 3240000.00),
('003', '2026-07', 10448, 10610, 3500.00, 60000.00, 70000.00, 0.00, 30000.00, 2500000.00, 3227000.00),
('004', '2026-07', 1696, 1781, 3500.00, 60000.00, 70000.00, 0.00, 30000.00, 1500000.00, 1958000.00),
('P.lửng 3', '2026-07', 5775, 5835, 3500.00, 60000.00, 70000.00, 0.00, 30000.00, 1600000.00, 1970000.00),
('P.lửng 4', '2026-07', 2308, 2440, 3500.00, 120000.00, 50000.00, 0.00, 30000.00, 2300000.00, 2962000.00),
('P.lửng 5', '2026-07', 10521, 10521, 3500.00, 120000.00, 70000.00, 0.00, 30000.00, 2500000.00, 2720000.00),
('P.lửng 6', '2026-07', 3212, 3249, 3500.00, 120000.00, 50000.00, 0.00, 30000.00, 2200000.00, 2530000.00),
('P.lửng 7', '2026-07', 11070, 11185, 3500.00, 120000.00, 60000.00, 0.00, 30000.00, 2500000.00, 3113000.00),
('101', '2026-07', 6510, 6691, 3500.00, 180000.00, 70000.00, 150000.00, 30000.00, 3500000.00, 4564000.00),
('102', '2026-07', 3856, 3990, 3500.00, 240000.00, 70000.00, 0.00, 30000.00, 2900000.00, 3709000.00),
('103', '2026-07', 15896, 16114, 3500.00, 120000.00, 70000.00, 0.00, 30000.00, 2600000.00, 3583000.00),
('104', '2026-07', 14694, 14705, 3500.00, 60000.00, 80000.00, 0.00, 30000.00, 2400000.00, 2609000.00),
('105', '2026-07', 8608, 8805, 3500.00, 60000.00, 35000.00, 75000.00, 15000.00, 2600000.00, 3475000.00),
('106', '2026-07', 8152, 8201, 3500.00, 60000.00, 80000.00, 0.00, 30000.00, 2500000.00, 2842000.00),
('107', '2026-07', 30886, 30886, 3500.00, 120000.00, 70000.00, 100000.00, 30000.00, 2000000.00, 2320000.00),
('201', '2026-07', 15396, 15519, 3500.00, 60000.00, 80000.00, 100000.00, 30000.00, 3500000.00, 4201000.00),
('202', '2026-07', 13331, 13473, 3500.00, 180000.00, 70000.00, 0.00, 30000.00, 3500000.00, 4277000.00),
('203', '2026-07', 17672, 17927, 3500.00, 180000.00, 70000.00, 0.00, 30000.00, 2600000.00, 3773000.00),
('204', '2026-07', 8878, 8997, 3500.00, 120000.00, 70000.00, 100000.00, 30000.00, 2600000.00, 3337000.00),
('205', '2026-07', 9848, 9950, 3500.00, 60000.00, 70000.00, 0.00, 30000.00, 2500000.00, 3017000.00),
('206', '2026-07', 7668, 7985, 3500.00, 60000.00, 70000.00, 0.00, 30000.00, 2400000.00, 3670000.00),
('207', '2026-07', 8540, 8655, 3500.00, 120000.00, 50000.00, 0.00, 30000.00, 2200000.00, 2803000.00)
ON DUPLICATE KEY UPDATE
    old_electricity = old_electricity,
    new_electricity = new_electricity,
    total_amount = total_amount;

INSERT INTO renter (id, full_name, cccd_number, phone, room_number) VALUES
('001-1', 'Nguyễn Ghi Na',          '012345678910', '0919617330', '001'),
('003-1', 'Nguyễn Thị Bảo Trâm',   '012345678911', '0888942292', '003'),
('104-1', 'Ngô Ngọc Thảo',          '012345678912', '0932682770', '104'),
('201-1', 'Thái Thị Việt Trinh',    '012345678913', '0968351843', '201'),
('202-1', 'Nguyễn Thị A Liễu',     '012345678914', '0901000202', '202'),
('203-1', 'Trần Minh Đức',          '012345678915', '0983772224', '203'),
('204-1', 'Hoàng Dương Thanh Duy', '012345678916', '0901000204', '204'),
('205-1', 'Phòng 205 (Đại diện)',   '012345678917', '0565192702', '205')
ON DUPLICATE KEY UPDATE full_name = full_name, phone = phone;

INSERT INTO renter (id, full_name, cccd_number, phone, dob, room_number) VALUES
('205-2', 'Pham Minh D', '012345678904', '0904567890', '1996-12-01', '205'),
('205-3', 'Hoang Thi E', '012345678905', '0905678901', '1998-03-25', '205')
ON DUPLICATE KEY UPDATE full_name = full_name, phone = phone;

UPDATE room SET current_renters = 1, renter_seq_counter = 1 WHERE room_number IN ('001', '003', '104', '201', '202', '203', '204');
UPDATE room SET current_renters = 3, renter_seq_counter = 3 WHERE room_number = '205';

INSERT INTO vehicle (id, plate_number, vehicle_type, room_number) VALUES
('101-1', '29A-11111', 'Yamaha Exciter', '101'),
('101-2', '29A-22222', 'Honda Vision',   '101')
ON DUPLICATE KEY UPDATE plate_number = plate_number;

UPDATE room SET current_vehicles = 2, vehicle_seq_counter = 2 WHERE room_number = '101';

INSERT INTO account (username, password, role, room_number) VALUES
('admin',      '$2a$12$3z6ZG/2mteElbaAgV34KMuReX1Joi.tAG44tg4EXYj1z32La0fuQy', 'ADMIN',  NULL),
('nguyenvana', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'RENTER', '101'),
('tranthib',   '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'RENTER', '102')
ON DUPLICATE KEY UPDATE password = password;

--- src/main/resources/db/migration/V3__create_payment_table.sql ---

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20),
    amount DECIMAL(12,2) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    payment_date DATETIME NOT NULL,
    status VARCHAR(20) DEFAULT 'PAID',
    transaction_id VARCHAR(50) NOT NULL UNIQUE,
    CONSTRAINT fk_payment_room FOREIGN KEY (room_number) REFERENCES room(room_number)
);

--- src/main/resources/db/migration/V4__add_content_to_payment.sql ---

ALTER TABLE payment ADD COLUMN IF NOT EXISTS content VARCHAR(255);

--- src/main/resources/db/migration/V5__create_electric_meter_readings.sql ---

CREATE TABLE electric_meter_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) NOT NULL,
    billing_month VARCHAR(7) NOT NULL,
    meter_value INT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    public_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_meter_room FOREIGN KEY (room_number) REFERENCES room(room_number) ON DELETE CASCADE,
    CONSTRAINT uq_meter_room_month UNIQUE (room_number, billing_month)
);

--- src/main/resources/db/migration/V6__add_performance_indexes.sql ---

CREATE INDEX idx_payment_billing_month ON payment(billing_month);
CREATE INDEX idx_payment_room_month ON payment(room_number, billing_month);
CREATE INDEX idx_utility_bill_month ON utility_bill(billing_month);
CREATE INDEX idx_meter_month ON electric_meter_readings(billing_month);
CREATE INDEX idx_renter_room ON renter(room_number);
CREATE INDEX idx_vehicle_room ON vehicle(room_number);

--- src/main/java/com/hung/roomrental/RoomrentalApplication.java ---

package com.hung.roomrental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RoomrentalApplication {

	public static void main(String[] args) {
		System.out.println("DB_URL = " + System.getenv("DB_URL"));
    	System.out.println("DB_USERNAME = " + System.getenv("DB_USERNAME"));
		SpringApplication.run(RoomrentalApplication.class, args);
	}

}


--- src/main/java/com/hung/roomrental/service/ElectricMeterService.java ---

package com.hung.roomrental.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.repository.ElectricMeterReadingRepository;
import com.hung.roomrental.repository.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ElectricMeterService {

    private final ElectricMeterReadingRepository meterReadingRepository;
    private final RoomRepository roomRepository;
    private final Cloudinary cloudinary;
    private final RestClient restClient = RestClient.create();

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public ElectricMeterService(
            ElectricMeterReadingRepository meterReadingRepository,
            RoomRepository roomRepository,
            Cloudinary cloudinary
    ) {
        this.meterReadingRepository = meterReadingRepository;
        this.roomRepository = roomRepository;
        this.cloudinary = cloudinary;
    }

    @Transactional
    public ElectricMeterReading saveMonthlyReading(
            String roomNumber,
            String billingMonth,
            Integer meterValue,
            MultipartFile imageFile
    ) throws IOException {
        if (!roomRepository.existsById(roomNumber)) {
            throw new EntityNotFoundException("Không tìm thấy phòng: " + roomNumber);
        }

        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                imageFile.getBytes(),
                ObjectUtils.asMap(
                        "folder", "roomrental/electric-meters/" + roomNumber,
                        "public_id", billingMonth + "_" + System.currentTimeMillis(),
                        "resource_type", "image"
                )
        );
        String imageUrl = uploadResult.get("secure_url").toString();
        String publicId = uploadResult.get("public_id").toString();

        ElectricMeterReading reading = meterReadingRepository
                .findByRoomNumberAndBillingMonth(roomNumber, billingMonth)
                .orElseGet(ElectricMeterReading::new);

        if (reading.getPublicId() != null && !reading.getPublicId().isBlank()) {
            try {
                cloudinary.uploader().destroy(reading.getPublicId(), ObjectUtils.emptyMap());
            } catch (Exception ignored) {
            }
        }

        reading.setRoomNumber(roomNumber);
        reading.setBillingMonth(billingMonth);
        reading.setMeterValue(meterValue);
        reading.setImageUrl(imageUrl);
        reading.setPublicId(publicId);

        return meterReadingRepository.save(reading);
    }

    public List<ElectricMeterReading> getHistoryByRoom(String roomNumber) {
        return meterReadingRepository.findByRoomNumberOrderByBillingMonthDesc(roomNumber);
    }

    public ElectricMeterReading getByRoomAndMonth(String roomNumber, String billingMonth) {
        return meterReadingRepository.findByRoomNumberAndBillingMonth(roomNumber, billingMonth)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Chưa có dữ liệu đồng hồ điện phòng " + roomNumber + " kỳ " + billingMonth
                ));
    }

    public Integer recognizeMeterValueWithRetry(MultipartFile imageFile, Integer oldValue, int maxDiff) throws IOException {
        if (geminiApiKey == null || geminiApiKey.isBlank() || geminiApiKey.contains("DÁN_API_KEY")) {
            throw new IllegalStateException("Chưa cấu hình gemini.api.key trong application.properties");
        }

        int maxRetries = 5;
        byte[] imageBytes = imageFile.getBytes();
        String mimeType = imageFile.getContentType() != null ? imageFile.getContentType() : "image/jpeg";

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            double temperature = (attempt == 1) ? 0.0 : 0.25;
            Integer candidate = callGeminiVision(imageBytes, mimeType, oldValue, maxDiff, temperature);

            if (candidate != null) {
                if (oldValue == null) {
                    return candidate;
                }
                int diff = candidate - oldValue;
                if (diff >= 0 && diff <= maxDiff) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private Integer callGeminiVision(byte[] imageBytes, String mimeType, Integer oldValue, int maxDiff, double temperature) {
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);

        String rangeHint = (oldValue != null)
                ? String.format("Lưu ý quan trọng: Chỉ số tháng trước là %d kWh, nên chỉ số hợp lệ lần này thường nằm trong khoảng từ %d đến %d.", oldValue, oldValue, oldValue + maxDiff)
                : "";

        String prompt = """
                Quan sát dãy số cơ học nằm ngay bên trái chữ 'kWh' trên mặt công-tơ điện.
                Dãy số này chia làm 2 phần:
                - whiteDigits: Các ô nền đen chữ TRẮNG nằm bên trái (thường là 5 chữ số).
                - redDigit: 1 ô duy nhất ngoài cùng bên phải có chữ số MÀU ĐỎ hoặc khung viền đỏ (hàng 1/10).
                %s

                Trả về đúng định dạng JSON sau (không markdown, không giải thích):
                {"whiteDigits": "03482", "redDigit": "5"}

                Nếu không đọc rõ dãy số kWh, trả về:
                {"whiteDigits": null, "redDigit": null}
                """.formatted(rangeHint);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt),
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", base64Image
                                ))
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", temperature,
                        "response_mime_type", "application/json"
                )
        );

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + geminiApiKey;

        try {
            String rawResponse = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            if (rawResponse == null || rawResponse.isBlank()) return null;

            Pattern pattern = Pattern.compile("\\\\\"whiteDigits\\\\\"\\s*:\\s*\\\\\"(\\d+)\\\\\"|\"whiteDigits\"\\s*:\\s*\"(\\d+)\"");
            Matcher matcher = pattern.matcher(rawResponse);

            if (matcher.find()) {
                String val = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
                return Integer.parseInt(val);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    public List<ElectricMeterReading> getByMonth(String billingMonth) {
        return meterReadingRepository.findByBillingMonth(billingMonth);
    }
}

--- src/main/java/com/hung/roomrental/service/RoomSequenceService.java ---

package com.hung.roomrental.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomSequenceService {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public String allocateRenterIdAndIncrement(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Số phòng không được để trống");
        }
        int nextSeq = getNextRenterSeq(roomNumber);
        em.createNativeQuery("UPDATE room SET current_renters = COALESCE(current_renters, 0) + 1 WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
        return roomNumber + "-" + nextSeq;
    }

    @Transactional
    public void releaseRenterIdAndDecrement(String renterId, String roomNumber) {
        if (roomNumber == null || renterId == null) return;
        int seqNo = extractSeq(renterId);
        if (seqNo > 0) {
            em.createNativeQuery("INSERT IGNORE INTO room_seq_pool (room_number, seq_no) VALUES (:room, :seq)")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", seqNo)
                    .executeUpdate();
        }
        em.createNativeQuery("UPDATE room SET current_renters = GREATEST(0, COALESCE(current_renters, 0) - 1) WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
    }

    @Transactional
    public String moveRenterRoom(String oldId, String oldRoom, String newRoom) {
        if (java.util.Objects.equals(oldRoom, newRoom)) {
            return oldId;
        }
        if (oldRoom != null) {
            releaseRenterIdAndDecrement(oldId, oldRoom);
        }
        if (newRoom != null) {
            return allocateRenterIdAndIncrement(newRoom);
        }
        return oldId;
    }

    @Transactional
    public String allocateVehicleIdAndIncrement(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Số phòng không được để trống");
        }
        int nextSeq = getNextVehicleSeq(roomNumber);
        em.createNativeQuery("UPDATE room SET current_vehicles = COALESCE(current_vehicles, 0) + 1 WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
        return roomNumber + "-" + nextSeq;
    }

    @Transactional
    public void releaseVehicleIdAndDecrement(String vehicleId, String roomNumber) {
        if (roomNumber == null || vehicleId == null) return;
        int seqNo = extractSeq(vehicleId);
        if (seqNo > 0) {
            em.createNativeQuery("INSERT IGNORE INTO room_vehicle_pool (room_number, seq_no) VALUES (:room, :seq)")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", seqNo)
                    .executeUpdate();
        }
        em.createNativeQuery("UPDATE room SET current_vehicles = GREATEST(0, COALESCE(current_vehicles, 0) - 1) WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
    }

    @Transactional
    public String moveVehicleRoom(String oldId, String oldRoom, String newRoom) {
        if (java.util.Objects.equals(oldRoom, newRoom)) {
            return oldId;
        }
        if (oldRoom != null) {
            releaseVehicleIdAndDecrement(oldId, oldRoom);
        }
        if (newRoom != null) {
            return allocateVehicleIdAndIncrement(newRoom);
        }
        return oldId;
    }

    private int getNextRenterSeq(String roomNumber) {
        List<?> pool = em.createNativeQuery(
                        "SELECT MIN(seq_no) FROM room_seq_pool WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getResultList();

        if (!pool.isEmpty() && pool.get(0) != null) {
            int nextSeq = ((Number) pool.get(0)).intValue();
            em.createNativeQuery("DELETE FROM room_seq_pool WHERE room_number = :room AND seq_no = :seq")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", nextSeq)
                    .executeUpdate();
            return nextSeq;
        }

        Number counter = (Number) em.createNativeQuery(
                        "SELECT COALESCE(renter_seq_counter, 0) + 1 FROM room WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getSingleResult();
        int nextSeq = counter.intValue();
        em.createNativeQuery("UPDATE room SET renter_seq_counter = :seq WHERE room_number = :room")
                .setParameter("seq", nextSeq)
                .setParameter("room", roomNumber)
                .executeUpdate();
        return nextSeq;
    }

    private int getNextVehicleSeq(String roomNumber) {
        List<?> pool = em.createNativeQuery(
                        "SELECT MIN(seq_no) FROM room_vehicle_pool WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getResultList();

        if (!pool.isEmpty() && pool.get(0) != null) {
            int nextSeq = ((Number) pool.get(0)).intValue();
            em.createNativeQuery("DELETE FROM room_vehicle_pool WHERE room_number = :room AND seq_no = :seq")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", nextSeq)
                    .executeUpdate();
            return nextSeq;
        }

        Number counter = (Number) em.createNativeQuery(
                        "SELECT COALESCE(vehicle_seq_counter, 0) + 1 FROM room WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getSingleResult();
        int nextSeq = counter.intValue();
        em.createNativeQuery("UPDATE room SET vehicle_seq_counter = :seq WHERE room_number = :room")
                .setParameter("seq", nextSeq)
                .setParameter("room", roomNumber)
                .executeUpdate();
        return nextSeq;
    }

    private int extractSeq(String id) {
        int idx = id.lastIndexOf('-');
        if (idx == -1 || idx == id.length() - 1) return -1;
        try {
            return Integer.parseInt(id.substring(idx + 1));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

--- src/main/java/com/hung/roomrental/repository/accountRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.account;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface accountRepository extends JpaRepository<account, Long> {

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<account> findAll();

    Optional<account> findByUsername(String username);

    Optional<account> findByRoomRoomNumber(String roomNumber);
}

--- src/main/java/com/hung/roomrental/repository/ElectricMeterReadingRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.ElectricMeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ElectricMeterReadingRepository extends JpaRepository<ElectricMeterReading, Long> {
    Optional<ElectricMeterReading> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);
    List<ElectricMeterReading> findByRoomNumberOrderByBillingMonthDesc(String roomNumber);
    List<ElectricMeterReading> findByBillingMonth(String billingMonth);
}

--- src/main/java/com/hung/roomrental/repository/paymentRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface paymentRepository extends JpaRepository<payment, Long> {
    Optional<payment> findByTransactionId(String transactionId);
    List<payment> findByBillingMonth(String billingMonth);
    List<payment> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);
}

--- src/main/java/com/hung/roomrental/repository/renterRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.renter;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface renterRepository extends JpaRepository<renter, String> {

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<renter> findAll();

    Optional<renter> findByCccdNumber(String cccdNumber);

    List<renter> findByRoomRoomNumber(String roomNumber);

    @Query("SELECT COUNT(r) FROM renter r WHERE r.room.roomNumber = :roomNumber")
    long countRentersInRoom(@Param("roomNumber") String roomNumber);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (full_name, cccd_number, phone, dob, room_number) VALUES (:fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
        @Param("fullName") String fullName,
        @Param("cccdNumber") String cccdNumber,
        @Param("phone") String phone,
        @Param("dob") String dob,
        @Param("roomNumber") String roomNumber
    );

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (id, full_name, cccd_number, phone, dob, room_number) VALUES (:id, :fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
        @Param("id") String id,
        @Param("fullName") String fullName,
        @Param("cccdNumber") String cccdNumber,
        @Param("phone") String phone,
        @Param("dob") String dob,
        @Param("roomNumber") String roomNumber
    );
}


--- src/main/java/com/hung/roomrental/repository/RoomRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.roomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<room, String> {
    Optional<room> findByRoomNumber(String roomNumber);

    List<room> findByStatus(roomStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE room r SET r.status = :status WHERE r.roomNumber = :roomNumber")
    void updateRoomStatus(@Param("roomNumber") String roomNumber, @Param("status") roomStatus status);
}

--- src/main/java/com/hung/roomrental/repository/utilityBillRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.utilityBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface utilityBillRepository extends JpaRepository<utilityBill, Long> {
    Optional<utilityBill> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);
    List<utilityBill> findByBillingMonth(String billingMonth);
}

--- src/main/java/com/hung/roomrental/repository/vehicleRepository.java ---

package com.hung.roomrental.repository;

import com.hung.roomrental.entity.vehicle;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface vehicleRepository extends JpaRepository<vehicle, String> {
    Optional<vehicle> findByPlateNumber(String plateNumber);

    List<vehicle> findByRoomRoomNumber(String roomNumber);
    @Override
    @EntityGraph(attributePaths = {"room"})
    List<vehicle> findAll();
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO vehicle (id, plate_number, vehicle_type, room_number) VALUES (:id, :plateNumber, :vehicleType, :roomNumber)", nativeQuery = true)
    void insertVehicleNative(
        @Param("id") String id,
        @Param("plateNumber") String plateNumber,
        @Param("vehicleType") String vehicleType,
        @Param("roomNumber") String roomNumber
    );
}

--- src/main/java/com/hung/roomrental/entity/account.java ---

package com.hung.roomrental.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @JsonIgnore
    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private role role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_number")
    @JsonIgnoreProperties({"renters", "account", "hibernateLazyInitializer", "handler"})
    private room room;

    @Transient
    @JsonIgnore
    private String roomNumber;

    @JsonProperty("roomNumber")
    public String getRoomNumber() {
        return room != null ? room.getRoomNumber() : roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}

--- src/main/java/com/hung/roomrental/entity/ElectricMeterReading.java ---

package com.hung.roomrental.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "electric_meter_readings",
    uniqueConstraints = @UniqueConstraint(name = "uq_meter_room_month", columnNames = {"room_number", "billing_month"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ElectricMeterReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    @Column(name = "billing_month", nullable = false, length = 7)
    private String billingMonth; // Ví dụ: "2026-12"

    @Column(name = "meter_value", nullable = false)
    private Integer meterValue;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "public_id")
    private String publicId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

--- src/main/java/com/hung/roomrental/entity/payment.java ---

package com.hung.roomrental.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = true, length = 20)
    private String roomNumber;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "billing_month", nullable = false, length = 7)
    private String billingMonth;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "transaction_id", nullable = false, unique = true, length = 50)
    private String transactionId;

    @Column(name = "content", length = 255)
    private String content;
}

--- src/main/java/com/hung/roomrental/entity/renter.java ---

package com.hung.roomrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "renter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class renter {

    @Id
    @Column(name = "id", nullable = false, unique = true, length = 30)
    private String id;

    @NotBlank(message = "Tên khách thuê không được để trống")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "CCCD không được để trống")
    @Column(name = "cccd_number", nullable = false, unique = true, length = 20)
    private String cccdNumber;

    @Column(name = "phone", length = 15, unique = true)
    private String phone;

    @Column(name = "dob")
    private LocalDate dob;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_number")
    private room room;

    @Transient
    @JsonIgnore
    private String roomNumber;

    @JsonProperty("roomNumber")
    public String getRoomNumber() {
        return room != null ? room.getRoomNumber() : roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }


}

--- src/main/java/com/hung/roomrental/entity/role.java ---

package com.hung.roomrental.entity;

public enum role {
    ADMIN,
    RENTER
}


--- src/main/java/com/hung/roomrental/entity/room.java ---

package com.hung.roomrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class room {

    @Id
    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    @Column(name = "area")
    private Double area;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "current_renters")
    private Integer currentRenters;

    @Column(name = "current_vehicles")
    private Integer currentVehicles;

    @Column(name = "renter_seq_counter")
    private Integer renterSeqCounter;

    @Column(name = "vehicle_seq_counter")
    private Integer vehicleSeqCounter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private roomStatus status;

    @OneToMany(mappedBy = "room")
    @JsonIgnore //Ngắt hoàn toàn vòng lặp từ room sang renter - tránh lặp lại vô hạn
    private List<renter> renters = new ArrayList<>();

    @OneToOne(mappedBy = "room")
    @JsonIgnore
    private account account;
}

--- src/main/java/com/hung/roomrental/entity/roomStatus.java ---

package com.hung.roomrental.entity;

public enum roomStatus {
    AVAILABLE,   // phòng còn trống
    OCCUPIED,    // phòng đã có người ở
    MAINTENANCE  // phòng đang sửa chữa, không cho thuê
}

--- src/main/java/com/hung/roomrental/entity/utilityBill.java ---

package com.hung.roomrental.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "utility_bill")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class utilityBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_number", nullable = false, length = 20)
    private String roomNumber;

    @Column(name = "billing_month", nullable = false, length = 7)
    private String billingMonth;

    @Column(name = "old_electricity")
    private Integer oldElectricity;

    @Column(name = "new_electricity")
    private Integer newElectricity;

    @Column(name = "electricity_fee", nullable = false)
    private BigDecimal electricityFee; // Đơn giá điện (mặc định: 3500.00)

    @Column(name = "water_fee", nullable = false)
    private BigDecimal waterFee; // Tiền nước khoán cố định (mặc định: 15000.00)

    @Column(name = "internet_fee", nullable = false)
    private BigDecimal internetFee;

    @Column(name = "washing_machine_fee", nullable = false)
    private BigDecimal washingMachineFee;

    @Column(name = "other_fee")
    private BigDecimal otherFee;

    @Column(name = "room_price", nullable = false)
    private BigDecimal roomPrice;

    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @PrePersist
    @PreUpdate
    public void calculateTotalAmount() {
        int oldElec = oldElectricity != null ? oldElectricity : 0;
        int newElec = newElectricity != null ? newElectricity : 0;

        BigDecimal elecUsage = BigDecimal.valueOf(Math.max(0, newElec - oldElec));
        BigDecimal elecCost = elecUsage.multiply(electricityFee != null ? electricityFee : BigDecimal.ZERO);

        BigDecimal water = waterFee != null ? waterFee : BigDecimal.ZERO;
        BigDecimal rent = roomPrice != null ? roomPrice : BigDecimal.ZERO;
        BigDecimal internet = internetFee != null ? internetFee : BigDecimal.ZERO;
        BigDecimal wash = washingMachineFee != null ? washingMachineFee : BigDecimal.ZERO;
        BigDecimal other = otherFee != null ? otherFee : BigDecimal.ZERO;

        this.totalAmount = rent.add(elecCost).add(water).add(internet).add(wash).add(other);
    }
}

--- src/main/java/com/hung/roomrental/entity/vehicle.java ---

package com.hung.roomrental.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vehicle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class vehicle {

    @Id
    @Column(name = "id", nullable = false, unique = true, length = 40)
    private String id;

    @Column(name = "plate_number", nullable = false, unique = true, length = 20)
    private String plateNumber;

    @Column(name = "vehicle_type", length = 20)
    private String vehicleType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_number")
    @JsonIgnoreProperties({"renters", "hibernateLazyInitializer", "handler"})
    private room room;

    @Transient
    @JsonIgnore
    private String roomNumber;

    @JsonProperty("roomNumber")
    public String getRoomNumber() {
        return room != null ? room.getRoomNumber() : roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}

--- src/main/java/com/hung/roomrental/dto/sepayWebhookRequest.java ---

package com.hung.roomrental.dto;

import lombok.Data;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class sepayWebhookRequest {
    private Long id;                // ID giao dịch duy nhất của SePay
    private String gateway;         // Cổng thanh toán (Ví dụ: OCB)
    private String transactionDate; // Ngày giao dịch dạng chuỗi "YYYY-MM-DD HH:mm:ss"
    private BigDecimal transferAmount;      // Số tiền giao dịch
    private String content;         // Nội dung chuyển khoản thô
    private String subAccount;      // Số tài khoản ảo nhận tiền (Nếu có)
    private String referenceCode;   // Mã tham chiếu của Ngân hàng
}

--- src/main/java/com/hung/roomrental/dto/SyncPushRequest.java ---

package com.hung.roomrental.dto;

import com.hung.roomrental.entity.payment;
import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.utilityBill;
import com.hung.roomrental.entity.vehicle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncPushRequest {

    private List<room> rooms = new ArrayList<>();
    private List<renter> renters = new ArrayList<>();
    private List<vehicle> vehicles = new ArrayList<>();
    private List<utilityBill> utilityBills = new ArrayList<>();
    private List<payment> payments = new ArrayList<>();

    private DeletedRecords deleted = new DeletedRecords();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeletedRecords {
        private List<String> roomNumbers = new ArrayList<>();
        private List<String> renterIds = new ArrayList<>();
        private List<String> vehicleIds = new ArrayList<>();
        private List<Long> utilityBillIds = new ArrayList<>();
        private List<Long> paymentIds = new ArrayList<>();
    }
}

--- src/main/java/com/hung/roomrental/controller/accountController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.account;
import com.hung.roomrental.entity.role;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.accountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class accountController {

    @Autowired
    private accountRepository accountRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public List<account> getAllAccounts() {
        return accountRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createAccount(@RequestBody Map<String, Object> payload) {
        String username = (String) payload.get("username");
        String password = (String) payload.get("password");
        String roleStr = (String) payload.get("role");
        String roomNumber = (String) payload.get("roomNumber");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Tên đăng nhập và mật khẩu không được để trống.");
        }

        account newAccount = new account();
        newAccount.setUsername(username.trim());
        newAccount.setPassword(passwordEncoder.encode(password));
        newAccount.setRole(role.valueOf(roleStr));

        if (roomNumber != null && !roomNumber.isBlank()) {
            room r = roomRepo.findById(roomNumber.trim()).orElse(null);
            if (r == null) {
                return ResponseEntity.badRequest().body("Phòng " + roomNumber + " không tồn tại!");
            }
            newAccount.setRoom(r);
            newAccount.setRoomNumber(r.getRoomNumber());
        } else {
            newAccount.setRoom(null);
        }

        return ResponseEntity.ok(accountRepo.save(newAccount));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAccount(@PathVariable Long id) {
        return accountRepo.findById(id).map(acc -> {
            accountRepo.delete(acc);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAccount(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {

        return accountRepo.findById(id).map(acc -> {
            acc.setUsername(((String) payload.get("username")).trim());

            String password = (String) payload.get("password");
            if (password != null && !password.isBlank()) {
                acc.setPassword(passwordEncoder.encode(password));
            }

            acc.setRole(role.valueOf((String) payload.get("role")));

            String roomNumber = (String) payload.get("roomNumber");
            if (roomNumber != null && !roomNumber.isBlank()) {
                room r = roomRepo.findById(roomNumber.trim()).orElse(null);
                if (r == null) {
                    return ResponseEntity.badRequest().body("Phòng " + roomNumber + " không tồn tại!");
                }
                acc.setRoom(r);
                acc.setRoomNumber(r.getRoomNumber());
            } else {
                acc.setRoom(null);
                acc.setRoomNumber(null);
            }

            return ResponseEntity.ok(accountRepo.save(acc));
        }).orElse(ResponseEntity.notFound().build());
    }
}

--- src/main/java/com/hung/roomrental/controller/ElectricMeterController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.service.ElectricMeterService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.hung.roomrental.repository.ElectricMeterReadingRepository;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms/{roomNumber}/electric-meters")
@RequiredArgsConstructor
public class ElectricMeterController {

    private final ElectricMeterService electricMeterService;

    @CacheEvict(value = "utilityBoard", allEntries = true)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMeterReading(
            @PathVariable String roomNumber,
            @RequestParam("billingMonth") String billingMonth,
            @RequestParam("meterValue") Integer meterValue,
            @RequestParam("image") MultipartFile image
    ) {
        if (image == null || image.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng đính kèm ảnh đồng hồ điện"));
        }
        try {
            ElectricMeterReading saved = electricMeterService.saveMonthlyReading(
                    roomNumber, billingMonth, meterValue, image
            );
            return ResponseEntity.ok(saved);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Lỗi upload ảnh lên Cloudinary: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/ai-recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> recognizeMeterImage(
            @PathVariable String roomNumber,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "oldValue", required = false) Integer oldValue,
            @RequestParam(value = "maxDiff", defaultValue = "2000") Integer maxDiff
    ) {
        if (image == null || image.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng chọn ảnh đồng hồ điện"));
        }
        try {
            Integer meterValue = electricMeterService.recognizeMeterValueWithRetry(image, oldValue, maxDiff);
            if (meterValue == null) {
                return ResponseEntity.ok(Map.of(
                        "meterValue", "",
                        "message", "Không nhận ra chỉ số hợp lệ sau 5 lần thử, vui lòng nhập tay"
                ));
            }
            return ResponseEntity.ok(Map.of("meterValue", meterValue));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Lỗi AI nhận diện: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getRoomMeterHistory(@PathVariable String roomNumber) {
        return ResponseEntity.ok(electricMeterService.getHistoryByRoom(roomNumber));
    }

    @GetMapping("/{billingMonth}")
    public ResponseEntity<?> getRoomMeterByMonth(
            @PathVariable String roomNumber,
            @PathVariable String billingMonth
    ) {
        try {
            return ResponseEntity.ok(electricMeterService.getByRoomAndMonth(roomNumber, billingMonth));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

}

--- src/main/java/com/hung/roomrental/controller/pingController.java ---

package com.hung.roomrental.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ping")
public class pingController {

    @GetMapping
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }
}

--- src/main/java/com/hung/roomrental/controller/renterController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.roomStatus;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/renters")
public class renterController {

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    public List<renter> getAllRenters() {
        List<renter> renters = renterRepo.findAll();
        for (renter r : renters) {
            if (r.getRoom() != null) {
                r.setRoomNumber(r.getRoom().getRoomNumber());
            }
        }
        return renters;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createRenter(@RequestBody renter newRenter) {
        try {
            String targetRoomNumber = null;
            if (newRenter.getRoomNumber() != null && !newRenter.getRoomNumber().isBlank()) {
                targetRoomNumber = newRenter.getRoomNumber().trim();
            } else if (newRenter.getRoom() != null && newRenter.getRoom().getRoomNumber() != null) {
                targetRoomNumber = newRenter.getRoom().getRoomNumber().trim();
            }

            if (targetRoomNumber == null || targetRoomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp số phòng của khách thuê.");
            }

            room existingRoom = roomRepo.findById(targetRoomNumber).orElse(null);
            if (existingRoom == null) {
                return ResponseEntity.badRequest().body("Phòng trọ mang số " + targetRoomNumber + " không tồn tại!");
            }

            String generatedId = roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber);

            renter entity = new renter();
            entity.setId(generatedId);
            entity.setFullName(newRenter.getFullName() != null ? newRenter.getFullName().trim() : null);
            entity.setCccdNumber(newRenter.getCccdNumber() != null ? newRenter.getCccdNumber().trim() : null);
            entity.setPhone(newRenter.getPhone() != null && !newRenter.getPhone().isBlank() ? newRenter.getPhone().trim() : null);
            entity.setDob(newRenter.getDob());
            entity.setRoom(existingRoom);
            entity.setRoomNumber(targetRoomNumber);

            renter savedRenter = renterRepo.saveAndFlush(entity);

            if (existingRoom.getStatus() == roomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(targetRoomNumber, roomStatus.OCCUPIED);
                existingRoom.setStatus(roomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedRenter);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteRenter(@PathVariable String id) {
        return renterRepo.findById(id).map(r -> {
            String roomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;

            renterRepo.delete(r);
            renterRepo.flush();

            roomSequenceService.releaseRenterIdAndDecrement(id, roomNumber);

            if (roomNumber != null) {
                long remainingRenters = renterRepo.countRentersInRoom(roomNumber);
                if (remainingRenters == 0) {
                    roomRepo.updateRoomStatus(roomNumber, roomStatus.AVAILABLE);
                }
            }

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateRenter(
            @PathVariable String id,
            @RequestBody renter updated) {
        try {
            renter r = renterRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách thuê."));

            String oldRoomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;
            String newRoomNumber = (updated.getRoomNumber() != null && !updated.getRoomNumber().isBlank())
                    ? updated.getRoomNumber().trim()
                    : oldRoomNumber;

            if (Objects.equals(oldRoomNumber, newRoomNumber)) {
                r.setFullName(updated.getFullName());
                r.setPhone(updated.getPhone());
                if (updated.getDob() != null) {
                    r.setDob(updated.getDob());
                }
                return ResponseEntity.ok(renterRepo.saveAndFlush(r));
            }

            room targetRoom = roomRepo.findById(newRoomNumber)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng " + newRoomNumber));

            String newId = roomSequenceService.moveRenterRoom(id, oldRoomNumber, newRoomNumber);

            String cccd = r.getCccdNumber();
            java.time.LocalDate dob = (updated.getDob() != null) ? updated.getDob() : r.getDob();

            renterRepo.delete(r);
            renterRepo.flush();

            renter moved = new renter();
            moved.setId(newId);
            moved.setFullName(updated.getFullName());
            moved.setCccdNumber(cccd);
            moved.setPhone(updated.getPhone());
            moved.setDob(dob);
            moved.setRoom(targetRoom);
            moved.setRoomNumber(newRoomNumber);

            renter savedMoved = renterRepo.saveAndFlush(moved);

            if (oldRoomNumber != null && renterRepo.countRentersInRoom(oldRoomNumber) == 0) {
                roomRepo.updateRoomStatus(oldRoomNumber, roomStatus.AVAILABLE);
            }
            if (targetRoom.getStatus() == roomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(newRoomNumber, roomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedMoved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }
}

--- src/main/java/com/hung/roomrental/controller/roomController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.roomStatus;
import com.hung.roomrental.entity.vehicle;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.repository.vehicleRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class roomController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private vehicleRepository vehicleRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    @Cacheable("rooms")
    public List<room> getAllRooms() {
        return roomRepo.findAll();
    }

    @PostMapping
    @CacheEvict(value = {"rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<?> createRoom(@RequestBody room newRoom) {
        if (newRoom.getRoomNumber() == null || newRoom.getRoomNumber().isBlank()) {
            return ResponseEntity.badRequest().body("Số phòng không được để trống.");
        }
        if (roomRepo.existsById(newRoom.getRoomNumber())) {
            return ResponseEntity.badRequest().body("Phòng đã tồn tại!");
        }
        if (newRoom.getCurrentRenters() == null) newRoom.setCurrentRenters(0);
        if (newRoom.getCurrentVehicles() == null) newRoom.setCurrentVehicles(0);
        if (newRoom.getRenterSeqCounter() == null) newRoom.setRenterSeqCounter(0);
        if (newRoom.getVehicleSeqCounter() == null) newRoom.setVehicleSeqCounter(0);

        return ResponseEntity.ok(roomRepo.save(newRoom));
    }

    @DeleteMapping("/{roomNumber}")
    @Transactional
    @CacheEvict(value = {"rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<?> deleteRoom(@PathVariable String roomNumber) {
        room r = roomRepo.findById(roomNumber).orElse(null);
        if (r == null) {
            return ResponseEntity.notFound().build();
        }
        roomRepo.delete(r);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{roomNumber}")
    @Transactional
    @CacheEvict(value = {"rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<room> updateRoom(
            @PathVariable String roomNumber,
            @RequestBody room updatedRoom) {

        room existing = roomRepo.findById(roomNumber).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        roomStatus oldStatus = existing.getStatus();
        roomStatus newStatus = updatedRoom.getStatus();

        existing.setArea(updatedRoom.getArea());
        existing.setPrice(updatedRoom.getPrice());
        existing.setStatus(newStatus);

        if (oldStatus == roomStatus.OCCUPIED && newStatus == roomStatus.AVAILABLE) {
            List<renter> renters = renterRepo.findByRoomRoomNumber(roomNumber);
            for (renter r : renters) {
                roomSequenceService.releaseRenterIdAndDecrement(r.getId(), roomNumber);
            }
            renterRepo.deleteAll(renters);
        }

        return ResponseEntity.ok(roomRepo.save(existing));
    }

    @GetMapping("/{roomNumber}/details")
    public ResponseEntity<?> getRoomDetails(@PathVariable String roomNumber) {
        room target = roomRepo.findById(roomNumber).orElse(null);
        if (target == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> details = new HashMap<>();
        details.put("roomNumber", target.getRoomNumber());
        details.put("area", target.getArea());
        details.put("price", target.getPrice());
        details.put("status", target.getStatus());
        details.put("currentRenters", target.getCurrentRenters());
        details.put("currentVehicles", target.getCurrentVehicles());

        var renterList = new ArrayList<>();
        for (renter r : renterRepo.findByRoomRoomNumber(roomNumber)) {
            var rMap = new HashMap<String, Object>();
            rMap.put("fullName", r.getFullName());
            rMap.put("cccd", r.getCccdNumber());
            rMap.put("phone", r.getPhone() != null ? r.getPhone() : "-");
            rMap.put("dob", r.getDob() != null ? r.getDob().toString() : "-");
            renterList.add(rMap);
        }
        details.put("renters", renterList);

        var vehicleList = new ArrayList<>();
        for (vehicle v : vehicleRepo.findByRoomRoomNumber(roomNumber)) {
            var vMap = new HashMap<String, Object>();
            vMap.put("plateNumber", v.getPlateNumber());
            vMap.put("vehicleType", v.getVehicleType() != null ? v.getVehicleType() : "-");
            vehicleList.add(vMap);
        }
        details.put("vehicles", vehicleList);

        return ResponseEntity.ok(details);
    }
}

--- src/main/java/com/hung/roomrental/controller/sepayWebhookController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.dto.sepayWebhookRequest;
import com.hung.roomrental.entity.payment;
import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.utilityBill;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.paymentRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.repository.utilityBillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/payments")
@SuppressWarnings({"rawtypes", "unchecked"})
public class sepayWebhookController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private paymentRepository paymentRepo;

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private utilityBillRepository utilityBillRepo;

    private final String API_KEY = System.getenv("SEPAY_API_KEY");

    @GetMapping
    public List getAllPayments() {
        return paymentRepo.findAll();
    }

    @PostMapping("/sepay-webhook")
    public ResponseEntity handleWebhook(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody sepayWebhookRequest request) {

        System.out.println(">>> Nhận Webhook SePay cho ID giao dịch: " + request.getId());
        System.out.println(">>> Nội dung Webhook: " + request.getContent());
        if (authHeader == null || !authHeader.contains(API_KEY)) {
            System.out.println("❌ Cảnh báo: Yêu cầu Webhook không chứa API Key hợp lệ.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("API Key không hợp lệ");
        }

        try {
            String sepayTxId = String.valueOf(request.getId());
            if (paymentRepo.findByTransactionId(sepayTxId).isPresent()) {
                System.out.println("⚠️ Giao dịch " + sepayTxId + " đã được ghi nhận trước đó. Bỏ qua.");
                return ResponseEntity.ok("Giao dịch đã tồn tại");
            }

            String roomNumber = scanValidRoomNumber(request.getContent());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime paymentDateTime = LocalDateTime.parse(request.getTransactionDate(), formatter);

            String billingMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

            payment newPayment = payment.builder()
                    .roomNumber(roomNumber)
                    .amount(request.getTransferAmount())
                    .billingMonth(billingMonth)
                    .paymentDate(paymentDateTime)
                    .transactionId(sepayTxId)
                    .content(request.getContent())
                    .build();

            paymentRepo.save(newPayment);

            if (roomNumber != null) {
                System.out.println("✅ Tự động xác nhận thanh toán thành công " + request.getTransferAmount() + "đ cho phòng: " + roomNumber);
            } else {
                System.out.println("❌ Không tìm thấy bất kỳ số phòng 3 chữ số nào hợp lệ trong dữ liệu giao dịch: subAccount="
                        + request.getSubAccount() + ", content=" + request.getContent());
            }
            return ResponseEntity.ok("Xử lý thành công");

        } catch (Exception e) {
            System.err.println("❌ Lỗi hệ thống khi xử lý Webhook: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi máy chủ nội bộ");
        }
    }

    private String scanValidRoomNumber(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        Pattern pattern = Pattern.compile("(?<!\\d)\\d{3}(?!\\d)");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            System.out.println("MATCH = " + matcher.group());
            String candidate = matcher.group();

            if (roomRepo.existsById(candidate)) {
                System.out.println("🔍 Phát hiện số phòng hợp lệ từ chuỗi: " + candidate);
                return candidate;
            } else {
                System.out.println("🔍 Phát hiện cụm 3 số '" + candidate + "' nhưng số phòng này không tồn tại trong DB, tiếp tục tìm...");
            }
        }

        return null;
    }

    @GetMapping("/room-status")
    public ResponseEntity getRoomPaymentStatus(@RequestParam(value = "month", required = false) String month) {
        if (month == null || month.isBlank()) {
            month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        List allRooms = roomRepo.findAll();
        List payments = paymentRepo.findByBillingMonth(month);
        List bills = utilityBillRepo.findByBillingMonth(month);

        Map paidMap = new HashMap();
        for (Object obj : payments) {
            payment p = (payment) obj;
            if (p.getRoomNumber() != null) {
                BigDecimal currentSum = (BigDecimal) paidMap.getOrDefault(p.getRoomNumber(), BigDecimal.ZERO);
                paidMap.put(p.getRoomNumber(), currentSum.add(p.getAmount()));
            }
        }

        Map billTotalMap = new HashMap();
        for (Object obj : bills) {
            utilityBill b = (utilityBill) obj;
            if (b.getRoomNumber() != null && b.getTotalAmount() != null) {
                billTotalMap.put(b.getRoomNumber(), b.getTotalAmount());
            }
        }

        List result = new ArrayList();
        for (Object obj : allRooms) {
            room r = (room) obj;
            BigDecimal totalPaid = (BigDecimal) paidMap.getOrDefault(r.getRoomNumber(), BigDecimal.ZERO);

            BigDecimal defaultPrice = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
            BigDecimal targetPrice = (BigDecimal) billTotalMap.getOrDefault(r.getRoomNumber(), defaultPrice);

            boolean isPaid = totalPaid.compareTo(targetPrice) >= 0;

            Map statusMap = new HashMap();
            statusMap.put("roomNumber", r.getRoomNumber());
            statusMap.put("price", targetPrice);
            statusMap.put("totalPaid", totalPaid);
            statusMap.put("isPaid", isPaid);
            result.add(statusMap);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/room-details")
    public ResponseEntity getRoomPaymentDetails(
            @RequestParam("roomNumber") String roomNumber,
            @RequestParam(value = "month", required = false) String month) {

        if (month == null || month.isBlank()) {
            month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        room r = roomRepo.findById(roomNumber).orElse(null);
        if (r == null) {
            return ResponseEntity.badRequest().body("Không tìm thấy phòng " + roomNumber);
        }

        List payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

        BigDecimal totalPaid = BigDecimal.ZERO;
        for (Object obj : payments) {
            payment p = (payment) obj;
            if (p.getAmount() != null) {
                totalPaid = totalPaid.add(p.getAmount());
            }
        }

        BigDecimal roomPrice = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
        Optional billOpt = utilityBillRepo.findByRoomNumberAndBillingMonth(roomNumber, month);
        if (billOpt.isPresent()) {
            utilityBill b = (utilityBill) billOpt.get();
            roomPrice = b.getTotalAmount();
        }
        BigDecimal remaining = roomPrice.subtract(totalPaid);

        List renters = renterRepo.findByRoomRoomNumber(roomNumber);
        List renterInfos = new ArrayList();
        for (Object obj : renters) {
            renter rt = (renter) obj;
            Map info = new HashMap();
            info.put("fullName", rt.getFullName());
            info.put("phone", rt.getPhone() != null ? rt.getPhone() : "-");
            renterInfos.add(info);
        }

        Map response = new HashMap();
        response.put("roomNumber", r.getRoomNumber());
        response.put("billingMonth", month);
        response.put("price", roomPrice);
        response.put("totalPaid", totalPaid);
        response.put("remaining", remaining.compareTo(BigDecimal.ZERO) > 0 ? remaining : BigDecimal.ZERO);
        response.put("isPaid", totalPaid.compareTo(roomPrice) >= 0);
        response.put("renters", renterInfos);
        response.put("payments", payments);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/assign-room")
    public ResponseEntity assignRoomToPayment(
            @PathVariable Long id,
            @RequestParam("roomNumber") String roomNumber) {

        payment p = paymentRepo.findById(id).orElse(null);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }

        if (roomNumber != null && !roomNumber.isBlank()) {
            if (!roomRepo.existsById(roomNumber)) {
                return ResponseEntity.badRequest().body("Phòng trọ mang số " + roomNumber + " không tồn tại!");
            }
            p.setRoomNumber(roomNumber);
        } else {
            p.setRoomNumber(null);
        }
        return ResponseEntity.ok(paymentRepo.save(p));
    }

    @PostMapping("/cash-payment")
    public ResponseEntity createCashPayment(@RequestBody Map payload) {
        try {
            String roomNumber = (String) payload.get("roomNumber");
            String billingMonth = (String) payload.get("billingMonth");
            String amountStr = (String) payload.get("amount");

            if (roomNumber == null || roomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu số phòng.");
            }
            if (billingMonth == null || billingMonth.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu kỳ thanh toán.");
            }
            if (amountStr == null || amountStr.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu số tiền thanh toán.");
            }

            BigDecimal amount = new BigDecimal(amountStr);
            String txId = "CASH-" + roomNumber + "-" + System.currentTimeMillis();

            payment newPayment = payment.builder()
                    .roomNumber(roomNumber)
                    .amount(amount)
                    .billingMonth(billingMonth)
                    .paymentDate(LocalDateTime.now())
                    .transactionId(txId)
                    .content("Thanh toán tiền mặt phòng " + roomNumber)
                    .status("PAID")
                    .build();

            paymentRepo.save(newPayment);

            System.out.println("✅ Ghi nhận đóng tiền mặt thành công cho phòng " + roomNumber + ", Số tiền: " + amount + "đ");
            return ResponseEntity.ok(newPayment);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @PostMapping("/room/{roomNumber}/cancel-payments")
    @Transactional
    public ResponseEntity cancelRoomPayments(
            @PathVariable String roomNumber,
            @RequestParam("month") String month) {
        try {
            List payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

            if (payments.isEmpty()) {
                return ResponseEntity.badRequest().body("Không tìm thấy giao dịch nào để hủy cho phòng này.");
            }

            int deletedCount = 0;
            int unassignedCount = 0;

            for (Object obj : payments) {
                payment p = (payment) obj;
                if (p.getTransactionId() != null && p.getTransactionId().startsWith("CASH-")) {
                    paymentRepo.delete(p);
                    deletedCount++;
                } else {
                    p.setRoomNumber(null);
                    paymentRepo.save(p);
                    unassignedCount++;
                }
            }

            System.out.println("🔄 Hủy thanh toán thành công cho phòng " + roomNumber + ". Đã xóa " + deletedCount + " GD tiền mặt, gỡ gán " + unassignedCount + " GD SePay.");
            return ResponseEntity.ok("Đã hủy thành công " + (deletedCount + unassignedCount) + " giao dịch.");

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ nội bộ: " + e.getMessage());
        }
    }
}


--- src/main/java/com/hung/roomrental/controller/syncController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.dto.SyncPushRequest;
import com.hung.roomrental.entity.*;
import com.hung.roomrental.repository.*;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/sync")
public class syncController {

    @Autowired private RoomRepository roomRepo;
    @Autowired private renterRepository renterRepo;
    @Autowired private vehicleRepository vehicleRepo;
    @Autowired private utilityBillRepository utilityBillRepo;
    @Autowired private paymentRepository paymentRepo;
    @Autowired private RoomSequenceService roomSequenceService;

    @PostMapping("/push")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> pushSyncData(@RequestBody SyncPushRequest payload) {
        try {
            if (payload == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Dữ liệu đồng bộ không được để trống"
                ));
            }

            if (payload.getDeleted() != null) {
                SyncPushRequest.DeletedRecords del = payload.getDeleted();
                if (del.getPaymentIds() != null && !del.getPaymentIds().isEmpty()) {
                    paymentRepo.deleteAllById(del.getPaymentIds());
                }
                if (del.getUtilityBillIds() != null && !del.getUtilityBillIds().isEmpty()) {
                    utilityBillRepo.deleteAllById(del.getUtilityBillIds());
                }
                if (del.getVehicleIds() != null && !del.getVehicleIds().isEmpty()) {
                    vehicleRepo.findAllById(del.getVehicleIds()).forEach(v ->
                        roomSequenceService.releaseVehicleIdAndDecrement(v.getId(), v.getRoomNumber())
                    );
                    vehicleRepo.deleteAllById(del.getVehicleIds());
                }
                if (del.getRenterIds() != null && !del.getRenterIds().isEmpty()) {
                    renterRepo.findAllById(del.getRenterIds()).forEach(r ->
                        roomSequenceService.releaseRenterIdAndDecrement(r.getId(), r.getRoomNumber())
                    );
                    renterRepo.deleteAllById(del.getRenterIds());
                }
                if (del.getRoomNumbers() != null && !del.getRoomNumbers().isEmpty()) {
                    roomRepo.deleteAllById(del.getRoomNumbers());
                }
            }

            if (payload.getRooms() != null && !payload.getRooms().isEmpty()) {
                for (room rm : payload.getRooms()) {
                    if (rm.getCurrentRenters() == null) rm.setCurrentRenters(0);
                    if (rm.getCurrentVehicles() == null) rm.setCurrentVehicles(0);
                    if (rm.getRenterSeqCounter() == null) rm.setRenterSeqCounter(0);
                    if (rm.getVehicleSeqCounter() == null) rm.setVehicleSeqCounter(0);
                }
                roomRepo.saveAll(payload.getRooms());
            }

            if (payload.getRenters() != null && !payload.getRenters().isEmpty()) {
                for (renter r : payload.getRenters()) {
                    String roomNumber = r.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && r.getRoom() != null) {
                        roomNumber = r.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
                        r.setRoom(existingRoom);

                        if (r.getId() == null || r.getId().isBlank()) {
                            r.setId(roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber));
                        } else {
                            renter oldRenter = renterRepo.findById(r.getId()).orElse(null);
                            if (oldRenter == null) {
                                roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber);
                            } else if (!Objects.equals(oldRenter.getRoomNumber(), targetRoomNumber)) {
                                String newId = roomSequenceService.moveRenterRoom(oldRenter.getId(), oldRenter.getRoomNumber(), targetRoomNumber);
                                renterRepo.delete(oldRenter);
                                renterRepo.flush();
                                r.setId(newId);
                            }
                        }
                    }
                }
                renterRepo.saveAll(payload.getRenters());
            }

            if (payload.getVehicles() != null && !payload.getVehicles().isEmpty()) {
                for (vehicle v : payload.getVehicles()) {
                    String roomNumber = v.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && v.getRoom() != null) {
                        roomNumber = v.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
                        v.setRoom(existingRoom);

                        if (v.getId() == null || v.getId().isBlank()) {
                            v.setId(roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber));
                        } else {
                            vehicle oldVehicle = vehicleRepo.findById(v.getId()).orElse(null);
                            if (oldVehicle == null) {
                                roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber);
                            } else if (!Objects.equals(oldVehicle.getRoomNumber(), targetRoomNumber)) {
                                String newId = roomSequenceService.moveVehicleRoom(oldVehicle.getId(), oldVehicle.getRoomNumber(), targetRoomNumber);
                                vehicleRepo.delete(oldVehicle);
                                vehicleRepo.flush();
                                v.setId(newId);
                            }
                        }
                    }
                }
                vehicleRepo.saveAll(payload.getVehicles());
            }

            if (payload.getUtilityBills() != null && !payload.getUtilityBills().isEmpty()) {
                utilityBillRepo.saveAll(payload.getUtilityBills());
            }

            if (payload.getPayments() != null && !payload.getPayments().isEmpty()) {
                paymentRepo.saveAll(payload.getPayments());
            }

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Đồng bộ dữ liệu thành công"
            ));
        } catch (IllegalArgumentException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", "Lỗi đồng bộ: " + e.getMessage()
            ));
        }
    }
}

--- src/main/java/com/hung/roomrental/controller/utilityBillController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.repository.ElectricMeterReadingRepository;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import com.hung.roomrental.entity.utilityBill;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.repository.utilityBillRepository;
import com.hung.roomrental.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;


@RestController
@RequestMapping("/api/utility-bills")
public class utilityBillController {

    @Autowired
    private utilityBillRepository billRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private ElectricMeterReadingRepository meterRepo;

    @GetMapping
    public List<utilityBill> getAllBills(@RequestParam(value = "month", required = false) String month) {
        if (month != null && !month.isBlank()) {
            return billRepo.findByBillingMonth(month);
        }
        return billRepo.findAll();
    }

    @GetMapping("/room/{roomNumber}/month/{month}")
    public ResponseEntity<utilityBill> getBillByRoomAndMonth(
            @PathVariable String roomNumber,
            @PathVariable String month) {
        return billRepo.findByRoomNumberAndBillingMonth(roomNumber, month)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/suggest-previous/{roomNumber}")
    public ResponseEntity<?> suggestPreviousReadings(
            @PathVariable String roomNumber,
            @RequestParam("month") String currentMonth) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(currentMonth + "-01", formatter).minusMonths(1);
            String prevMonth = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            Optional<utilityBill> prevBill = billRepo.findByRoomNumberAndBillingMonth(roomNumber, prevMonth);

            java.util.Map<String, Object> response = new java.util.HashMap<>();
            if (prevBill.isPresent()) {
                response.put("oldElectricity", prevBill.get().getNewElectricity());
            } else {
                response.put("oldElectricity", 0);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi định dạng kỳ hóa đơn: " + e.getMessage());
        }
    }

    @PostMapping
    @CacheEvict(value = "utilityBoard", allEntries = true)
    public ResponseEntity<?> createOrUpdateBill(@RequestBody utilityBill newBill) {
        if (newBill.getRoomNumber() == null || newBill.getRoomNumber().isBlank()) {
            return ResponseEntity.badRequest().body("Số phòng không được bỏ trống.");
        }
        if (newBill.getBillingMonth() == null || newBill.getBillingMonth().isBlank()) {
            return ResponseEntity.badRequest().body("Tháng thanh toán không được bỏ trống.");
        }

        room r = roomRepo.findById(newBill.getRoomNumber()).orElse(null);
        if (r == null) {
            return ResponseEntity.badRequest().body("Phòng trọ không tồn tại.");
        }

        if (newBill.getRoomPrice() == null) {
            newBill.setRoomPrice(r.getPrice());
        }

        Optional<utilityBill> existingOpt = billRepo.findByRoomNumberAndBillingMonth(newBill.getRoomNumber(), newBill.getBillingMonth());

        utilityBill billToSave;
        if (existingOpt.isPresent()) {
            utilityBill existing = existingOpt.get();
            existing.setOldElectricity(newBill.getOldElectricity());
            existing.setNewElectricity(newBill.getNewElectricity());
            existing.setElectricityFee(newBill.getElectricityFee());
            existing.setWaterFee(newBill.getWaterFee());
            existing.setInternetFee(newBill.getInternetFee());
            existing.setWashingMachineFee(newBill.getWashingMachineFee());
            existing.setOtherFee(newBill.getOtherFee());
            existing.setRoomPrice(newBill.getRoomPrice());
            billToSave = existing;
        } else {
            billToSave = newBill;
        }

        utilityBill saved = billRepo.save(billToSave);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = "utilityBoard", allEntries = true)
    public ResponseEntity<?> deleteBill(@PathVariable Long id) {
        return billRepo.findById(id).map(b -> {
            billRepo.delete(b);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/board")
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Cacheable(value = "utilityBoard", key = "#month")
    public ResponseEntity getUtilityBoard(@RequestParam("month") String month) {
        String prevMonth = YearMonth.parse(month).minusMonths(1).toString();

        List<room> rooms = roomRepo.findAll();
        List<utilityBill> bills = billRepo.findByBillingMonth(month);
        List<utilityBill> prevBills = billRepo.findByBillingMonth(prevMonth);
        List<ElectricMeterReading> meters = meterRepo.findByBillingMonth(month);

        Map result = new HashMap();
        result.put("rooms", rooms);
        result.put("bills", bills);
        result.put("prevBills", prevBills);
        result.put("meters", meters);

        return ResponseEntity.ok(result);
    }
}

--- src/main/java/com/hung/roomrental/controller/vehicleController.java ---

package com.hung.roomrental.controller;

import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.vehicle;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.vehicleRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/vehicles")
public class vehicleController {

    @Autowired
    private vehicleRepository vehicleRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    public List<vehicle> getAllVehicles() {
        return vehicleRepo.findAll();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createVehicle(@RequestBody vehicle newVehicle) {
        try {
            if (newVehicle.getPlateNumber() == null || newVehicle.getPlateNumber().isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp biển số xe hợp lệ.");
            }

            String targetRoomNumber = null;
            if (newVehicle.getRoomNumber() != null && !newVehicle.getRoomNumber().isBlank()) {
                targetRoomNumber = newVehicle.getRoomNumber().trim();
            } else if (newVehicle.getRoom() != null && newVehicle.getRoom().getRoomNumber() != null) {
                targetRoomNumber = newVehicle.getRoom().getRoomNumber().trim();
            }

            if (targetRoomNumber == null || targetRoomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp số phòng sở hữu phương tiện.");
            }

            room existingRoom = roomRepo.findById(targetRoomNumber).orElse(null);
            if (existingRoom == null) {
                return ResponseEntity.badRequest().body("Phòng trọ mang số " + targetRoomNumber + " không tồn tại!");
            }

            String generatedId = roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber);

            vehicle entity = new vehicle();
            entity.setId(generatedId);
            entity.setPlateNumber(newVehicle.getPlateNumber().trim());
            entity.setVehicleType(newVehicle.getVehicleType() != null && !newVehicle.getVehicleType().isBlank() ? newVehicle.getVehicleType().trim() : null);
            entity.setRoom(existingRoom);
            entity.setRoomNumber(targetRoomNumber);

            vehicle savedVehicle = vehicleRepo.saveAndFlush(entity);
            return ResponseEntity.ok(savedVehicle);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteVehicle(@PathVariable String id) {
        return vehicleRepo.findById(id).map(v -> {
            String roomNumber = (v.getRoom() != null) ? v.getRoom().getRoomNumber() : null;

            vehicleRepo.delete(v);
            vehicleRepo.flush();

            roomSequenceService.releaseVehicleIdAndDecrement(id, roomNumber);

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateVehicle(
            @PathVariable String id,
            @RequestBody vehicle updated) {
        try {
            vehicle v = vehicleRepo.findById(id).orElse(null);
            if (v == null) {
                return ResponseEntity.notFound().build();
            }

            String oldRoomNumber = (v.getRoom() != null) ? v.getRoom().getRoomNumber() : null;
            String newRoomNumber = (updated.getRoomNumber() != null && !updated.getRoomNumber().isBlank())
                    ? updated.getRoomNumber().trim()
                    : oldRoomNumber;

            if (Objects.equals(oldRoomNumber, newRoomNumber)) {
                v.setPlateNumber(updated.getPlateNumber());
                v.setVehicleType(updated.getVehicleType());
                return ResponseEntity.ok(vehicleRepo.saveAndFlush(v));
            }

            room targetRoom = roomRepo.findById(newRoomNumber)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng " + newRoomNumber));

            String newId = roomSequenceService.moveVehicleRoom(id, oldRoomNumber, newRoomNumber);

            vehicleRepo.delete(v);
            vehicleRepo.flush();

            vehicle moved = new vehicle();
            moved.setId(newId);
            moved.setPlateNumber(updated.getPlateNumber());
            moved.setVehicleType(updated.getVehicleType());
            moved.setRoom(targetRoom);
            moved.setRoomNumber(newRoomNumber);

            return ResponseEntity.ok(vehicleRepo.saveAndFlush(moved));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }
}

--- src/main/java/com/hung/roomrental/config/CloudinaryConfig.java ---

package com.hung.roomrental.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }
}

--- src/main/java/com/hung/roomrental/config/SecurityConfig.java ---

package com.hung.roomrental.config;

import com.hung.roomrental.entity.account;
import com.hung.roomrental.repository.accountRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(accountRepository accountRepo) {
        return username -> {
            account acc = accountRepo.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));

            return User.builder()
                    .username(acc.getUsername())
                    .password(acc.getPassword())
                    .roles(acc.getRole().name()) // ADMIN hoặc RENTER
                    .build();
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login.html", "/css/**", "/js/**").permitAll()
                .requestMatchers("/api/ping", "/api/payments/sepay-webhook", "/api/sync/**").permitAll()
                .anyRequest().hasRole("ADMIN")
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/api/auth/login")
                .defaultSuccessUrl("/index.html", true)
                .failureUrl("/login.html?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessUrl("/login.html?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .defaultAuthenticationEntryPointFor(
                    (req, res, authEx) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập hoặc hết phiên"),
                    req -> req.getRequestURI().startsWith("/api/")
                )
            );

        return http.build();
    }
}