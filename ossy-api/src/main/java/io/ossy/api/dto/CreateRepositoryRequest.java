package io.ossy.api.dto;

import io.ossy.core.domain.RepositoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class CreateRepositoryRequest {
    @NotBlank
    private String name;
    
    @NotNull
    private RepositoryType type;
    
    private String remoteUrl;
    private Boolean enabled = true;
    private Map<String, String> config = new HashMap<>();
}
