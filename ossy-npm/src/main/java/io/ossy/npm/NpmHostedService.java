package io.ossy.npm;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.service.ArtifactService;
import io.ossy.core.service.ChecksumService;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NpmHostedService {

    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final ChecksumService checksumService;

    public Mono<Void> publishPackage(Repository repository, String packageName, String metadata) {
        return Mono.fromRunnable(() -> {
            String storagePath = repository.getName() + "/" + packageName + "/package.json";
            storageService.store(storagePath,
                    new ByteArrayInputStream(metadata.getBytes()), metadata.length());
            log.info("Published package metadata: {}", packageName);
        });
    }

    public Mono<String> getPackageMetadata(Repository repository, String packageName) {
        return Mono.fromCallable(() -> {
            String storagePath = repository.getName() + "/" + packageName + "/package.json";
            if (!storageService.exists(storagePath)) {
                throw new RuntimeException("Package not found: " + packageName);
            }
            return new String(storageService.retrieve(storagePath).readAllBytes());
        });
    }

    public Mono<byte[]> getPackageTarball(Repository repository, String packageName, String tarball) {
        return Mono.fromCallable(() -> {
            String storagePath = repository.getName() + "/" + packageName + "/-/" + tarball;
            if (!storageService.exists(storagePath)) {
                throw new RuntimeException("Tarball not found: " + tarball);
            }

            byte[] data = storageService.retrieve(storagePath).readAllBytes();
            String artifactPath = packageName + "/-/" + tarball;

            // Verify checksum integrity
            artifactService.findByRepositoryAndPathWithChecksums(repository, artifactPath)
                    .ifPresent(artifact -> {
                        checksumService.verify(artifact, data);
                        artifactService.updateLastAccessed(artifact);
                    });

            return data;
        });
    }

    public Mono<Void> uploadTarball(Repository repository, String packageName,
                                    String tarball, byte[] data) {
        return Mono.fromRunnable(() -> {
            String storagePath = repository.getName() + "/" + packageName + "/-/" + tarball;
            storageService.store(storagePath, new ByteArrayInputStream(data), data.length);

            Artifact artifact = Artifact.builder()
                    .repository(repository)
                    .path(packageName + "/-/" + tarball)
                    .size((long) data.length)
                    .contentType("application/gzip")
                    .build();

            Map<String, String> checksums = checksumService.calculateChecksums(data);
            artifact.getChecksums().putAll(checksums);

            artifactService.save(artifact);
            log.info("Uploaded package tarball: {}", tarball);
        });
    }
}