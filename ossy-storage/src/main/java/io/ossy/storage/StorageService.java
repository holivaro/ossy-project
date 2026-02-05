package io.ossy.storage;

import java.io.InputStream;
import java.util.List;

public interface StorageService {
    
    void store(String path, InputStream data, long size);
    
    InputStream retrieve(String path);
    
    void delete(String path);
    
    boolean exists(String path);
    
    List<String> list(String path);
    
    long getSize(String path);
}
