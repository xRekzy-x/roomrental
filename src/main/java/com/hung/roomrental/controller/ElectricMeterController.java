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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms/{roomNumber}/electric-meters")
@RequiredArgsConstructor
public class ElectricMeterController {

    private final ElectricMeterService electricMeterService;

    @CacheEvict(value = "utilityBoard", key = "#billingMonth")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMeterReading(
            @PathVariable String roomNumber,
            @RequestParam("billingMonth") String billingMonth,
            @RequestParam(value = "meterValue", required = false) Integer meterValue,
            @RequestParam(value = "source", required = false) String source,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        if ((image == null || image.isEmpty()) && meterValue == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập chỉ số điện hoặc đính kèm ảnh đồng hồ điện"));
        }
        try {
            boolean fromWeb = "web".equalsIgnoreCase(source);
            ElectricMeterReading saved = electricMeterService.saveMonthlyReading(
                    roomNumber, billingMonth, meterValue, image, fromWeb);
            return ResponseEntity.ok(saved);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Lỗi upload ảnh lên Cloudinary: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/ai-recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> recognizeMeterImage(
            @PathVariable String roomNumber,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "oldValue", required = false) Integer oldValue,
            @RequestParam(value = "maxDiff", defaultValue = "2000") Integer maxDiff) {
        if (image == null || image.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng chọn ảnh đồng hồ điện"));
        }
        try {
            Integer meterValue = electricMeterService.recognizeMeterValueWithRetry(image, oldValue, maxDiff);
            if (meterValue == null) {
                return ResponseEntity.ok(Map.of(
                        "meterValue", "",
                        "message", "Không nhận ra chỉ số hợp lệ sau 3 lần thử, vui lòng nhập tay"));
            }
            return ResponseEntity.ok(Map.of("meterValue", meterValue));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Lỗi AI nhận diện: " + e.getMessage()));
        }
    }

    @PostMapping(value = "/ai-recognize-stream", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter recognizeMeterImageStream(
            @PathVariable String roomNumber,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "oldValue", required = false) Integer oldValue,
            @RequestParam(value = "maxDiff", defaultValue = "2000") Integer maxDiff) throws IOException {
        SseEmitter emitter = new SseEmitter(35_000L);
        if (image == null || image.isEmpty()) {
            emitter.send(SseEmitter.event().name("error").data(Map.of("error", "Vui lòng chọn ảnh đồng hồ điện")));
            emitter.complete();
            return emitter;
        }
        byte[] imageBytes = image.getBytes();
        String mimeType = image.getContentType() != null ? image.getContentType() : "image/jpeg";
        electricMeterService.streamRecognizeMeterValue(imageBytes, mimeType, oldValue, maxDiff, emitter);
        return emitter;
    }

    @GetMapping
    public ResponseEntity<?> getRoomMeterHistory(@PathVariable String roomNumber) {
        return ResponseEntity.ok(electricMeterService.getHistoryByRoom(roomNumber));
    }

    @GetMapping("/{billingMonth}")
    public ResponseEntity<?> getRoomMeterByMonth(
            @PathVariable String roomNumber,
            @PathVariable String billingMonth) {
        try {
            return ResponseEntity.ok(electricMeterService.getByRoomAndMonth(roomNumber, billingMonth));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

}