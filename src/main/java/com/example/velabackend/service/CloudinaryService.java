package com.example.velabackend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;


    public String uploadFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        log.info("Action.uploadFile.start for file: {}, size: {} bytes, type: {}",
                originalFilename,
                file.getSize(),
                file.getContentType());

        try {

            if (file.isEmpty()) {
                throw new IllegalArgumentException("Fayl boşdur");
            }


            File tempFile = File.createTempFile("cloudinary_", "_" + originalFilename);

            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(file.getBytes());
            }

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    tempFile,
                    ObjectUtils.emptyMap()
            );

            tempFile.delete();

            String imageUrl = uploadResult.get("secure_url").toString();
            log.info("Action.uploadFile.success for file: {}, URL: {}", originalFilename, imageUrl);

            return imageUrl;

        } catch (Exception e) {
            log.error("Action.uploadFile.error for file: {}", originalFilename, e);
            log.error("Error details: {}", e.getMessage());

            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    /**
     * more file
     */
    public List<String> uploadMultipleFiles(MultipartFile[] files) {
        List<String> uploadedUrls = new ArrayList<>();

        if (files == null || files.length == 0) {
            log.info("No files to upload");
            return uploadedUrls;
        }

        log.info("Action.uploadMultipleFiles.start: {} files to upload", files.length);

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                try {
                    String url = uploadFile(file);
                    uploadedUrls.add(url);
                } catch (Exception e) {
                    log.error("Failed to upload file: {}", file.getOriginalFilename(), e);
                    // Bir fayl xəta versə belə, digərləri yüklənməyə davam edir
                }
            }
        }

        log.info("Action.uploadMultipleFiles.success: {} files uploaded successfully", uploadedUrls.size());
        return uploadedUrls;
    }

    /**
     * Çoxlu fayl yükləyir və JSON formatında URL-ləri qaytarır
     * @param files Yüklənəcək şəkil faylları
     * @return URL-lərin listi (JSON serializable)
     */
    public List<String> uploadProductImages(MultipartFile[] files) {
        return uploadMultipleFiles(files);
    }
}
