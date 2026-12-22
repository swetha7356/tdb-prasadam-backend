package com.tdb.prasadam.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** A prasadam item a temple sells, such as Aravana or Appam. */
@Entity
@Table(name = "prasadam_item")
public class PrasadamItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "temple_code", nullable = false)
    private String templeCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active;

    protected PrasadamItem() {
        // for JPA
    }

    public PrasadamItem(String templeCode, String name, BigDecimal price, boolean active) {
        this.templeCode = templeCode;
        this.name = name;
        this.price = price;
        this.active = active;
    }

    public void update(String name, BigDecimal price, boolean active) {
        this.name = name;
        this.price = price;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getTempleCode() {
        return templeCode;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }
}
