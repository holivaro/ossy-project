package io.ossy.npm;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.service.ArtifactService;
import io.ossy.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class NpmProxyService {
    
    private final StorageService storageService;
    private final ArtifactService artifactService;
    private final WebClient.Builder webClientBuilder;
    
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
        
        if (storageService.exists(storagePath)) {
            log.debug("Package tarball found in cache: {}", tarball);
            return Mono.fromCallable(() -> storageService.retrieve(storagePath).readAllBytes());
        }
        
        String remoteUrl = repository.getRemoteUrl();
        log.info("Proxying package tarball from {}: {}", remoteUrl, tarball);
        
        return webClientBuilder.build()
            .get()
            .uri(remoteUrl + "/" + packageName + "/-/" + tarball)
            .retrieve()
            .bodyToMono(byte[].class)
            .doOnNext(data -> cacheTarball(repository, packageName, tarball, data));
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
            
            artifactService.save(artifact);
            log.debug("Cached package tarball: {}", tarball);
        } catch (Exception e) {
            log.error("Failed to cache tarball: {}", tarball, e);
        }
    }
}
