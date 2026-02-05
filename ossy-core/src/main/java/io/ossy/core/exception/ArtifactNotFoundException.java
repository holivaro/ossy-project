package io.ossy.core.exception;

public class ArtifactNotFoundException extends OssyException {
    public ArtifactNotFoundException(String path) {
        super("Artifact not found: " + path);
    }
}
