package com.tak.web.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new FileStorageService(tempDir.toString());
    }

    @Test
    void storeFile_rejectsSpoofedMimeWithNonImageBytes() {
        byte[] fakeExeBytes = "MZ\u0090\u0000disguised-executable-payload".getBytes();
        MockMultipartFile spoofed = new MockMultipartFile(
                "photos",
                "exploit.jpg",
                "image/jpeg",
                fakeExeBytes
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> storageService.storeFile(spoofed));
        assertTrue(ex.getMessage().contains("Binary signature"));
    }

    @Test
    void storeFile_acceptsValidPngSignature() throws IOException {
        byte[] validPng = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D};
        MockMultipartFile png = new MockMultipartFile(
                "photos",
                "living-room.png",
                "image/png",
                validPng
        );

        String path = storageService.storeFile(png);
        assertNotNull(path);
        assertTrue(path.startsWith("/uploads/flat_"));
        assertTrue(path.endsWith(".png"));
    }
}
