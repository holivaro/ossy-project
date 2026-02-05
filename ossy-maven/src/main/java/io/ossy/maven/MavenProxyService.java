package io.ossy.maven;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.exception.ArtifactNotFoundException;
import io.ossy.core.service.ArtifactService;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class MavenProxyService {
    
    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final WebClient.Builder webClientBuilder;
    
    public Mono<InputStream> getArtifact(Repository repository, String path) {
        // Check if artifact exists in storage
        String storagePath = repository.getName() + "/" + path;
        
        if (storageService.exists(storagePath)) {
            log.debug("Artifact found in cache: {}", path);
            return Mono.fromCallable(() -> storageService.retrieve(storagePath));
        }
        
        // Proxy from remote repository
        String remoteUrl = repository.getRemoteUrl();
        if (remoteUrl == null) {
            return Mono.error(new ArtifactNotFoundException(path));
        }
        
        log.info("Proxying artifact from {}: {}", remoteUrl, path);
        
        return webClientBuilder.build()
            .get()
            .uri(remoteUrl + "/" + path)
            .retrieve()
            .bodyToMono(byte[].class)
            .doOnNext(data -> cacheArtifact(repository, path, data))
            .map(ByteArrayInputStream::new);
    }
    
    private void cacheArtifact(Repository repository, String path, byte[] data) {
        try {
            String storagePath = repository.getName() + "/" + path;
            storageService.store(storagePath, new ByteArrayInputStream(data), data.length);
            
            // Save metadata
            Artifact artifact = Artifact.builder()
                .repository(repository)
                .path(path)
                .size((long) data.length)
                .contentType(getContentType(path))
                .build();
            
            // Calculate checksums
            artifact.getChecksums().put("sha1", calculateSha1(data));
            artifact.getChecksums().put("md5", calculateMd5(data));
            
            artifactService.save(artifact);
            log.debug("Cached artifact: {}", path);
        } catch (Exception e) {
            log.error("Failed to cache artifact: {}", path, e);
        }
    }
    
    private String getContentType(String path) {
        if (path.endsWith(".jar")) return "application/java-archive";
        if (path.endsWith(".pom")) return "application/xml";
        if (path.endsWith(".xml")) return "application/xml";
        return "application/octet-stream";
    }
    
    private String calculateSha1(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return "";
        }
    }
    
    private String calculateMd5(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hash = digest.digest(data);
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return "";
        }
    }
}
