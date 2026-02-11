package io.ossy.core.repository;

import io.ossy.core.domain.Artifact;
import io.ossy.core.domain.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository
public interface ArtifactRepository extends JpaRepository<Artifact, Long> {
    Optional<Artifact> findByRepositoryAndPath(Repository repository, String path);

    @Query("SELECT a FROM Artifact a LEFT JOIN FETCH a.checksums WHERE a.repository = :repository AND a.path = :path")
    Optional<Artifact> findByRepositoryAndPathWithChecksums(@Param("repository") Repository repository, @Param("path") String path);

    List<Artifact> findByRepository(Repository repository);
    List<Artifact> findByGroupIdAndArtifactId(String groupId, String artifactId);
}
