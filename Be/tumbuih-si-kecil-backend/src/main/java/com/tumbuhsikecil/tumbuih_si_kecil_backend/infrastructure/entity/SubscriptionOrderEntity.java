package com.tumbuhsikecil.tumbuih_si_kecil_backend.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "subscription_orders")
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionOrderEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, unique = true)
    private String orderId;

    @Column(nullable = false)
    private Long grossAmount;

    @Column(nullable = false)
    private String status;

    private String paymentType;

    @Column(length = 500)
    private String snapToken;

    @Column(length = 500)
    private String snapRedirectUrl;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;

    public SubscriptionOrderEntity(UUID id, UUID userId, String orderId, Long grossAmount, String status, String snapToken, String snapRedirectUrl) {
        this.id = id;
        this.userId = userId;
        this.orderId = orderId;
        this.grossAmount = grossAmount;
        this.status = status;
        this.snapToken = snapToken;
        this.snapRedirectUrl = snapRedirectUrl;
        this.createdAt = LocalDateTime.now();
    }
}
