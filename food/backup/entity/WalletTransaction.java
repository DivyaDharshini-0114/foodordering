package com.fooddelivery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * WalletTransaction Entity - Records all wallet transactions
 */
@Entity
@Table(name = "wallet_transactions", indexes = {
    @Index(name = "idx_wallet_transaction_wallet", columnList = "wallet_id"),
    @Index(name = "idx_wallet_transaction_type", columnList = "transaction_type"),
    @Index(name = "idx_wallet_transaction_date", columnList = "created_at"),
    @Index(name = "idx_wallet_transaction_order", columnList = "order_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    @JsonIgnore
    private Wallet wallet;

    @NotNull(message = "Transaction type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_before", precision = 10, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", precision = 10, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "reference_id", length = 100)
    private String referenceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonIgnore
    private Order order;

    @Column(name = "transaction_id", length = 100, unique = true)
    private String transactionId;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum TransactionType {
        CREDIT,           // Money added to wallet
        DEBIT,           // Money deducted from wallet
        REFUND,          // Refund from cancelled order
        CASHBACK,        // Cashback reward
        REFERRAL_BONUS,  // Referral reward
        PAYMENT,         // Order payment
        WITHDRAWAL       // Money withdrawal
    }

    // Business methods
    public boolean isCredit() {
        return TransactionType.CREDIT.equals(transactionType) ||
               TransactionType.REFUND.equals(transactionType) ||
               TransactionType.CASHBACK.equals(transactionType) ||
               TransactionType.REFERRAL_BONUS.equals(transactionType);
    }

    public boolean isDebit() {
        return TransactionType.DEBIT.equals(transactionType) ||
               TransactionType.PAYMENT.equals(transactionType) ||
               TransactionType.WITHDRAWAL.equals(transactionType);
    }
}