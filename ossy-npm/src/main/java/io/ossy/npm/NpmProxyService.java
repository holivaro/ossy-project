package io.ossy.npm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.exception.ChecksumMismatchException;
import io.ossy.core.service.ArtifactService;
import io.ossy.core.service.ChecksumService;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NpmProxyService {

    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final ChecksumService checksumService;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    public Mono<String> getPackageMetadata(Repository repository, String packageName) {
        String storagePath = repository.getName() + "/" + packageName + "/package.json";

        if (storageService.exists(storagePath)) {
            log.debug("Package metadata found in cache: {}", packageName);
            return Mono.fromCallable(() ->
                    new String(storageService.retrieve(storagePath).readAllBytes()));
        }

        String remoteUrl = repository.getRemoteUrl();
        log.info("Proxying package metadata from {}: {}", remoteUrl, packageName);

        return webClientBuilder.build()
                .get()
                .uri(remoteUrl + "/" + packageName)
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(data -> cacheMetadata(repository, packageName, data));
    }

    public Mono<byte[]> getPackageTarball(Repository repository, String packageName, String tarball) {
        String storagePath = repository.getName() + "/" + packageName + "/-/" + tarball;
        String artifactPath = packageName + "/-/" + tarball;

        if (storageService.exists(storagePath)) {
            log.debug("Package tarball found in cache: {}", tarball);
            return Mono.fromCallable(() -> {
                byte[] data = storageService.retrieve(storagePath).readAllBytes();
                verifyChecksum(repository, artifactPath, data);
                return data;
            }).onErrorResume(ChecksumMismatchException.class, e -> {
                log.warn("Cache corrupted, re-fetching: {}", e.getMessage());
                invalidateCache(repository, artifactPath, storagePath);
                return proxyTarballFromRemote(repository, packageName, tarball);
            });
        }

        return proxyTarballFromRemote(repository, packageName, tarball);
    }

    private Mono<byte[]> proxyTarballFromRemote(Repository repository, String packageName, String tarball) {
        String remoteUrl = repository.getRemoteUrl();
        log.info("Proxying package tarball from {}: {}", remoteUrl, tarball);

        return webClientBuilder.build()
                .get()
                .uri(remoteUrl + "/" + packageName + "/-/" + tarball)
                .retrieve()
                .bodyToMono(byte[].class)
                .doOnNext(data -> {
                    // Verify against shasum from package metadata
                    String remoteShasum = extractShasumFromMetadata(repository, packageName, tarball);
                    if (remoteShasum != null) {
                        checksumService.verifyAgainstRemote("SHA-1", remoteShasum, data,
                                packageName + "/-/" + tarball);
                    }
                    cacheTarball(repository, packageName, tarball, data);
                });
    }

    private String extractShasumFromMetadata(Repository repository, String packageName, String tarball) {
        try {
            String metadataPath = repository.getName() + "/" + packageName + "/package.json";
            if (!storageService.exists(metadataPath)) {
                log.debug("No cached metadata to extract shasum for: {}", tarball);
                return null;
            }
            String metadata = new String(storageService.retrieve(metadataPath).readAllBytes());
            JsonNode root = objectMapper.readTree(metadata);
            JsonNode versions = root.get("versions");
            if (versions == null) {
                return null;
            }
            // Extract version from tarball name: e.g. "express-4.18.2.tgz" -> search all versions
            for (JsonNode versionNode : versions) {
                JsonNode dist = versionNode.get("dist");
                if (dist == null) continue;
                JsonNode tarballUrl = dist.get("tarball");
                if (tarballUrl != null && tarballUrl.asText().endsWith("/" + tarball)) {
                    JsonNode shasum = dist.get("shasum");
                    if (shasum != null) {
                        log.debug("Found shasum in metadata for {}: {}", tarball, shasum.asText());
                        return shasum.asText();
                    }
                }
            }
            log.debug("No shasum found in metadata for: {}", tarball);
            return null;
        } catch (Exception e) {
            log.warn("Failed to extract shasum from metadata for: {}", tarball, e);
            return null;
        }
    }

    private void verifyChecksum(Repository repository, String path, byte[] data) {
        artifactService.findByRepositoryAndPathWithChecksums(repository, path)
                .ifPresent(artifact -> checksumService.verify(artifact, data));
    }

    private void invalidateCache(Repository repository, String path, String storagePath) {
        try {
            storageService.delete(storagePath);
            artifactService.findByRepositoryAndPath(repository, path)
                    .ifPresent(artifactService::delete);
            log.info("Invalidated corrupted cache entry: {}", path);
        } catch (Exception e) {
            log.error("Failed to invalidate cache: {}", path, e);
        }
    }

    private void cacheMetadata(Repository repository, String packageName, String data) {
        try {
            String storagePath = repository.getName() + "/" + packageName + "/package.json";
            storageService.store(storagePath,
                    new ByteArrayInputStream(data.getBytes()), data.length());
            log.debug("Cached package metadata: {}", packageName);
        } catch (Exception e) {
            log.error("Failed to cache metadata: {}", packageName, e);
        }
    }

    private void cacheTarball(Repository repository, String packageName, String tarball, byte[] data) {
        try {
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
            log.debug("Cached package tarball: {}", tarball);
        } catch (Exception e) {
            log.error("Failed to cache tarball: {}", tarball, e);
        }
    }
}