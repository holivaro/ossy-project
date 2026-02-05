package io.ossy.maven;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.service.ArtifactService;
import io.ossy.maven.model.MavenArtifact;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class MavenHostedService {
    
    private final StorageService storageService;
    private final ArtifactService artifactService;
    
    public Mono<Void> uploadArtifact(Repository repository, String path, byte[] data) {
        return Mono.fromRunnable(() -> {
            String storagePath = repository.getName() + "/" + path;
            
            // Store artifact
            storageService.store(storagePath, new ByteArrayInputStream(data), data.length);
            log.info("Uploaded artifact to {}: {}", repository.getName(), path);
            
            // Parse Maven coordinates
            MavenArtifact mavenArtifact = MavenArtifact.fromPath(path);
            
            // Save metadata
            Artifact artifact = Artifact.builder()
                .repository(repository)
                .path(path)
                .size((long) data.length)
                .contentType(getContentType(path))
                .build();
            
            if (mavenArtifact != null) {
                artifact.setGroupId(mavenArtifact.getGroupId());
                artifact.setArtifactId(mavenArtifact.getArtifactId());
                artifact.setVersion(mavenArtifact.getVersion());
            }
            
            // Calculate checksums
            artifact.getChecksums().put("sha1", calculateSha1(data));
            artifact.getChecksums().put("md5", calculateMd5(data));
            
            artifactService.save(artifact);
        });
    }
    
    public Mono<InputStream> getArtifact(Repository repository, String path) {
        return Mono.fromCallable(() -> {
            String storagePath = repository.getName() + "/" + path;
            
            if (!storageService.exists(storagePath)) {
                throw new RuntimeException("Artifact not found: " + path);
            }
            
            // Update last accessed time
            artifactService.findByRepositoryAndPath(repository, path)
                .ifPresent(artifactService::updateLastAccessed);
            
            return storageService.retrieve(storagePath);
        });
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
