package com.carlease.common.security;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;


import java.util.Map;

/**
 * Login endpoint: valideert gebruikersnaam/wachtwoord en geeft een JWT terug.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Valideer credentials en geef token terug.
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body) {
        // Lees username en password uit de request-body
        String username = body.get("username");
        String password = body.get("password");

        // Laat Spring Security de credentials valideren
        authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        // Genereer een JWT voor de gebruiker
        String token = jwtUtil.generateToken(username);

        // Geef token terug
        return ResponseEntity.ok(Map.of("token", token));
    }
}
