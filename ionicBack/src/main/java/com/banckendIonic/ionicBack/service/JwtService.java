package com.banckendIonic.ionicBack.service;

import com.banckendIonic.ionicBack.entity.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;      // <- el correcto
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration; // ms

    private Key key;

    @PostConstruct
    void init() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener ≥ 32 bytes para HS256");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
    }

    /** Genera JWT con subject=email y claim 'roles' como lista de strings */
    public String generate(String subject, Collection<Role> roles) {
        Date now = new Date();
        List<String> roleNames = roles.stream().map(Role::name).toList();

        return Jwts.builder()
                .setSubject(subject)
                .claim("roles", roleNames)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Parse genérico (por si lo necesitas en otros lugares) */
    public Jws<Claims> parse(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
    }

    /** Helpers que usa el filtro */
    public String extractUsername(String token) {
        return parse(token).getBody().getSubject();
    }

    public boolean isTokenValid(String token, UserDetails ud) {
        try {
            Claims c = parse(token).getBody();
            return ud.getUsername().equals(c.getSubject()) && c.getExpiration().after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
