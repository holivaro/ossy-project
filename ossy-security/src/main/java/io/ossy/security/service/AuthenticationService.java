package io.ossy.security.service;

import io.ossy.core.domain.User;
import io.ossy.core.repository.UserRepository;
import io.ossy.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    
    public Mono<String> login(String username, String password) {
        return Mono.fromCallable(() -> 
            userRepository.findByUsername(username)
                .filter(User::getEnabled)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()))
                .map(user -> jwtTokenProvider.createToken(username, user.getRoles()))
                .orElseThrow(() -> new RuntimeException("Invalid credentials"))
        );
    }
    
    public Mono<User> register(String username, String email, String password) {
        return Mono.fromCallable(() -> {
            if (userRepository.existsByUsername(username)) {
                throw new RuntimeException("Username already exists");
            }
            
            User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .roles(new HashSet<>(Set.of("USER")))
                .enabled(true)
                .build();
            
            return userRepository.save(user);
        });
    }
}
