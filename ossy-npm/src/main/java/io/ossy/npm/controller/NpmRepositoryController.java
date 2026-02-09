package io.ossy.npm.controller;

import io.ossy.core.domain.RepositoryType;
import io.ossy.core.service.RepositoryService;
import io.ossy.npm.NpmHostedService;
import io.ossy.npm.NpmProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/npm")
@RequiredArgsConstructor
@Slf4j
public class NpmRepositoryController {
    
    private final RepositoryService repositoryService;
    private final NpmProxyService npmProxyService;
    private final NpmHostedService npmHostedService;
    
    @GetMapping("/{repoName}/{packageName}")
    public Mono<ResponseEntity<String>> getPackageMetadata(
            @PathVariable String repoName,
            @PathVariable String packageName) {
        
        log.info("GET package metadata for repository: {}, package: {}", repoName, packageName);
        
        return Mono.justOrEmpty(repositoryService.findByName(repoName))
            .flatMap(repo -> {
                if (repo.getType() == RepositoryType.NPM_PROXY) {
                    return npmProxyService.getPackageMetadata(repo, packageName);
                } else if (repo.getType() == RepositoryType.NPM_HOSTED) {
                    return npmHostedService.getPackageMetadata(repo, packageName);
                } else {
                    return Mono.error(new IllegalArgumentException("Unsupported repository type"));
                }
            })
            .map(metadata -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(metadata))
            .switchIfEmpty(Mono.error(new RuntimeException("Repository not found: " + repoName)))
            .onErrorResume(e -> {
                log.error("Error retrieving package metadata", e);
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
            });
    }
    
    @GetMapping("/{repoName}/{packageName}/-/{tarball}")
    public Mono<ResponseEntity<byte[]>> getPackageTarball(
            @PathVariable String repoName,
            @PathVariable String packageName,
            @PathVariable String tarball) {
        
        log.info("GET tarball for repository: {}, package: {}, tarball: {}", 
            repoName, packageName, tarball);
        
        return Mono.justOrEmpty(repositoryService.findByName(repoName))
            .flatMap(repo -> {
                if (repo.getType() == RepositoryType.NPM_PROXY) {
                    return npmProxyService.getPackageTarball(repo, packageName, tarball);
                } else if (repo.getType() == RepositoryType.NPM_HOSTED) {
                    return npmHostedService.getPackageTarball(repo, packageName, tarball);
                } else {
                    return Mono.error(new IllegalArgumentException("Unsupported repository type"));
                }
            })
            .map(data -> ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/gzip"))
                .body(data))
            .switchIfEmpty(Mono.error(new RuntimeException("Repository not found: " + repoName)))
            .onErrorResume(e -> {
                log.error("Error retrieving tarball", e);
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
            });
    }
    
    @PutMapping("/{repoName}/{packageName}")
    public Mono<ResponseEntity<Void>> publishPackage(
            @PathVariable String repoName,
            @PathVariable String packageName,
            @RequestBody String metadata) {
        
        log.info("PUT package for repository: {}, package: {}", repoName, packageName);
        
        return Mono.justOrEmpty(repositoryService.findByName(repoName))
            .flatMap(repo -> {
                if (repo.getType() == RepositoryType.NPM_HOSTED) {
                    return npmHostedService.publishPackage(repo, packageName, metadata)
                        .then(Mono.just(ResponseEntity.status(HttpStatus.CREATED).<Void>build()));
                } else {
                    return Mono.just(ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).<Void>build());
                }
            })
            .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }
}
