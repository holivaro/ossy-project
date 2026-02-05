package io.ossy.api.dto;

import io.ossy.core.domain.RepositoryType;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class RepositoryDto {
    private Long id;
    private String name;
    private RepositoryType type;
    private String remoteUrl;
    private Boolean enabled;
    private Map<String, String> config;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
