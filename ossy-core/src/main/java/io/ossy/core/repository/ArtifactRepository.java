package io.ossy.core.repository;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository
public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    Optional<Artifact> findByRepositoryAndPath(Repository repository, String path);
    List<Artifact> findByRepository(Repository repository);
    List<Artifact> findByGroupIdAndArtifactId(String groupId, String artifactId);
}
