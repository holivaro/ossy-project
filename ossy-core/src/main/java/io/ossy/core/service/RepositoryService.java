package io.ossy.core.service;

import io.ossy.core.domain.Repository;
import io.ossy.core.domain.RepositoryType;
import io.ossy.core.repository.RepositoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RepositoryService {
    
    private final RepositoryRepository repositoryRepository;
    
    @Transactional(readOnly = true)
    public List<Repository> findAll() {
        return repositoryRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Repository> findById(Long id) {
        return repositoryRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<Repository> findByName(String name) {
        return repositoryRepository.findByName(name);
    }
    
    @Transactional(readOnly = true)
    public List<Repository> findByType(RepositoryType type) {
        return repositoryRepository.findByType(type);
    }
    
    @Transactional
    public Repository create(Repository repository) {
        log.info("Creating repository: {}", repository.getName());
        return repositoryRepository.save(repository);
    }
    
    @Transactional
    public Repository update(Repository repository) {
        log.info("Updating repository: {}", repository.getName());
        return repositoryRepository.save(repository);
    }
    
    @Transactional
    public void delete(Long id) {
        log.info("Deleting repository with id: {}", id);
        repositoryRepository.deleteById(id);
    }
}
