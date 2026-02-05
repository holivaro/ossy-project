package io.ossy.storage.s3;

import io.ossy.core.exception.StorageException;
import io.ossy.storage.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@ConditionalOnProperty(name = "ossy.storage.type", havingValue = "s3")
@Slf4j
public class S3StorageService implements StorageService {
    
    private final S3Client s3Client;
    private final String bucketName;
    
    public S3StorageService(S3Client s3Client, S3StorageProperties properties) {
        this.s3Client = s3Client;
        this.bucketName = properties.getBucketName();
        ensureBucketExists();
        log.info("S3 storage initialized with bucket: {}", bucketName);
    }
    
    private void ensureBucketExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            log.info("Created S3 bucket: {}", bucketName);
        }
    }
    
    @Override
    public void store(String path, InputStream data, long size) {
        try {
            s3Client.putObject(
                PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(path)
                    .build(),
                RequestBody.fromInputStream(data, size)
            );
            log.debug("Stored file in S3: {}", path);
        } catch (Exception e) {
            throw new StorageException("Failed to store file in S3: " + path, e);
        }
    }
    
    @Override
    public InputStream retrieve(String path) {
        try {
            return s3Client.getObject(
                GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(path)
                    .build()
            );
        } catch (Exception e) {
            throw new StorageException("Failed to retrieve file from S3: " + path, e);
        }
    }
    
    @Override
    public void delete(String path) {
        try {
            s3Client.deleteObject(
                DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(path)
                    .build()
            );
            log.debug("Deleted file from S3: {}", path);
        } catch (Exception e) {
            throw new StorageException("Failed to delete file from S3: " + path, e);
        }
    }
    
    @Override
    public boolean exists(String path) {
        try {
            s3Client.headObject(
                HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(path)
                    .build()
            );
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }
    
    @Override
    public List<String> list(String path) {
        try {
            ListObjectsV2Response response = s3Client.listObjectsV2(
                ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(path)
                    .build()
            );
            return response.contents().stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new StorageException("Failed to list files in S3: " + path, e);
        }
    }
    
    @Override
    public long getSize(String path) {
        try {
            HeadObjectResponse response = s3Client.headObject(
                HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(path)
                    .build()
            );
            return response.contentLength();
        } catch (Exception e) {
            throw new StorageException("Failed to get file size from S3: " + path, e);
        }
    }
}
