package io.ossy.core.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "artifacts", indexes = {
    @Index(name = "idx_artifact_path", columnList = "path"),
    @Index(name = "idx_artifact_repo", columnList = "repository_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Artifact {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;
    
    @Column(nullable = false)
    private String path;
    
    private String groupId;
    
    private String artifactId;
    
    private String version;
    
    @Column(nullable = false)
    private Long size;
    
    private String contentType;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "artifact_checksums", joinColumns = @JoinColumn(name = "artifact_id"))
    @MapKeyColumn(name = "algorithm")
    @Column(name = "checksum")
    @Builder.Default
    private Map<String, String> checksums = new HashMap<>();
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime lastAccessedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        lastAccessedAt = LocalDateTime.now();
    }
}
