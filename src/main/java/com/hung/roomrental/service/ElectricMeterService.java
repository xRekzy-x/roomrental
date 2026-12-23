package com.hung.roomrental.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.repository.ElectricMeterReadingRepository;
import com.hung.roomrental.repository.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ElectricMeterService {

    private final ElectricMeterReadingRepository meterReadingRepository;
    private final RoomRepository roomRepository;
    private final Cloudinary cloudinary;
    private final CloudinaryAsyncService cloudinaryAsyncService;
    private final TransactionTemplate transactionTemplate;
    private final RestClient restClient;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    public ElectricMeterService(
            ElectricMeterReadingRepository meterReadingRepository,
            RoomRepository roomRepository,
            Cloudinary cloudinary,
            CloudinaryAsyncService cloudinaryAsyncService,
            TransactionTemplate transactionTemplate) {
        this.meterReadingRepository = meterReadingRepository;
        this.roomRepository = roomRepository;
        this.cloudinary = cloudinary;
        this.cloudinaryAsyncService = cloudinaryAsyncService;
        this.transactionTemplate = transactionTemplate;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(8));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public ElectricMeterReading saveMonthlyReading(
            String roomNumber,
            String billingMonth,
            Integer meterValue,
            MultipartFile imageFile) throws IOException {
        if (!roomRepository.existsById(roomNumber)) {
            throw new EntityNotFoundException("Không tìm thấy phòng: " + roomNumber);
        }

        // Upload ảnh lên Cloudinary NGOÀI transaction để không giữ kết nối DB
        Map<?, ?> uploadResult = cloudinary.uploader().upload(
                imageFile.getBytes(),
                ObjectUtils.asMap(
                        "folder", "roomrental/electric-meters/" + roomNumber,
                        "public_id", billingMonth + "_" + System.currentTimeMillis(),
                        "resource_type", "image"));
        String imageUrl = uploadResult.get("secure_url").toString();
        String newPublicId = uploadResult.get("public_id").toString();

        AtomicReference<String> oldPublicIdRef = new AtomicReference<>();
        ElectricMeterReading saved;
        try {
            saved = transactionTemplate.execute(status -> {
                ElectricMeterReading reading = meterReadingRepository
                        .findByRoomNumberAndBillingMonth(roomNumber, billingMonth)
                        .orElseGet(ElectricMeterReading::new);

                if (reading.getPublicId() != null && !reading.getPublicId().isBlank()) {
                    oldPublicIdRef.set(reading.getPublicId());
                }

                reading.setRoomNumber(roomNumber);
                reading.setBillingMonth(billingMonth);
                reading.setMeterValue(meterValue);
                reading.setImageUrl(imageUrl);
                reading.setPublicId(newPublicId);

                return meterReadingRepository.save(reading);
            });
        } catch (RuntimeException ex) {
            cloudinaryAsyncService.destroyImageAsync(newPublicId);
            throw ex;
        }

        String oldPublicId = oldPublicIdRef.get();
        if (oldPublicId != null && !oldPublicId.isBlank()) {
            cloudinaryAsyncService.destroyImageAsync(oldPublicId);
        }

        return saved;
    }

    public List<ElectricMeterReading> getHistoryByRoom(String roomNumber) {
        return meterReadingRepository.findByRoomNumberOrderByBillingMonthDesc(roomNumber);
    }

    public ElectricMeterReading getByRoomAndMonth(String roomNumber, String billingMonth) {
        return meterReadingRepository.findByRoomNumberAndBillingMonth(roomNumber, billingMonth)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Chưa có dữ liệu đồng hồ điện phòng " + roomNumber + " kỳ " + billingMonth));
    }

    public Integer recognizeMeterValueWithRetry(MultipartFile imageFile, Integer oldValue, int maxDiff)
            throws IOException {
        return recognizeFromBytes(
                imageFile.getBytes(),
                imageFile.getContentType() != null ? imageFile.getContentType() : "image/jpeg",
                oldValue,
                maxDiff,
                null);
    }

    @Async("taskExecutor")
    public void streamRecognizeMeterValue(
            byte[] imageBytes,
            String mimeType,
            Integer oldValue,
            int maxDiff,
            SseEmitter emitter) {
        try {
            sendSseEvent(emitter, "status", Map.of("message", "Đang gửi ảnh tới AI nhận diện..."));
            Integer value = recognizeFromBytes(imageBytes, mimeType, oldValue, maxDiff, emitter);
            if (value == null) {
                sendSseEvent(emitter, "result", Map.of(
                        "meterValue", "",
                        "message", "Không nhận ra chỉ số hợp lệ sau 3 lần thử, vui lòng nhập tay"));
            } else {
                sendSseEvent(emitter, "result", Map.of("meterValue", value));
            }
            emitter.complete();
        } catch (Exception e) {
            try {
                sendSseEvent(emitter, "error", Map.of("error", "Lỗi AI nhận diện: " + e.getMessage()));
            } catch (Exception ignored) {
            }
            emitter.completeWithError(e);
        }
    }

    private Integer recognizeFromBytes(
            byte[] imageBytes,
            String mimeType,
            Integer oldValue,
            int maxDiff,
            SseEmitter emitter) {
        if (geminiApiKey == null || geminiApiKey.isBlank() || geminiApiKey.contains("DÁN_API_KEY")) {
            throw new IllegalStateException("Chưa cấu hình gemini.api.key trong application.properties");
        }

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            if (emitter != null) {
                sendSseEvent(emitter, "status",
                        Map.of("message", "Đang đọc số công-tơ (lần " + attempt + "/" + maxRetries + ")..."));
            }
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

    private void sendSseEvent(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException ignored) {
        }
    }

    private Integer callGeminiVision(byte[] imageBytes, String mimeType, Integer oldValue, int maxDiff,
            double temperature) {
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);

        String rangeHint = (oldValue != null)
                ? String.format(
                        "Lưu ý quan trọng: Chỉ số tháng trước là %d kWh, nên chỉ số hợp lệ lần này thường nằm trong khoảng từ %d đến %d.",
                        oldValue, oldValue, oldValue + maxDiff)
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
                                        "data", base64Image))))),
                "generationConfig", Map.of(
                        "temperature", temperature,
                        "response_mime_type", "application/json"));

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key="
                + geminiApiKey;

        try {
            String rawResponse = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            if (rawResponse == null || rawResponse.isBlank())
                return null;

            Pattern pattern = Pattern
                    .compile("\\\\\"whiteDigits\\\\\"\\s*:\\s*\\\\\"(\\d+)\\\\\"|\"whiteDigits\"\\s*:\\s*\"(\\d+)\"");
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
