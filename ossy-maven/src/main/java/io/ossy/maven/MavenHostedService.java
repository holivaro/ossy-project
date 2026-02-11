package io.ossy.maven;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.service.ArtifactService;
import io.ossy.core.service.ChecksumService;
import io.ossy.maven.model.MavenArtifact;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MavenHostedService {

    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final ChecksumService checksumService;

    public Mono<Void> uploadArtifact(Repository repository, String path, byte[] data) {
        return Mono.fromRunnable(() -> {
            String storagePath = repository.getName() + "/" + path;

            storageService.store(storagePath, new ByteArrayInputStream(data), data.length);
            log.info("Uploaded artifact to {}: {}", repository.getName(), path);

            MavenArtifact mavenArtifact = MavenArtifact.fromPath(path);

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

            Map<String, String> checksums = checksumService.calculateChecksums(data);
            artifact.getChecksums().putAll(checksums);

            artifactService.save(artifact);
        });
    }

    public Mono<InputStream> getArtifact(Repository repository, String path) {
        return Mono.fromCallable(() -> {
            String storagePath = repository.getName() + "/" + path;

            if (!storageService.exists(storagePath)) {
                throw new RuntimeException("Artifact not found: " + path);
            }

            byte[] data = storageService.retrieve(storagePath).readAllBytes();

            // Verify checksum integrity
            artifactService.findByRepositoryAndPathWithChecksums(repository, path)
                    .ifPresent(artifact -> {
                        checksumService.verify(artifact, data);
                        artifactService.updateLastAccessed(artifact);
                    });

            return (InputStream) new ByteArrayInputStream(data);
        });
    }

    private String getContentType(String path) {
        if (path.endsWith(".jar")) return "application/java-archive";
        if (path.endsWith(".pom")) return "application/xml";
        if (path.endsWith(".xml")) return "application/xml";
        return "application/octet-stream";
    }
}