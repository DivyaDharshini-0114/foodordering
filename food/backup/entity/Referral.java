package com.fooddelivery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Referral Entity - User referral system
 */
@Entity
@Table(name = "referrals", indexes = {
    @Index(name = "idx_referral_referrer", columnList = "referrer_user_id"),
    @Index(name = "idx_referral_referred", columnList = "referred_user_id"),
    @Index(name = "idx_referral_code", columnList = "referral_code"),
    @Index(name = "idx_referral_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Referral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referrer_user_id", nullable = false)
    @JsonIgnore
    private User referrerUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referred_user_id", nullable = false)
    @JsonIgnore
    private User referredUser;

    @Column(name = "referral_code", nullable = false, length = 20)
    private String referralCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ReferralStatus status = ReferralStatus.PENDING;

    @Column(name = "bonus_amount", precision = 8, scale = 2)
    private BigDecimal bonusAmount;

    @Column(name = "bonus_awarded_at")
    private LocalDateTime bonusAwardedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum ReferralStatus {
        PENDING,    // Referred user registered but hasn't completed required action
        COMPLETED,  // Referred user completed required action, bonus awarded
        EXPIRED     // Referral expired without completion
    }

    // Business methods
    public boolean isPending() {
        return ReferralStatus.PENDING.equals(status);
    }

    public boolean isCompleted() {
        return ReferralStatus.COMPLETED.equals(status);
    }

    public void complete(BigDecimal bonusAmount) {
        this.status = ReferralStatus.COMPLETED;
        this.bonusAmount = bonusAmount;
        this.completedAt = LocalDateTime.now();
        this.bonusAwardedAt = LocalDateTime.now();
    }
}