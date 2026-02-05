package io.ossy.storage.filesystem;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ossy.storage.filesystem")
@Data
public class FilesystemStorageProperties {
    private String basePath = "./data/storage";
}
