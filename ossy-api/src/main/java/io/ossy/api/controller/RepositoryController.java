package io.ossy.api.controller;

import io.ossy.api.dto.ArtifactDto;
import io.ossy.api.dto.CreateRepositoryRequest;
import io.ossy.api.dto.RepositoryDto;
import io.ossy.api.mapper.ArtifactMapper;
import io.ossy.api.mapper.RepositoryMapper;
import io.ossy.core.service.ArtifactService;
import io.ossy.core.service.RepositoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/repositories")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;
    private final RepositoryMapper repositoryMapper;
    private final ArtifactService artifactService;
    private final ArtifactMapper artifactMapper;
    
    @GetMapping
    public Flux<RepositoryDto> getAllRepositories() {
        return Flux.fromIterable(repositoryService.findAll())
            .map(repositoryMapper::toDto);
    }
    
    @GetMapping("/{id}")
    public Mono<ResponseEntity<RepositoryDto>> getRepository(@PathVariable Long id) {
        return Mono.fromCallable(() -> repositoryService.findById(id)
            .map(repositoryMapper::toDto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build()));
    }
    
    @PostMapping
    public Mono<ResponseEntity<RepositoryDto>> createRepository(
            @Valid @RequestBody CreateRepositoryRequest request) {
        return Mono.fromCallable(() -> {
            var repository = repositoryMapper.toEntity(request);
            var saved = repositoryService.create(repository);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(repositoryMapper.toDto(saved));
        });
    }
    
    @PutMapping("/{id}")
    public Mono<ResponseEntity<RepositoryDto>> updateRepository(
            @PathVariable Long id,
            @Valid @RequestBody CreateRepositoryRequest request) {
        return Mono.fromCallable(() -> repositoryService.findById(id)
            .map(existing -> {
                existing.setName(request.getName());
                existing.setType(request.getType());
                existing.setRemoteUrl(request.getRemoteUrl());
                existing.setEnabled(request.getEnabled());
                existing.setConfig(request.getConfig());
                var updated = repositoryService.update(existing);
                return ResponseEntity.ok(repositoryMapper.toDto(updated));
            })
            .orElse(ResponseEntity.notFound().build()));
    }
    
    @GetMapping("/{id}/artifacts")
    public Mono<ResponseEntity<Flux<ArtifactDto>>> getArtifactsByRepository(@PathVariable Long id) {
        return Mono.fromCallable(() -> repositoryService.findById(id))
            .map(optionalRepo -> optionalRepo
                .map(repo -> ResponseEntity.ok(
                    Flux.fromIterable(artifactService.findByRepository(repo))
                        .map(artifactMapper::toDto)))
                .orElse(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteRepository(@PathVariable Long id) {
        return Mono.fromRunnable(() -> repositoryService.delete(id))
            .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }
}
