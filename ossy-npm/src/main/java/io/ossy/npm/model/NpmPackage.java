package io.ossy.npm.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NpmPackage {
    private String name;
    private String version;
    private String scope;
    
    public String getFullName() {
        return scope != null ? "@" + scope + "/" + name : name;
    }
    
    public String toPath() {
        return getFullName() + "/-/" + name + "-" + version + ".tgz";
    }
}
