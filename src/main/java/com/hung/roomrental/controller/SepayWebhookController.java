package com.hung.roomrental.controller;

import com.hung.roomrental.dto.BillTotalDto;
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

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
@RestController
@RequestMapping("/api/payments")
@SuppressWarnings({"rawtypes", "unchecked"})
public class SepayWebhookController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private PaymentRepository paymentRepo;

    @Autowired
    private RenterRepository renterRepo;

    @Autowired
    private UtilityBillRepository utilityBillRepo;

    private final String API_KEY = System.getenv("SEPAY_API_KEY");

    @GetMapping
    @Cacheable("payments")
    public List getAllPayments() {
        return paymentRepo.findAll();
    }

    @PostMapping("/sepay-webhook")
    @CacheEvict(value = {"payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity handleWebhook(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody SepayWebhookRequest request) {

        System.out.println(">>> Nháº­n Webhook SePay cho ID giao dá»‹ch: " + request.getId());
        System.out.println(">>> Ná»™i dung Webhook: " + request.getContent());
        if (authHeader == null || !authHeader.contains(API_KEY)) {
            System.out.println("âŒ Cáº£nh bÃ¡o: YÃªu cáº§u Webhook khÃ´ng chá»©a API Key há»£p lá»‡.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("API Key khÃ´ng há»£p lá»‡");
        }

        try {
            String sepayTxId = String.valueOf(request.getId());
            if (paymentRepo.findByTransactionId(sepayTxId).isPresent()) {
                System.out.println("âš ï¸ Giao dá»‹ch " + sepayTxId + " Ä‘Ã£ Ä‘Æ°á»£c ghi nháº­n trÆ°á»›c Ä‘Ã³. Bá» qua.");
                return ResponseEntity.ok("Giao dá»‹ch Ä‘Ã£ tá»“n táº¡i");
            }

            String roomNumber = scanValidRoomNumber(request.getContent());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime paymentDateTime = LocalDateTime.parse(request.getTransactionDate(), formatter);

            String billingMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

            Payment newPayment = payment.builder()
                    .roomNumber(roomNumber)
                    .amount(request.getTransferAmount())
                    .billingMonth(billingMonth)
                    .paymentDate(paymentDateTime)
                    .transactionId(sepayTxId)
                    .content(request.getContent())
                    .build();

            paymentRepo.save(newPayment);

            if (roomNumber != null) {
                System.out.println("âœ… Tá»± Ä‘á»™ng xÃ¡c nháº­n thanh toÃ¡n thÃ nh cÃ´ng " + request.getTransferAmount() + "Ä‘ cho phÃ²ng: " + roomNumber);
            } else {
                System.out.println("âŒ KhÃ´ng tÃ¬m tháº¥y báº¥t ká»³ sá»‘ phÃ²ng 3 chá»¯ sá»‘ nÃ o há»£p lá»‡ trong dá»¯ liá»‡u giao dá»‹ch: subAccount="
                        + request.getSubAccount() + ", content=" + request.getContent());
            }
            return ResponseEntity.ok("Xá»­ lÃ½ thÃ nh cÃ´ng");

        } catch (Exception e) {
            System.err.println("âŒ Lá»—i há»‡ thá»‘ng khi xá»­ lÃ½ Webhook: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lá»—i mÃ¡y chá»§ ná»™i bá»™");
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
                System.out.println("ðŸ” PhÃ¡t hiá»‡n sá»‘ phÃ²ng há»£p lá»‡ tá»« chuá»—i: " + candidate);
                return candidate;
            } else {
                System.out.println("ðŸ” PhÃ¡t hiá»‡n cá»¥m 3 sá»‘ '" + candidate + "' nhÆ°ng sá»‘ phÃ²ng nÃ y khÃ´ng tá»“n táº¡i trong DB, tiáº¿p tá»¥c tÃ¬m...");
            }
        }

        return null;
    }

    @GetMapping("/room-status")
    @Cacheable(value = "paymentRoomStatus", key = "#month != null && !#month.isBlank() ? #month : 'CURRENT'")
    public ResponseEntity<List<RoomPaymentStatusDto>> getRoomPaymentStatus(@RequestParam(value = "month", required = false) String month) {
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
            return ResponseEntity.badRequest().body("KhÃ´ng tÃ¬m tháº¥y phÃ²ng " + roomNumber);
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
    @CacheEvict(value = {"payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity assignRoomToPayment(
            @PathVariable Long id,
            @RequestParam("roomNumber") String roomNumber) {

        Payment p = paymentRepo.findById(id).orElse(null);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }

        if (roomNumber != null && !roomNumber.isBlank()) {
            if (!roomRepo.existsById(roomNumber)) {
                return ResponseEntity.badRequest().body("PhÃ²ng trá» mang sá»‘ " + roomNumber + " khÃ´ng tá»“n táº¡i!");
            }
            p.setRoomNumber(roomNumber);
        } else {
            p.setRoomNumber(null);
        }
        return ResponseEntity.ok(paymentRepo.save(p));
    }

    @PostMapping("/cash-payment")
    @CacheEvict(value = {"payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity createCashPayment(@RequestBody Map payload) {
        try {
            String roomNumber = (String) payload.get("roomNumber");
            String billingMonth = (String) payload.get("billingMonth");
            String amountStr = (String) payload.get("amount");

            if (roomNumber == null || roomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Thiáº¿u sá»‘ phÃ²ng.");
            }
            if (billingMonth == null || billingMonth.isBlank()) {
                return ResponseEntity.badRequest().body("Thiáº¿u ká»³ thanh toÃ¡n.");
            }
            if (amountStr == null || amountStr.isBlank()) {
                return ResponseEntity.badRequest().body("Thiáº¿u sá»‘ tiá»n thanh toÃ¡n.");
            }

            BigDecimal amount = new BigDecimal(amountStr);
            String txId = "CASH-" + roomNumber + "-" + System.currentTimeMillis();

            Payment newPayment = payment.builder()
                    .roomNumber(roomNumber)
                    .amount(amount)
                    .billingMonth(billingMonth)
                    .paymentDate(LocalDateTime.now())
                    .transactionId(txId)
                    .content("Thanh toÃ¡n tiá»n máº·t phÃ²ng " + roomNumber)
                    .status("PAID")
                    .build();

            paymentRepo.save(newPayment);

            System.out.println("âœ… Ghi nháº­n Ä‘Ã³ng tiá»n máº·t thÃ nh cÃ´ng cho phÃ²ng " + roomNumber + ", Sá»‘ tiá»n: " + amount + "Ä‘");
            return ResponseEntity.ok(newPayment);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lá»—i mÃ¡y chá»§: " + e.getMessage());
        }
    }

    @PostMapping("/room/{roomNumber}/cancel-payments")
    @Transactional
    @CacheEvict(value = {"payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity cancelRoomPayments(
            @PathVariable String roomNumber,
            @RequestParam("month") String month) {
        try {
            List payments = paymentRepo.findByRoomNumberAndBillingMonth(roomNumber, month);

            if (payments.isEmpty()) {
                return ResponseEntity.badRequest().body("KhÃ´ng tÃ¬m tháº¥y giao dá»‹ch nÃ o Ä‘á»ƒ há»§y cho phÃ²ng nÃ y.");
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

            System.out.println("ðŸ”„ Há»§y thanh toÃ¡n thÃ nh cÃ´ng cho phÃ²ng " + roomNumber + ". ÄÃ£ xÃ³a " + deletedCount + " GD tiá»n máº·t, gá»¡ gÃ¡n " + unassignedCount + " GD SePay.");
            return ResponseEntity.ok("ÄÃ£ há»§y thÃ nh cÃ´ng " + (deletedCount + unassignedCount) + " giao dá»‹ch.");

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lá»—i mÃ¡y chá»§ ná»™i bá»™: " + e.getMessage());
        }
    }
}
