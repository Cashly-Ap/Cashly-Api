package com.cashly.cashly_api.shared.storage.infrastructure.web;

import org.springframework.security.access.prepost.PreAuthorize;
import com.cashly.cashly_api.shared.storage.domain.exceptions.FileNotFoundException;
import com.cashly.cashly_api.shared.storage.domain.services.FileStorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private static final java.util.Set<String> IDENTITY_MEDIA_PREFIXES = java.util.Set
            .of("users/", "company/");

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/**")
    @PreAuthorize("hasAuthority('CATALOG_PRODUCTS_VIEW_DETAIL')")
    public ResponseEntity<byte[]> serveFile(HttpServletRequest request) {
        String filePath = resolveSafePath(request);
        if (filePath == null) {
            return ResponseEntity.notFound().build();
        }
        if (IDENTITY_MEDIA_PREFIXES.stream()
                .anyMatch(filePath::startsWith)) {
            return ResponseEntity.notFound().build();
        }

        if (!fileStorageService.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        try {
            byte[] content = fileStorageService.load(filePath);
            String contentType = detectContentType(filePath);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                    .body(content);
        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    private String resolveSafePath(HttpServletRequest request) {
        String raw = request.getRequestURI().replaceFirst("/api/files/", "");
        if (raw.isBlank()) {
            return null;
        }
        String decoded = java.net.URLDecoder.decode(raw,
                java.nio.charset.StandardCharsets.UTF_8);
        if (decoded.indexOf('\0') >= 0) {
            return null;
        }
        String normalized = java.nio.file.Path.of(decoded).normalize()
                .toString().replace('\\', '/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isBlank() || normalized.equals("..")
                || normalized.startsWith("../") || normalized.contains("/../")
                || normalized.contains(":/")) {
            return null;
        }
        return normalized;
    }

    private String detectContentType(String filename) {
        if (filename == null)
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        String lower = filename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg"))
            return MediaType.IMAGE_JPEG_VALUE;
        if (lower.endsWith(".png"))
            return MediaType.IMAGE_PNG_VALUE;
        if (lower.endsWith(".gif"))
            return "image/gif";
        if (lower.endsWith(".webp"))
            return "image/webp";
        if (lower.endsWith(".pdf"))
            return MediaType.APPLICATION_PDF_VALUE;
        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}
