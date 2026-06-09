package com.tastenote.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tastenote.storage")
public record StorageProperties(String mode, String publicBaseUrl, String localDir, Minio minio) {
    public record Minio(String endpoint, String accessKey, String secretKey, String bucket) {
    }
}
