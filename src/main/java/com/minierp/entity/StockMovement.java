package com.minierp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "stock_movements", indexes = {
    @Index(name = "idx_movement_product", columnList = "product_id"),
    @Index(name = "idx_movement_voucher", columnList = "voucher_code"),
    @Index(name = "idx_movement_created", columnList = "created_at")
})
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, updatable = false, length = 20)
    private MovementType movementType;

    @Enumerated(EnumType.STRING)
    @Column(name = "voucher_type", nullable = false, updatable = false, length = 20)
    private VoucherType voucherType;

    @Column(name = "voucher_code", nullable = false, updatable = false, length = 60)
    private String voucherCode;

    @Column(name = "lot_number", updatable = false, length = 60)
    private String lotNumber;

    @Column(name = "quantity_delta", nullable = false, updatable = false)
    private Integer quantityDelta;

    @Column(name = "quantity_before", nullable = false, updatable = false)
    private Integer quantityBefore;

    @Column(name = "quantity_after", nullable = false, updatable = false)
    private Integer quantityAfter;

    @Column(name = "reason", updatable = false, length = 255)
    private String reason;

    @Column(name = "created_by", updatable = false, length = 100)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected StockMovement() {
        // Constructeur requis par JPA
    }

    public StockMovement(
            Product product,
            MovementType movementType,
            VoucherType voucherType,
            String voucherCode,
            String lotNumber,
            Integer quantityDelta,
            Integer quantityBefore,
            Integer quantityAfter,
            String reason,
            String createdBy
    ) {
        this.product = product;
        this.movementType = movementType;
        this.voucherType = voucherType;
        this.voucherCode = voucherCode;
        this.lotNumber = lotNumber;
        this.quantityDelta = quantityDelta;
        this.quantityBefore = quantityBefore;
        this.quantityAfter = quantityAfter;
        this.reason = reason;
        this.createdBy = createdBy;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getMovementType() { return movementType; }
    public VoucherType getVoucherType() { return voucherType; }
    public String getVoucherCode() { return voucherCode; }
    public String getLotNumber() { return lotNumber; }
    public Integer getQuantityDelta() { return quantityDelta; }
    public Integer getQuantityBefore() { return quantityBefore; }
    public Integer getQuantityAfter() { return quantityAfter; }
    public String getReason() { return reason; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
