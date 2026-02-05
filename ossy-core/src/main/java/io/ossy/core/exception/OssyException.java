package io.ossy.core.exception;

public class OssyException extends RuntimeException {
    public OssyException(String message) {
        super(message);
    }
    
    public OssyException(String message, Throwable cause) {
        super(message, cause);
    }
}
