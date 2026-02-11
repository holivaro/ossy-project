package io.ossy.maven;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.exception.ArtifactNotFoundException;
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
import java.io.InputStream;
import java.net.URI;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MavenProxyService {

    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final ChecksumService checksumService;
    private final WebClient.Builder webClientBuilder;

    public Mono<InputStream> getArtifact(Repository repository, String path) {
        String storagePath = repository.getName() + "/" + path;

        if (storageService.exists(storagePath)) {
            log.debug("Artifact found in cache: {}", path);
            return Mono.fromCallable(() -> {
                byte[] data = storageService.retrieve(storagePath).readAllBytes();
                verifyChecksum(repository, path, data);
                return (InputStream) new ByteArrayInputStream(data);
            }).onErrorResume(ChecksumMismatchException.class, e -> {
                log.warn("Cache corrupted, re-fetching: {}", e.getMessage());
                invalidateCache(repository, path, storagePath);
                return proxyFromRemote(repository, path);
            });
        }

        return proxyFromRemote(repository, path);
    }

    private Mono<InputStream> proxyFromRemote(Repository repository, String path) {
        String remoteUrl = repository.getRemoteUrl();
        if (remoteUrl == null) {
            return Mono.error(new ArtifactNotFoundException(path));
        }

        log.info("Proxying artifact from {}: {}", remoteUrl, path);

        WebClient webClient = webClientBuilder.build();
        String baseUrl = remoteUrl + "/" + path;

        // 3 parallele Downloads starten: Artefakt + SHA1-Datei + MD5-Datei
        // z.B. junit-4.13.2.jar, junit-4.13.2.jar.sha1, junit-4.13.2.jar.md5
        Mono<byte[]> artifactMono = webClient.get()
                .uri(URI.create(baseUrl))
                .retrieve()
                .bodyToMono(byte[].class);

        Mono<String> sha1Mono = fetchRemoteChecksum(webClient, baseUrl + ".sha1");
        Mono<String> md5Mono = fetchRemoteChecksum(webClient, baseUrl + ".md5");

        // Mono.zip wartet bis alle 3 Downloads abgeschlossen sind
        // und buendelt die Ergebnisse in einem Tuple3
        return Mono.zip(artifactMono, sha1Mono, md5Mono)
                .flatMap(tuple -> {
                    // tuple.getT1() = heruntergeladene Artefakt-Bytes (z.B. junit-4.13.2.jar)
                    byte[] data = tuple.getT1();
                    // tuple.getT2() = Inhalt der .sha1-Datei (z.B. "da39a3ee5e6b...")
                    String remoteSha1 = tuple.getT2();
                    // tuple.getT3() = Inhalt der .md5-Datei (z.B. "d41d8cd98f00...")
                    String remoteMd5 = tuple.getT3();

                    // Remote-Checksum gegen die berechnete Checksum des Artefakts pruefen
                    verifyAgainstRemoteChecksums(data, remoteSha1, remoteMd5, path);

                    // Erst nach erfolgreicher Verifizierung wird gecacht
                    cacheArtifact(repository, path, data);
                    return Mono.just((InputStream) new ByteArrayInputStream(data));
                });
    }

    private Mono<String> fetchRemoteChecksum(WebClient webClient, String url) {
        log.info("Fetching remote checksum: {}", url);
        return webClient.get()
                .uri(URI.create(url))
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(checksum -> log.info("Remote checksum fetched from {}: {}", url, checksum.trim()))
                .onErrorResume(e -> {
                    log.warn("Checksum file not available: {} - {}", url, e.getMessage());
                    return Mono.empty();
                })
                .defaultIfEmpty("");
    }

    private void verifyAgainstRemoteChecksums(byte[] data, String remoteSha1, String remoteMd5, String path) {
        if (!remoteSha1.isBlank()) {
            checksumService.verifyAgainstRemote("SHA-1", remoteSha1, data, path);
        } else if (!remoteMd5.isBlank()) {
            checksumService.verifyAgainstRemote("MD5", remoteMd5, data, path);
        } else {
            throw new ChecksumMismatchException("SHA-1/MD5", "expected", "none", path);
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

    private void cacheArtifact(Repository repository, String path, byte[] data) {
        try {
            String storagePath = repository.getName() + "/" + path;
            storageService.store(storagePath, new ByteArrayInputStream(data), data.length);

            Artifact artifact = Artifact.builder()
                    .repository(repository)
                    .path(path)
                    .size((long) data.length)
                    .contentType(getContentType(path))
                    .build();

            Map<String, String> checksums = checksumService.calculateChecksums(data);
            artifact.getChecksums().putAll(checksums);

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
}
