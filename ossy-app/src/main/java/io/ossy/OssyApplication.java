package io.ossy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OssyApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OssyApplication.class, args);
    }
}
