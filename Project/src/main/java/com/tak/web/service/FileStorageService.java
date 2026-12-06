package com.tak.web.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadPath;
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".webp");
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public FileStorageService(@Value("${app.upload.dir:./uploads/}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        File dir = this.uploadPath.toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public String storeFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Validate MIME type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Invalid file type! Only JPG, PNG, and WebP images are allowed.");
        }

        // Validate extension
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Invalid file extension! Only JPG, PNG, and WebP images are allowed.");
        }

        // Generate sanitized unique filename
        String fileName = "flat_" + UUID.randomUUID() + extension;
        Path targetLocation = this.uploadPath.resolve(fileName).normalize();

        // Prevent path traversal
        if (!targetLocation.startsWith(this.uploadPath)) {
            throw new SecurityException("Cannot store file outside upload directory!");
        }

        byte[] bytes = file.getBytes();
        if (!hasValidImageSignature(bytes, extension)) {
            throw new IllegalArgumentException("Invalid image file content! Binary signature does not match JPG, PNG, or WebP.");
        }

        Files.write(targetLocation, bytes);

        return "/uploads/" + fileName;
    }

    private boolean hasValidImageSignature(byte[] bytes, String extension) {
        if (bytes == null || bytes.length < 12) {
            return false;
        }
        return switch (extension) {
            case ".jpg", ".jpeg" -> (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF;
            case ".png" -> (bytes[0] & 0xFF) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G';
            case ".webp" -> bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
                    && bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
            default -> false;
        };
    }

    public boolean deleteFile(String webPath) {
        if (webPath == null || !webPath.startsWith("/uploads/")) {
            return false;
        }
        try {
            String fileName = webPath.substring("/uploads/".length());
            Path filePath = this.uploadPath.resolve(fileName).normalize();
            if (filePath.startsWith(this.uploadPath) && Files.exists(filePath)) {
                return Files.deleteIfExists(filePath);
            }
        } catch (Exception ignored) {}
        return false;
    }

    public Path getUploadPath() {
        return this.uploadPath;
    }
}
