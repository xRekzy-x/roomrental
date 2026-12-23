package com.hung.roomrental.dto;

import lombok.Data;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class SepayWebhookRequest {
    private Long id;                // ID giao dá»‹ch duy nháº¥t cá»§a SePay
    private String gateway;         // Cá»•ng thanh toÃ¡n (VÃ­ dá»¥: OCB)
    private String transactionDate; // NgÃ y giao dá»‹ch dáº¡ng chuá»—i "YYYY-MM-DD HH:mm:ss"
    private BigDecimal transferAmount;      // Sá»‘ tiá»n giao dá»‹ch
    private String content;         // Ná»™i dung chuyá»ƒn khoáº£n thÃ´
    private String subAccount;      // Sá»‘ tÃ i khoáº£n áº£o nháº­n tiá»n (Náº¿u cÃ³)
    private String referenceCode;   // MÃ£ tham chiáº¿u cá»§a NgÃ¢n hÃ ng
}