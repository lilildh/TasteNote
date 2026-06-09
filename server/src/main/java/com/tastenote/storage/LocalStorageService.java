package com.tastenote.storage;

import com.tastenote.common.BusinessException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
@EnableConfigurationProperties(StorageProperties.class)
@ConditionalOnProperty(name = "tastenote.storage.mode", havingValue = "local")
public class LocalStorageService implements StorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final StorageProperties properties;

    public LocalStorageService(StorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public StoredObject store(MultipartFile file, UploadUsage usage) {
        validate(file);
        try {
            String objectKey = usage.prefix() + "/" + LocalDate.now() + "/" + UUID.randomUUID() + extension(file.getOriginalFilename());
            Path target = Path.of(properties.localDir()).resolve(objectKey);
            Files.createDirectories(target.getParent());
            file.transferTo(target);
            return new StoredObject(properties.publicBaseUrl() + "/" + objectKey, objectKey, file.getSize(), file.getContentType());
        } catch (Exception ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "本地图片存储失败: " + ex.getMessage());
        }
    }

    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw BusinessException.badRequest("图片不能为空");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw BusinessException.badRequest("仅支持 jpg、png、webp、gif 图片");
        }
    }

    private String extension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.'));
    }
}
