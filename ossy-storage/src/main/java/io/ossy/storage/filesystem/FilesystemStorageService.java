package io.ossy.storage.filesystem;

import io.ossy.core.exception.StorageException;
import io.ossy.storage.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@ConditionalOnProperty(name = "ossy.storage.type", havingValue = "filesystem", matchIfMissing = true)
@Slf4j
public class FilesystemStorageService implements StorageService {
    
    private final Path basePath;
    
    public FilesystemStorageService(FilesystemStorageProperties properties) {
        this.basePath = Paths.get(properties.getBasePath());
        try {
            Files.createDirectories(basePath);
            log.info("Filesystem storage initialized at: {}", basePath);
        } catch (IOException e) {
            throw new StorageException("Failed to initialize storage directory", e);
        }
    }
    
    @Override
    public void store(String path, InputStream data, long size) {
        Path targetPath = basePath.resolve(path);
        try {
            Files.createDirectories(targetPath.getParent());
            Files.copy(data, targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Stored file: {}", path);
        } catch (IOException e) {
            throw new StorageException("Failed to store file: " + path, e);
        }
    }
    
    @Override
    public InputStream retrieve(String path) {
        Path targetPath = basePath.resolve(path);
        try {
            return Files.newInputStream(targetPath);
        } catch (IOException e) {
            throw new StorageException("Failed to retrieve file: " + path, e);
        }
    }
    
    @Override
    public void delete(String path) {
        Path targetPath = basePath.resolve(path);
        try {
            Files.deleteIfExists(targetPath);
            log.debug("Deleted file: {}", path);
        } catch (IOException e) {
            throw new StorageException("Failed to delete file: " + path, e);
        }
    }
    
    @Override
    public boolean exists(String path) {
        return Files.exists(basePath.resolve(path));
    }
    
    @Override
    public List<String> list(String path) {
        Path targetPath = basePath.resolve(path);
        try (Stream<Path> paths = Files.walk(targetPath)) {
            return paths
                .filter(Files::isRegularFile)
                .map(basePath::relativize)
                .map(Path::toString)
                .collect(Collectors.toList());
        } catch (IOException e) {
            throw new StorageException("Failed to list files: " + path, e);
        }
    }
    
    @Override
    public long getSize(String path) {
        Path targetPath = basePath.resolve(path);
        try {
            return Files.size(targetPath);
        } catch (IOException e) {
            throw new StorageException("Failed to get file size: " + path, e);
        }
    }
}
