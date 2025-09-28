package com.banckendIonic.ionicBack.controller;


import com.banckendIonic.ionicBack.entity.Role;
import com.banckendIonic.ionicBack.entity.User;
import com.banckendIonic.ionicBack.repository.UserRepository;
import com.banckendIonic.ionicBack.service.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {

    public record RegisterRequest(String name, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record TokenResponse(String token, String name, Set<Role> roles) {}
    public record GoogleTokenRequest(String idToken) {}
    public record RegisterAdminRequest(String name, String email, String password, String adminCode) {}


    private final UserRepository users;
    private final PasswordEncoder pe;
    private final JwtService jwt;

    @Value("${app.admin.code}")
    private String adminCode;

    @Value("${app.google.client-ids}")
    private List<String> clientIds;

    public AuthController(UserRepository users, PasswordEncoder pe, JwtService jwt) {
        this.users=users;
        this.pe=pe;
        this.jwt=jwt;
    }

    // NUEVO: endpoint para crear admin
    @PostMapping("/register-admin")
    public TokenResponse registerAdmin(@RequestBody RegisterAdminRequest req) {
        if (req.adminCode() == null || !req.adminCode().equals(adminCode)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin code invalid");
        }
        users.findByEmail(req.email()).ifPresent(u -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        });

        User u = new User();
        u.setName(req.name());
        u.setEmail(req.email());
        u.setPassword(pe.encode(req.password()));
        u.getRoles().add(Role.USER);
        u.getRoles().add(Role.ADMIN);
        users.save(u);

        return new TokenResponse(jwt.generate(u.getEmail(), u.getRoles()), u.getName(), u.getRoles());
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req){
        if(users.findByEmail(req.email()).isPresent()) return ResponseEntity.status(409).build();
        User u = new User();
        u.setName(req.name()); u.setEmail(req.email()); u.setPassword(pe.encode(req.password()));
        u.getRoles().add(Role.USER);
        users.save(u);
        String token = jwt.generate(u.getEmail(), u.getRoles());
        return ResponseEntity.ok(new TokenResponse(token, u.getName(), u.getRoles()));
    }


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req){
        User u = users.findByEmail(req.email()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if(u.getPassword()==null || !pe.matches(req.password(), u.getPassword())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        String token = jwt.generate(u.getEmail(), u.getRoles());
        return ResponseEntity.ok(new TokenResponse(token, u.getName(), u.getRoles()));
    }


    @PostMapping("/google")
    public ResponseEntity<TokenResponse> google(@RequestBody GoogleTokenRequest req){
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(clientIds)
                    .build();
            GoogleIdToken idToken = verifier.verify(req.idToken());
            if(idToken==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            String email = idToken.getPayload().getEmail();
            String name = (String) idToken.getPayload().get("name");
            User u = users.findByEmail(email).orElseGet(()->{
                User nu = new User(); nu.setEmail(email); nu.setName(name); nu.getRoles().add(Role.USER); return users.save(nu);
            });
            String token = jwt.generate(u.getEmail(), u.getRoles());
            return ResponseEntity.ok(new TokenResponse(token, u.getName(), u.getRoles()));
        } catch (Exception e){ throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google token"); }
    }
}
