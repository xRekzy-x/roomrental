package com.hung.roomrental.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class CloudinaryAsyncService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryAsyncService.class);
    private final Cloudinary cloudinary;

    public CloudinaryAsyncService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Async("taskExecutor")
    public void destroyImageAsync(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            log.warn("Không thể xóa ảnh Cloudinary cũ ({}): {}", publicId, e.getMessage());
        }
    }
}
