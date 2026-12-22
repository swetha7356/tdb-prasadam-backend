package com.tdb.prasadam.dto;

import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PrasadamOrder;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** One row of the order search: the order without its lines, so a page needs a single query. */
public record OrderSummary(Long id, String templeCode, String devoteeName, String phone, String collectionCounter,
                           LocalDate collectionDate, OrderStatus status, BigDecimal totalAmount, Instant createdAt) {

    public static OrderSummary from(PrasadamOrder order) {
        return new OrderSummary(order.getId(), order.getTempleCode(), order.getDevoteeName(), order.getPhone(),
                order.getCollectionCounter(), order.getCollectionDate(), order.getStatus(), order.getTotalAmount(),
                order.getCreatedAt());
    }
}
