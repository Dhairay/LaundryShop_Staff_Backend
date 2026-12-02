package in.laundryshop.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "expenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String branchId; // e.g. BRANCH-001, BRANCH-002, GLOBAL

    @Column(nullable = false, length = 50)
    private String category; // WATER, ELECTRICITY, STAFF_WAGES, ADVERTISEMENT, MAINTENANCE, RENT_FACILITY, PACKAGING_SUPPLIES, OTHER_EXTRA

    @Column(nullable = false, length = 200)
    private String title; // e.g. "Commercial Electricity Bill - Meter #1094"

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate expenseDate;

    @Column(nullable = false, length = 30)
    @Builder.Default
    private String paymentMode = "CASH"; // CASH, UPI, BANK_TRANSFER, CARD, CREDIT_DUE

    @Column(length = 150)
    private String vendorName; // e.g. "PSPCL Electricity Board"

    @Column(length = 100)
    private String referenceNumber; // e.g. "INV-2026-11-889"

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(length = 100)
    private String recordedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
