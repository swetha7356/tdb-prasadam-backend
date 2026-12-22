package com.tdb.prasadam.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A devotee's pre-order, collected at a temple counter on the collection date. */
@Entity
@Table(name = "prasadam_order")
public class PrasadamOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "temple_code", nullable = false)
    private String templeCode;

    @Column(name = "devotee_name", nullable = false)
    private String devoteeName;

    @Column(nullable = false)
    private String phone;

    @Column(name = "collection_counter", nullable = false)
    private String collectionCounter;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO.setScale(2);

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();

    protected PrasadamOrder() {
        // for JPA
    }

    public PrasadamOrder(String templeCode, String devoteeName, String phone, String collectionCounter,
                         LocalDate collectionDate, Instant createdAt) {
        this.templeCode = templeCode;
        this.devoteeName = devoteeName;
        this.phone = phone;
        this.collectionCounter = collectionCounter;
        this.collectionDate = collectionDate;
        this.createdAt = createdAt;
        this.status = OrderStatus.PLACED;
    }

    /** Adds a line and keeps the order total equal to the sum of its line totals. */
    public void addLine(OrderLine line) {
        line.setOrder(this);
        lines.add(line);
        totalAmount = totalAmount.add(line.getLineTotal());
    }

    /** Marks the order cancelled. Its quantities stop counting towards the daily limit and the report. */
    public void cancel(Instant now) {
        this.status = OrderStatus.CANCELLED;
        this.cancelledAt = now;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public Long getId() {
        return id;
    }

    public String getTempleCode() {
        return templeCode;
    }

    public String getDevoteeName() {
        return devoteeName;
    }

    public String getPhone() {
        return phone;
    }

    public String getCollectionCounter() {
        return collectionCounter;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
