package com.cozinhaconecta.services;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.Set;

@Service
public class FileStorageService {

    private static final Path UPLOAD_ROOT = Paths.get("uploads");
    private static final Path CARDAPIO_DIR = UPLOAD_ROOT.resolve("cardapio");

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    private static final Map<String, String> CT_TO_EXT = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp"
    );

    public String salvarParaItem(String itemId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo vazio.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Tipo de arquivo não suportado: " + contentType);
        }
        try {
            if (!Files.exists(CARDAPIO_DIR)) {
                Files.createDirectories(CARDAPIO_DIR);
            }

            String ext = getExtension(file, contentType);
            deleteExistingForItem(itemId);

            Path destino = CARDAPIO_DIR.resolve(itemId + "." + ext);
            Files.copy(file.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            String relativeUrl = "/uploads/cardapio/" + itemId + "." + ext;
            String version = String.valueOf(System.currentTimeMillis());
            return relativeUrl + "?v=" + version;

        } catch (IOException e) {
            throw new RuntimeException("Falha ao salvar arquivo", e);
        }
    }

    private void deleteExistingForItem(String itemId) throws IOException {
        if (!Files.exists(CARDAPIO_DIR)) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(CARDAPIO_DIR, itemId + ".*")) {
            for (Path p : stream) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private String getExtension(MultipartFile file, String contentType) {
        String byCt = CT_TO_EXT.get(contentType);
        if (byCt != null) return byCt;

        String original = StringUtils.cleanPath(file.getOriginalFilename());
        if (original != null) {
            int idx = original.lastIndexOf('.');
            if (idx != -1 && idx < original.length() - 1) {
                String ext = original.substring(idx + 1).toLowerCase();
                if (Set.of("jpg", "jpeg", "png", "gif", "webp").contains(ext)) {
                    if (ext.equals("jpeg")) return "jpg";
                    return ext;
                }
            }
        }
        return "png";
    }
}