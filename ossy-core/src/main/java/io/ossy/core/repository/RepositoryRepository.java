package io.ossy.core.repository;

import io.ossy.core.domain.Repository;
import io.ossy.core.domain.RepositoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository as SpringRepository;

import java.util.List;
import java.util.Optional;

@SpringRepository
public interface RepositoryRepository extends JpaRepository<Repository, Long> {
    Optional<Repository> findByName(String name);
    List<Repository> findByType(RepositoryType type);
    List<Repository> findByEnabled(Boolean enabled);
}
