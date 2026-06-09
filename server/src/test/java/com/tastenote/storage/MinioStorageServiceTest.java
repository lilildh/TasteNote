package com.tastenote.storage;

import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MinioStorageServiceTest {
    @Test
    void uploadedObjectUrlsArePubliclyReadable() throws Exception {
        StorageProperties properties = new StorageProperties(
                "minio",
                "http://localhost:9000/tastenote",
                null,
                new StorageProperties.Minio("http://localhost:9000", "tastenote", "tastenote123", "tastenote")
        );
        MinioStorageService service = new MinioStorageService(properties);
        MinioClient client = mock(MinioClient.class);
        ReflectionTestUtils.setField(service, "client", client);
        when(client.bucketExists(any(BucketExistsArgs.class))).thenReturn(true);
        MockMultipartFile file = new MockMultipartFile("file", "dish.png", "image/png", "image".getBytes());

        StoredObject storedObject = service.store(file, UploadUsage.NOTE);

        ArgumentCaptor<SetBucketPolicyArgs> policyArgs = ArgumentCaptor.forClass(SetBucketPolicyArgs.class);
        InOrder calls = inOrder(client);
        calls.verify(client).bucketExists(any(BucketExistsArgs.class));
        calls.verify(client).setBucketPolicy(policyArgs.capture());
        calls.verify(client).putObject(any(PutObjectArgs.class));

        assertThat(policyArgs.getValue().bucket()).isEqualTo("tastenote");
        assertThat(policyArgs.getValue().config())
                .contains("s3:GetObject")
                .contains("arn:aws:s3:::tastenote/*");
        assertThat(storedObject.url()).startsWith("http://localhost:9000/tastenote/");
        assertThat(storedObject.objectKey()).startsWith("notes/");
    }
}
