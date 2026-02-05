package io.ossy.maven.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MavenArtifact {
    private String groupId;
    private String artifactId;
    private String version;
    private String packaging;
    private String classifier;
    
    public String toPath() {
        StringBuilder path = new StringBuilder();
        path.append(groupId.replace('.', '/')).append('/');
        path.append(artifactId).append('/');
        path.append(version).append('/');
        path.append(artifactId).append('-').append(version);
        if (classifier != null && !classifier.isEmpty()) {
            path.append('-').append(classifier);
        }
        path.append('.').append(packaging);
        return path.toString();
    }
    
    public static MavenArtifact fromPath(String path) {
        String[] parts = path.split("/");
        if (parts.length < 4) {
            return null;
        }
        
        String version = parts[parts.length - 2];
        String artifactId = parts[parts.length - 3];
        String groupId = String.join(".", java.util.Arrays.copyOfRange(parts, 0, parts.length - 3));
        
        return MavenArtifact.builder()
            .groupId(groupId)
            .artifactId(artifactId)
            .version(version)
            .build();
    }
}
