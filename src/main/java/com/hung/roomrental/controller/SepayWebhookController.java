package com.hung.roomrental.controller;

import com.hung.roomrental.dto.BillTotalDto;
import com.hung.roomrental.dto.PaymentSummaryDto;
import com.hung.roomrental.dto.RoomPaidSumDto;
import com.hung.roomrental.dto.RoomPaymentStatusDto;
import com.hung.roomrental.dto.RoomPriceDto;
import com.hung.roomrental.dto.SepayWebhookRequest;
import com.hung.roomrental.entity.Payment;
import com.hung.roomrental.entity.Renter;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.entity.UtilityBill;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.PaymentRepository;
import com.hung.roomrental.repository.RenterRepository;
import com.hung.roomrental.repository.UtilityBillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;

@RestController
@RequestMapping("/api/payments")
@SuppressWarnings({ "rawtypes", "unchecked" })
public class SepayWebhookController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private PaymentRepository paymentRepo;

    @Autowired
    private RenterRepository renterRepo;

    @Autowired
    private UtilityBillRepository utilityBillRepo;

    @Autowired
    private CacheManager cacheManager;

    private final String API_KEY = System.getenv("SEPAY_API_KEY");

    @GetMapping
    @Cacheable(value = "payments", key = "(#month != null ? #month : 'ALL') + '-' + (#page != null ? #page : 'ALL') + '-' + #size")
    public ResponseEntity<?> getAllPayments(
            @RequestParam(value = "month", required = false) String month,
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        if (page != null) {
            int safePage = Math.max(0, page);
            int safeSize = Math.min(Math.max(1, size), 100);
            Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("paymentDate").descending());
            if (month != null && !month.isBlank()) {
                return ResponseEntity.ok(paymentRepo.findByBillingMonth(month, pageable));
            }
            return ResponseEntity.ok(paymentRepo.findAll(pageable));
        }

        if (month != null && !month.isBlank()) {
            return ResponseEntity.ok(paymentRepo.findByBillingMonth(month));
        }
        return ResponseEntity.ok(paymentRepo.findAll(Sort.by("paymentDate").descending()));
    }

    @GetMapping("/summary")
    @Cacheable(value = "payments", key = "'SUMMARY-' + (#month != null && !#month.isBlank() ? #month : 'ALL')")
    public ResponseEntity<PaymentSummaryDto> getPaymentSummary(
            @RequestParam(value = "month", required = false) String month) {
        if (month != null && !month.isBlank()) {
            return ResponseEntity.ok(paymentRepo.getPaymentSummaryByMonth(month));
        }
        return ResponseEntity.ok(paymentRepo.getPaymentSummary());
    }

    @PostMapping("/sepay-webhook")
    @CacheEvict(value = "payments", allEntries = true)
    public ResponseEntity handleWebhook(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody SepayWebhookRequest request) {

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

            ParsedPaymentContent parsed = parsePaymentContent(request.getContent());
            String roomNumber = parsed != null ? parsed.roomNumber : null;

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime paymentDateTime = LocalDateTime.parse(request.getTransactionDate(), formatter);

            String billingMonth = (parsed != null && parsed.billingMonth != null)
                    ? parsed.billingMonth
                    : LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

            Payment newPayment = Payment.builder()
                    .roomNumber(roomNumber)
                    .amount(request.getTransferAmount())
                    .billingMonth(billingMonth)
                    .paymentDate(paymentDateTime)
                    .transactionId(sepayTxId)
                    .content(request.getContent())
                    .build();

            paymentRepo.save(newPayment);
            evictRoomStatusCache(billingMonth);

            if (roomNumber != null) {
                System.out.println("✅ Tự động xác nhận thanh toán thành công " + request.getTransferAmount()
                        + "đ cho phòng: " + roomNumber + " (kỳ " + billingMonth + ")");
            } else {
                System.out.println(
                        "❌ Nội dung chuyển khoản không đúng cú pháp 'GODAU <phòng> <MMYYYY>' hoặc phòng không tồn tại: subAccount="
                                + request.getSubAccount() + ", content=" + request.getContent());
            }
            return ResponseEntity.ok("Xử lý thành công");

        } catch (Exception e) {
            System.err.println("❌ Lỗi hệ thống khi xử lý Webhook: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi máy chủ nội bộ");
        }
    }

    private static class ParsedPaymentContent {
        final String roomNumber;
        final String billingMonth;

        ParsedPaymentContent(String roomNumber, String billingMonth) {
            this.roomNumber = roomNumber;
            this.billingMonth = billingMonth;
        }
    }

    // Khớp đúng cú pháp nội dung chuyển khoản từ QR: "GODAU <tên phòng> <MMYYYY>" (VD: GODAU 101 122026)
    private static final Pattern PAYMENT_CONTENT_PATTERN = Pattern.compile(
            "(?i)\\bGODAU\\s+([A-Za-z0-9]+)\\s+(0[1-9]|1[0-2])(20\\d{2})\\b"
    );

    private ParsedPaymentContent parsePaymentContent(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        Matcher matcher = PAYMENT_CONTENT_PATTERN.matcher(text);
        while (matcher.find()) {
            String candidateRoom = matcher.group(1).trim();
            int monthInt = Integer.parseInt(matcher.group(2));
            String yearStr = matcher.group(3);
            String billingMonth = String.format("%s-%02d", yearStr, monthInt);

            if (roomRepo.existsById(candidateRoom)){
                System.out.println("🔍 Khớp đúng nội dung chuyển khoản: phòng=" + candidateRoom + ", kỳ=" + billingMonth);
                return new ParsedPaymentContent(candidateRoom, billingMonth);
            } else {
                System.out.println("🔍 Phát hiện cú pháp GODAU với phòng '" + candidateRoom
                        + "' nhưng phòng không tồn tại trong DB.");
            }
        }

        return null;
    }

    @GetMapping("/room-status")
    @Cacheable(value = "paymentRoomStatus", key = "#month != null && !#month.isBlank() ? #month : T(java.time.LocalDate).now().format(T(java.time.format.DateTimeFormatter).ofPattern('yyyy-MM'))")
    public ResponseEntity<List<RoomPaymentStatusDto>> getRoomPaymentStatus(
            @RequestParam(value = "month", required = false) String month) {
        if (month == null || month.isBlank()) {
            month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        List<RoomPriceDto> allRooms = roomRepo.findAllRoomPrices();
        List<RoomPaidSumDto> paidSums = paymentRepo.sumPaidByRoomAndMonth(month);
        List<BillTotalDto> billTotals = utilityBillRepo.findBillTotalsByMonth(month);

        Map<String, BigDecimal> paidMap = new HashMap<>();
        for (RoomPaidSumDto p : paidSums) {
            if (p.roomNumber() != null && p.totalPaid() != null) {
                paidMap.put(p.roomNumber(), p.totalPaid());
            }
        }

        Map<String, BigDecimal> billTotalMap = new HashMap<>();
        for (BillTotalDto b : billTotals) {
            if (b.roomNumber() != null && b.totalAmount() != null) {
                billTotalMap.put(b.roomNumber(), b.totalAmount());
            }
        }

        List<RoomPaymentStatusDto> result = new ArrayList<>(allRooms.size());
        for (RoomPriceDto r : allRooms) {
            BigDecimal totalPaid = paidMap.getOrDefault(r.roomNumber(), BigDecimal.ZERO);
            BigDecimal defaultPrice = r.price() != null ? r.price() : BigDecimal.ZERO;
            BigDecimal targetPrice = billTotalMap.getOrDefault(r.roomNumber(), defaultPrice);
            boolean isPaid = totalPaid.compareTo(targetPrice) >= 0;

            result.add(new RoomPaymentStatusDto(r.roomNumber(), targetPrice, totalPaid, isPaid));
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

        Room r = roomRepo.findById(roomNumber).orElse(null);
        if (r == null) {
            return ResponseEntity.badRequest().body("Không tìm thấy phòng " + roomNumber);
        }

        List payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

        BigDecimal totalPaid = BigDecimal.ZERO;
        for (Object obj : payments) {
            Payment p = (Payment) obj;
            if (p.getAmount() != null) {
                totalPaid = totalPaid.add(p.getAmount());
            }
        }

        BigDecimal roomPrice = r.getPrice() != null ? r.getPrice() : BigDecimal.ZERO;
        Optional billOpt = utilityBillRepo.findByRoomNumberAndBillingMonth(roomNumber, month);
        if (billOpt.isPresent()) {
            UtilityBill b = (UtilityBill) billOpt.get();
            roomPrice = b.getTotalAmount();
        }
        BigDecimal remaining = roomPrice.subtract(totalPaid);

        List renters = renterRepo.findByRoomRoomNumber(roomNumber);
        List renterInfos = new ArrayList();
        for (Object obj : renters) {
            Renter rt = (Renter) obj;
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
    @CacheEvict(value = "payments", allEntries = true)
    public ResponseEntity assignRoomToPayment(
            @PathVariable Long id,
            @RequestParam("roomNumber") String roomNumber) {

        Payment p = paymentRepo.findById(id).orElse(null);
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
        Payment saved = paymentRepo.save(p);
        evictRoomStatusCache(saved.getBillingMonth());
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/cash-payment")
    @CacheEvict(value = "payments", allEntries = true)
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

            Payment newPayment = Payment.builder()
                    .roomNumber(roomNumber)
                    .amount(amount)
                    .billingMonth(billingMonth)
                    .paymentDate(LocalDateTime.now())
                    .transactionId(txId)
                    .content("Thanh toán tiền mặt phòng " + roomNumber)
                    .status("PAID")
                    .build();

            paymentRepo.save(newPayment);
            evictRoomStatusCache(billingMonth);

            System.out.println(
                    "✅ Ghi nhận đóng tiền mặt thành công cho phòng " + roomNumber + ", Số tiền: " + amount + "đ");
            return ResponseEntity.ok(newPayment);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @PostMapping("/room/{roomNumber}/cancel-payments")
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "payments", allEntries = true),
            @CacheEvict(value = "paymentRoomStatus", key = "#month")
    })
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
                Payment p = (Payment) obj;
                if (p.getTransactionId() != null && p.getTransactionId().startsWith("CASH-")) {
                    paymentRepo.delete(p);
                    deletedCount++;
                } else {
                    p.setRoomNumber(null);
                    paymentRepo.save(p);
                    unassignedCount++;
                }
            }

            System.out.println("🔄 Hủy thanh toán thành công cho phòng " + roomNumber + ". Đã xóa " + deletedCount
                    + " GD tiền mặt, gỡ gán " + unassignedCount + " GD SePay.");
            return ResponseEntity.ok("Đã hủy thành công " + (deletedCount + unassignedCount) + " giao dịch.");

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ nội bộ: " + e.getMessage());
        }
    }

    private void evictRoomStatusCache(String month) {
        if (month != null && !month.isBlank()) {
            Cache cache = cacheManager.getCache("paymentRoomStatus");
            if (cache != null) {
                cache.evict(month);
            }
        }
    }
}
