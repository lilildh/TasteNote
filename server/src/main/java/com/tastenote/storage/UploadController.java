package com.tastenote.storage;

import com.tastenote.common.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    private final StorageService storageService;

    public UploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/images")
    public ApiResponse<StoredObject> upload(@RequestParam("file") MultipartFile file,
                                            @RequestParam("usage") String usage) {
        return ApiResponse.ok(storageService.store(file, UploadUsage.fromRequest(usage)));
    }
}
