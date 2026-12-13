package com.hung.roomrental.controller;

import com.hung.roomrental.dto.sepayWebhookRequest;
import com.hung.roomrental.entity.payment;
import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.repository.paymentRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.hung.roomrental.entity.utilityBill;
import com.hung.roomrental.repository.utilityBillRepository;
import java.util.Optional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class sepayWebhookController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private paymentRepository paymentRepo;

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private utilityBillRepository utilityBillRepo;

    // Mã bảo mật tự chọn khớp với cấu hình trên SePay Dashboard
    
    private final String API_KEY = System.getenv("SEPAY_API_KEY");

    @GetMapping
    public List<payment> getAllPayments() {
        return paymentRepo.findAll();
    }

    @PostMapping("/sepay-webhook")
    public ResponseEntity<?> handleWebhook(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody sepayWebhookRequest request) {
        
        System.out.println(">>> Nhận Webhook SePay cho ID giao dịch: " + request.getId());
        System.out.println(">>> Nội dung Webhook: " + request.getContent() );
        // 1. Xác thực bảo mật API Key
        if (authHeader == null || !authHeader.contains(API_KEY)) {
            System.out.println("❌ Cảnh báo: Yêu cầu Webhook không chứa API Key hợp lệ.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("API Key không hợp lệ");
        }

        try {
            // 2. Kiểm tra trùng lặp giao dịch
            String sepayTxId = String.valueOf(request.getId());
            if (paymentRepo.findByTransactionId(sepayTxId).isPresent()) {
                System.out.println("⚠️ Giao dịch " + sepayTxId + " đã được ghi nhận trước đó. Bỏ qua.");
                return ResponseEntity.ok("Giao dịch đã tồn tại");
            }

            // 3. Quét tìm số phòng 3 chữ số hợp lệ từ dữ liệu nhận về
            String roomNumber = null;

            // Bước 3.2: Nếu tài khoản ảo không có, quét tiếp trong nội dung chuyển khoản thô (content)
            if (roomNumber == null || roomNumber.isBlank()) {
                roomNumber = scanValidRoomNumber(request.getContent());
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime paymentDateTime = LocalDateTime.parse(request.getTransactionDate(), formatter);
            
            // Định dạng tháng xuất hóa đơn (Ví dụ: '2026-07')
            String billingMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

            // 5. Ghi nhận hóa đơn vào DB
            payment newPayment = payment.builder()
                    .roomNumber(roomNumber)
                    .amount(request.getTransferAmount())
                    .billingMonth(billingMonth)
                    .paymentDate(paymentDateTime)
                    .transactionId(sepayTxId)
                    .content(request.getContent())
                    .build();

            paymentRepo.save(newPayment);



            // 4. Nếu phát hiện số phòng hợp lệ và có trong Database
            if (roomNumber != null) {
                // Định dạng ngày giờ giao dịch nhận được từ SePay
 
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

    /**
     * Hàm quét thông minh: Tìm tất cả các cụm có đúng 3 chữ số liên tiếp trong chuỗi.
     * Đối chiếu từng cụm với Database, nếu cụm nào tồn tại trong DB thì lấy làm số phòng ngay lập tức.
     */
    private String scanValidRoomNumber(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        // Biểu thức chính quy quét tìm các cụm có đúng 3 chữ số liên tiếp
        Pattern pattern = Pattern.compile("(?<!\\d)\\d{3}(?!\\d)");

        Matcher matcher = pattern.matcher(text);

        // Duyệt qua tất cả các cụm 3 số tìm thấy được từ trái qua phải
        while (matcher.find()) {
            System.out.println("MATCH = " + matcher.group());
            String candidate = matcher.group(); // Ví dụ: lấy ra "999", hoặc "101"
            
            // Đối chiếu trực tiếp với database thông qua repository
            if (roomRepo.existsById(candidate)) {
                System.out.println("🔍 Phát hiện số phòng hợp lệ từ chuỗi: " + candidate);
                return candidate; // Tìm thấy phòng hợp lệ đầu tiên -> Trả về ngay lập tức để dừng quét
            } else {
                System.out.println("🔍 Phát hiện cụm 3 số '" + candidate + "' nhưng số phòng này không tồn tại trong DB, tiếp tục tìm...");
            }
        }

        return null; // Không tìm thấy phòng nào hợp lệ
    }
    @GetMapping("/room-status")
    public ResponseEntity<?> getRoomPaymentStatus(@RequestParam(value = "month", required = false) String month) {
        // Nếu không truyền tháng, mặc định lấy tháng hiện tại
        if (month == null || month.isBlank()) {
            month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        List<com.hung.roomrental.entity.room> allRooms = roomRepo.findAll();
        List<payment> payments = paymentRepo.findByBillingMonth(month);

        // Gom nhóm tổng số tiền đã thanh toán của từng phòng trong tháng đó
        Map<String, BigDecimal> paidMap = new HashMap<>();
        for (payment p : payments) {
            if (p.getRoomNumber() != null) {
                BigDecimal currentSum = paidMap.getOrDefault(p.getRoomNumber(), BigDecimal.ZERO);
                paidMap.put(p.getRoomNumber(), currentSum.add(p.getAmount()));
            }
        }

        // Tạo cấu trúc dữ liệu trả về cho frontend
        List<Map<String, Object>> result = new ArrayList<>();
        for (com.hung.roomrental.entity.room r : allRooms) {
                       BigDecimal totalPaid = paidMap.getOrDefault(r.getRoomNumber(), BigDecimal.ZERO);
            
            // Mốc tiền cần đóng mặc định là giá phòng cơ bản
            BigDecimal targetPrice = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
            
            // Rà soát tìm hóa đơn điện nước của phòng trong tháng này
            Optional<utilityBill> billOpt = utilityBillRepo.findByRoomNumberAndBillingMonth(r.getRoomNumber(), month);
            if (billOpt.isPresent()) {
                // Nếu đã lập hóa đơn, mốc tiền cần đóng chính xác là TỔNG TIỀN hóa đơn tháng đó (gồm điện, nước, dịch vụ...)
                targetPrice = billOpt.get().getTotalAmount();
            }

            // Một phòng được coi là Đã đóng nếu tổng số tiền đóng lớn hơn hoặc bằng tổng hóa đơn tháng đó
            boolean isPaid = totalPaid.compareTo(targetPrice) >= 0;

            Map<String, Object> statusMap = new HashMap<>();
            statusMap.put("roomNumber", r.getRoomNumber());
            statusMap.put("price", targetPrice); // Sử dụng mốc tiền động của tháng đó
            statusMap.put("totalPaid", totalPaid);
            statusMap.put("isPaid", isPaid);
            result.add(statusMap);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/room-details")
    public ResponseEntity<?> getRoomPaymentDetails(
            @RequestParam("roomNumber") String roomNumber,
            @RequestParam(value = "month", required = false) String month) {

        if (month == null || month.isBlank()) {
            month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        room r = roomRepo.findById(roomNumber).orElse(null);
        if (r == null) {
            return ResponseEntity.badRequest().body("Không tìm thấy phòng " + roomNumber);
        }

        List<payment> payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

        BigDecimal totalPaid = payments.stream()
                .map(payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal roomPrice = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
        Optional<utilityBill> billOpt = utilityBillRepo.findByRoomNumberAndBillingMonth(roomNumber, month);
        if (billOpt.isPresent()) {
            // Nếu có hóa đơn, mốc tiền cần đóng chính xác là tổng hóa đơn tháng đó
            roomPrice = billOpt.get().getTotalAmount();
        }
        BigDecimal remaining = roomPrice.subtract(totalPaid);

        List<renter> renters = renterRepo.findByRoomRoomNumber(roomNumber);
        List<Map<String, String>> renterInfos = renters.stream().map(renter -> {
            Map<String, String> info = new HashMap<>();
            info.put("fullName", renter.getFullName());
            info.put("phone", renter.getPhone() != null ? renter.getPhone() : "-");
            return info;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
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
    public ResponseEntity<?> assignRoomToPayment(
            @PathVariable Long id,
            @RequestParam("roomNumber") String roomNumber) {

        return paymentRepo.findById(id).map(p -> {
            if (roomNumber != null && !roomNumber.isBlank()) {
                if (!roomRepo.existsById(roomNumber)) {
                    return ResponseEntity.badRequest().body("Phòng trọ mang số " + roomNumber + " không tồn tại!");
                }
                p.setRoomNumber(roomNumber);
            } else {
                p.setRoomNumber(null);
            }
            return ResponseEntity.ok(paymentRepo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/cash-payment")
    public ResponseEntity<?> createCashPayment(@RequestBody Map<String, String> payload) {
        try {
            String roomNumber = payload.get("roomNumber");
            String billingMonth = payload.get("billingMonth");
            String amountStr = payload.get("amount");

            if (roomNumber == null || roomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu số phòng.");
            }
            if (billingMonth == null || billingMonth.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu kỳ thanh toán.");
            }
            if (amountStr == null || amountStr.isBlank()) {
                return ResponseEntity.badRequest().body("Thiếu số tiền thanh toán.");
            }

            java.math.BigDecimal amount = new java.math.BigDecimal(amountStr);

            // Tạo mã giao dịch mặt định dạng duy nhất: CASH-{roomNumber}-{timestamp}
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
    public ResponseEntity<?> cancelRoomPayments(
            @PathVariable String roomNumber,
            @RequestParam("month") String month) {
        try {
            // Lấy tất cả các giao dịch thanh toán của phòng này trong tháng đó
            List<payment> payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

            if (payments.isEmpty()) {
                return ResponseEntity.badRequest().body("Không tìm thấy giao dịch nào để hủy cho phòng này.");
            }

            int deletedCount = 0;
            int unassignedCount = 0;

            for (payment p : payments) {
                if (p.getTransactionId() != null && p.getTransactionId().startsWith("CASH-")) {
                    // Nếu là giao dịch Tiền mặt -> Xóa hoàn toàn khỏi DB
                    paymentRepo.delete(p);
                    deletedCount++;
                } else {
                    // Nếu là giao dịch Chuyển khoản ngân hàng SePay -> Chỉ gỡ gán phòng (unassign)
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

