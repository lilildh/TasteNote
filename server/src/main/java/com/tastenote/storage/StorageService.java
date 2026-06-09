package com.tastenote.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    StoredObject store(MultipartFile file, UploadUsage usage);
}
