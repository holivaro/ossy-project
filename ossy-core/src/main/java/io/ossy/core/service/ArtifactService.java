package io.ossy.core.service;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import io.ossy.core.repository.ArtifactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArtifactService {
    
    private final ArtifactRepository artifactRepository;
    
    @Transactional(readOnly = true)
    public Optional<Artifact> findByRepositoryAndPath(Repository repository, String path) {
        return artifactRepository.findByRepositoryAndPath(repository, path);
    }

    @Transactional(readOnly = true)
    public Optional<Artifact> findByRepositoryAndPathWithChecksums(Repository repository, String path) {
        return artifactRepository.findByRepositoryAndPathWithChecksums(repository, path);
    }
    
    @Transactional(readOnly = true)
    public List<Artifact> findByRepository(Repository repository) {
        return artifactRepository.findByRepository(repository);
    }
    
    @Transactional
    public Artifact save(Artifact artifact) {
        log.info("Saving artifact: {} in repository: {}", 
            artifact.getPath(), artifact.getRepository().getName());
        return artifactRepository.save(artifact);
    }
    
    @Transactional
    public void updateLastAccessed(Artifact artifact) {
        artifact.setLastAccessedAt(LocalDateTime.now());
        artifactRepository.save(artifact);
    }
    
    @Transactional
    public void delete(Artifact artifact) {
        log.info("Deleting artifact: {}", artifact.getPath());
        artifactRepository.delete(artifact);
    }
}
