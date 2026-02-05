package io.ossy.api.controller;

import io.ossy.api.dto.LoginRequest;
import io.ossy.api.dto.LoginResponse;
import io.ossy.security.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthenticationService authenticationService;
    
    @PostMapping("/login")
    public Mono<ResponseEntity<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authenticationService.login(request.getUsername(), request.getPassword())
            .map(token -> ResponseEntity.ok(new LoginResponse(token, request.getUsername())))
            .onErrorResume(e -> Mono.just(ResponseEntity.status(401).build()));
    }
}
