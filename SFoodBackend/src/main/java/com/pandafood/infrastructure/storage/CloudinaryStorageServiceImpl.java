package com.pandafood.infrastructure.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class CloudinaryStorageServiceImpl implements StorageService {

    private final Cloudinary cloudinary;
    private final String serverPort;

    public CloudinaryStorageServiceImpl(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret,
            @Value("${server.port:8888}") String serverPort
    ) {
        this.serverPort = serverPort;
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    @Override
    public String uploadFile(MultipartFile file, String folderName) {
        String safeFolder = (folderName != null && !folderName.isBlank())
                ? folderName.replaceAll("[^a-zA-Z0-9_-]", "")
                : "general";
        if (safeFolder.isEmpty()) safeFolder = "general";

        String ext = resolveExtension(file);
        File tempFile = null;
        try {
            // Stream qua file tạm trên ổ đĩa để không nạp toàn bộ video vào RAM (tránh tràn RAM 512MB)
            tempFile = Files.createTempFile("sfood-upload-", ext).toFile();
            file.transferTo(tempFile);

            if (cloudinary.config.apiKey != null && !cloudinary.config.apiKey.isEmpty()) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> uploadResult = cloudinary.uploader().upload(
                            tempFile,
                            ObjectUtils.asMap(
                                    "folder", "pandafood/" + safeFolder,
                                    "resource_type", "auto"
                            )
                    );
                    return (String) uploadResult.get("secure_url");
                } catch (Exception e) {
                    log.warn("Cloudinary upload failed, falling back to local disk storage: {}", e.getMessage());
                }
            }

            return saveTempFileToLocalDisk(tempFile, ext, safeFolder);
        } catch (IOException e) {
            log.error("File upload failed: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu tệp tải lên: " + e.getMessage(), e);
        } finally {
            if (tempFile != null && tempFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tempFile.delete();
            }
        }
    }

    private String resolveExtension(MultipartFile file) {
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            String candidate = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
            if (candidate.matches("\\.[a-z0-9]{2,5}")) {
                return candidate;
            }
        }
        String contentType = file.getContentType();
        if (contentType != null) {
            if (contentType.contains("png")) return ".png";
            if (contentType.contains("webp")) return ".webp";
            if (contentType.contains("mp4")) return ".mp4";
            if (contentType.contains("webm")) return ".webm";
            if (contentType.contains("quicktime")) return ".mov";
        }
        return ".jpg";
    }

    private String saveTempFileToLocalDisk(File tempFile, String ext, String folder) throws IOException {
        String filename = UUID.randomUUID() + ext;
        Path dir = Paths.get("uploads", folder).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        Files.copy(tempFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

        String baseUrl;
        try {
            baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        } catch (Exception ignored) {
            baseUrl = "http://127.0.0.1:" + serverPort;
        }
        return baseUrl + "/uploads/" + folder + "/" + filename;
    }

    @Override
    public void deleteFile(String publicUrl) {
        log.info("Deleting file from storage: {}", publicUrl);
    }
}
