package io.ossy.maven.controller;

import io.ossy.core.domain.RepositoryType;
import io.ossy.core.service.RepositoryService;
import io.ossy.maven.MavenHostedService;
import io.ossy.maven.MavenProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/repository")
@RequiredArgsConstructor
@Slf4j
public class MavenRepositoryController {
    
    private final RepositoryService repositoryService;
    private final MavenProxyService mavenProxyService;
    private final MavenHostedService mavenHostedService;
    
    @GetMapping("/{repoName}/**")
    public Mono<ResponseEntity<InputStreamResource>> getArtifact(
            @PathVariable String repoName,
            ServerWebExchange exchange) {
        
        String path = extractPath(exchange);
        log.info("GET request for repository: {}, path: {}", repoName, path);
        
        return repositoryService.findByName(repoName)
            .map(repo -> {
                if (repo.getType() == RepositoryType.MAVEN_PROXY) {
                    return mavenProxyService.getArtifact(repo, path);
                } else if (repo.getType() == RepositoryType.MAVEN_HOSTED) {
                    return mavenHostedService.getArtifact(repo, path);
                } else {
                    return Mono.<java.io.InputStream>error(
                        new IllegalArgumentException("Unsupported repository type"));
                }
            })
            .orElse(Mono.error(new RuntimeException("Repository not found: " + repoName)))
            .map(inputStream -> ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(inputStream)))
            .onErrorResume(e -> {
                log.error("Error retrieving artifact", e);
                return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
            });
    }
    
    @PutMapping("/{repoName}/**")
    public Mono<ResponseEntity<Void>> uploadArtifact(
            @PathVariable String repoName,
            @RequestBody byte[] data,
            ServerWebExchange exchange) {
        
        String path = extractPath(exchange);
        log.info("PUT request for repository: {}, path: {}, size: {}", repoName, path, data.length);
        
        return repositoryService.findByName(repoName)
            .map(repo -> {
                if (repo.getType() == RepositoryType.MAVEN_HOSTED) {
                    return mavenHostedService.uploadArtifact(repo, path, data)
                        .then(Mono.just(ResponseEntity.status(HttpStatus.CREATED).<Void>build()));
                } else {
                    return Mono.just(ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).<Void>build());
                }
            })
            .orElse(Mono.just(ResponseEntity.notFound().build()))
            .flatMap(mono -> mono);
    }
    
    private String extractPath(ServerWebExchange exchange) {
        String fullPath = exchange.getRequest().getPath().value();
        String[] parts = fullPath.split("/", 4);
        return parts.length > 3 ? parts[3] : "";
    }
}
