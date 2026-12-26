package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.User;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.UserRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.UserEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository.UserDataRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryImpl implements UserRepository {
    private final UserDataRepository repository;

    public UserRepositoryImpl(UserDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        UserEntity entity = new UserEntity(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                user.getCreatedAt(),
                user.isPremium()
        );
        UserEntity saved = repository.save(entity);

        return new User(
                saved.getId(),
                saved.getEmail(),
                saved.getPasswordHash(),
                saved.getFullName(),
                saved.getCreatedAt(),
                Boolean.TRUE.equals(saved.getIsPremium())
        );
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findById(id).map(
                e -> new User(e.getId(), e.getEmail(), e.getPasswordHash(), e.getFullName(), e.getCreatedAt(), e.getIsPremium())
        );
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(
                e -> new User(e.getId(), e.getEmail(), e.getPasswordHash(), e.getFullName(), e.getCreatedAt(), e.getIsPremium())
        );
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}
