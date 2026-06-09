package com.tastenote.storage;

import com.tastenote.common.BusinessException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
@EnableConfigurationProperties(StorageProperties.class)
@ConditionalOnProperty(name = "tastenote.storage.mode", havingValue = "minio", matchIfMissing = true)
public class MinioStorageService implements StorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final StorageProperties properties;
    private final MinioClient client;

    public MinioStorageService(StorageProperties properties) {
        this.properties = properties;
        StorageProperties.Minio minio = properties.minio();
        this.client = MinioClient.builder()
                .endpoint(minio.endpoint())
                .credentials(minio.accessKey(), minio.secretKey())
                .build();
    }

    @Override
    public StoredObject store(MultipartFile file, UploadUsage usage) {
        validate(file);
        try {
            String bucket = properties.minio().bucket();
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            ensurePublicRead(bucket);
            String objectKey = usage.prefix() + "/" + LocalDate.now() + "/" + UUID.randomUUID() + extension(file.getOriginalFilename());
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build());
            return new StoredObject(properties.publicBaseUrl() + "/" + objectKey, objectKey, file.getSize(), file.getContentType());
        } catch (Exception ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "MinIO 上传失败: " + ex.getMessage());
        }
    }

    private void ensurePublicRead(String bucket) throws Exception {
        String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": {"AWS": ["*"]},
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucket);
        client.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucket).config(policy).build());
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
