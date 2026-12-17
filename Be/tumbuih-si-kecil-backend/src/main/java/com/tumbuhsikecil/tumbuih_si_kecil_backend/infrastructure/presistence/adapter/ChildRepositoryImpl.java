package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.adapter;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.Child;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.domain.repository.ChildRepository;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.entity.ChildEntity;
import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.presistence.repository.ChildDataRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ChildRepositoryImpl implements ChildRepository {

    private final ChildDataRepository repository;

    public ChildRepositoryImpl(ChildDataRepository repository) {
        this.repository = repository;
    }

    @Override
    public Child save(Child child) {
        ChildEntity entity = toEntity(child);
        ChildEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Child> findById(UUID id) { return repository.findById(id).map(this::toDomain); }

    @Override
    public Optional<Child> findByIdAndUserId(UUID id, UUID userId) {
        return repository.findByIdAndUserId(id, userId).map(this::toDomain);
    }


    @Override
    public List<Child> findByUserId(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }

    private ChildEntity toEntity(Child domain) {
        return new ChildEntity(
                domain.getId(),
                domain.getUserId(),
                domain.getName(),
                domain.getGender(),
                domain.getDateOfBirth(),
                domain.getPhotoUrl()
        );
    }

    private Child toDomain(ChildEntity entity) {
        return new Child(
                entity.getId(),
                entity.getUserId(),
                entity.getName(),
                entity.getGender(),
                entity.getDateOfBirth(),
                entity.getPhotoUrl()
        );
    }
}
