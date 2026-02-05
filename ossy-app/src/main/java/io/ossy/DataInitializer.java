package io.ossy;

import io.ossy.core.domain.Repository;
import io.ossy.core.domain.RepositoryType;
import io.ossy.core.domain.User;
import io.ossy.core.repository.RepositoryRepository;
import io.ossy.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RepositoryRepository repositoryRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        initializeDefaultUser();
        initializeDefaultRepositories();
    }
    
    private void initializeDefaultUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                .username("admin")
                .email("admin@ossy.io")
                .password(passwordEncoder.encode("admin"))
                .roles(Set.of("ADMIN", "USER"))
                .enabled(true)
                .build();
            userRepository.save(admin);
            log.info("Created default admin user (username: admin, password: admin)");
        }
    }
    
    private void initializeDefaultRepositories() {
        if (repositoryRepository.count() == 0) {
            Repository mavenCentral = Repository.builder()
                .name("maven-central-proxy")
                .type(RepositoryType.MAVEN_PROXY)
                .remoteUrl("https://repo.maven.apache.org/maven2")
                .enabled(true)
                .build();
            repositoryRepository.save(mavenCentral);
            log.info("Created Maven Central proxy repository");
            
            Repository mavenHosted = Repository.builder()
                .name("maven-releases")
                .type(RepositoryType.MAVEN_HOSTED)
                .enabled(true)
                .build();
            repositoryRepository.save(mavenHosted);
            log.info("Created Maven hosted repository");
            
            Repository npmRegistry = Repository.builder()
                .name("npmjs-proxy")
                .type(RepositoryType.NPM_PROXY)
                .remoteUrl("https://registry.npmjs.org")
                .enabled(true)
                .build();
            repositoryRepository.save(npmRegistry);
            log.info("Created NPM registry proxy repository");
            
            Repository npmHosted = Repository.builder()
                .name("npm-releases")
                .type(RepositoryType.NPM_HOSTED)
                .enabled(true)
                .build();
            repositoryRepository.save(npmHosted);
            log.info("Created NPM hosted repository");
        }
    }
}
