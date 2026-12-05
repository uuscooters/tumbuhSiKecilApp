package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.repository;

import com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.entity.SubscriptionOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SubscriptionOrderDataRepository extends JpaRepository<SubscriptionOrderEntity, UUID> {
    Optional<SubscriptionOrderEntity> findByOrderId(String orderId);
}
