package io.ossy.core.repository;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository as SpringRepository;

import java.util.List;
import java.util.Optional;

@SpringRepository
public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    Optional<Artifact> findByRepositoryAndPath(Repository repository, String path);
    List<Artifact> findByRepository(Repository repository);
    List<Artifact> findByGroupIdAndArtifactId(String groupId, String artifactId);
}
