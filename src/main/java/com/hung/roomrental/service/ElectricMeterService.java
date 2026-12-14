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

            // Bắt cả 2 trường hợp JSON escaped (\"whiteDigits\": \"03482\") và thường ("whiteDigits": "03482")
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