package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.security;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.application.port.TokenServicePort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService implements TokenServicePort {

    private static final Long EXPIRATION_TIME = 1000L * 60 * 60 * 24 * 7; // 7 HARI
    private final SecretKey key;

    public JwtService(@Value("${jwt.secret}") String secretString){
        if (secretString == null || secretString.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT secret wajib di set , minimal 32 byte acak.");
        }
        this.key = Keys.hmacShaKeyFor(secretString.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateToken(UUID userId, String email) {
        return Jwts.builder()
                .subject(userId.toString())  // menyimpan userId ke dalam kalim standart
                .claim("email", email) // menyimpan data tambahan (custom claim)
                .issuedAt(new Date()) // waktu pembuatan token (timestamp sekarang)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // masa berlaku
                .signWith(key) // memberikan tanda tangan kriptogrqafi dengan SECRET_STRING
                .compact(); // mengemas semuanya menjadi 3 bagian (Header.Payload.Signature)
    }

    public UUID extractUserId(String token){
        Claims claims = extractClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    public boolean isTokenValid(String token){
        try {
            Claims claims = extractClaims(token);
            return !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractClaims(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
