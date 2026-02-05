package io.ossy.storage.s3;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ossy.storage.s3")
@Data
public class S3StorageProperties {
    private String bucketName = "ossy-artifacts";
    private String region = "us-east-1";
    private String endpoint;
}
