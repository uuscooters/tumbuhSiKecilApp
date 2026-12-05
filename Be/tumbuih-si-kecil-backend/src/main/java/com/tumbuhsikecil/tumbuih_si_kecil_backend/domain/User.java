package com.tumbuhsikecil.tumbuih_si_kecil_backend.domain;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class User {
    private UUID id;
    private String email;
    private String passwordHash;
    private String fullName;
    private LocalDateTime createdAt;
    private boolean isPremium;

    public User(UUID id, String fullName, String email, String passwordHash, boolean isPremium) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isPremium = isPremium;
    }

    public User(UUID id, String email, String passwordHash, String fullName, LocalDateTime createdAt,  boolean isPremium) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.createdAt = createdAt;
        this.isPremium = isPremium;
    }

    public static User create(String email, String passwordHash, String fullName){
        return new User(UUID.randomUUID(), email, passwordHash, fullName, LocalDateTime.now(), false);
    }
}
