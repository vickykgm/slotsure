package com.slotsure;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {
    record Credentials(String username, String password) {}

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(JdbcTemplate jdbc, PasswordEncoder passwords, JwtEncoder jwt) {
        this.jdbc = jdbc;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody Credentials c) {
        if (c.username() == null || c.username().isBlank() || c.username().length() > 50
                || c.password() == null || c.password().length() < 8
                || c.password().length() > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        int added = jdbc.update(
                "INSERT INTO users (username, password_hash) VALUES (?, ?) ON CONFLICT DO NOTHING",
                c.username(), passwords.encode(c.password()));
        if (added == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        }
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Credentials c) {
        var found = jdbc.queryForList(
                "SELECT id, password_hash FROM users WHERE username = ?", c.username());
        if (found.isEmpty() || c.password() == null || !passwords.matches(
                c.password(), (String) found.get(0).get("password_hash"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        var claims = JwtClaimsSet.builder()
                .subject(found.get(0).get("id").toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return Map.of("token", token);
    }
}