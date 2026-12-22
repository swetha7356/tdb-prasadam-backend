package com.tdb.prasadam.dto;

import com.tdb.prasadam.entity.OrderLine;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PrasadamOrder;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record OrderResponse(Long id, String templeCode, String devoteeName, String phone, String collectionCounter,
                            LocalDate collectionDate, OrderStatus status, BigDecimal totalAmount, Instant createdAt,
                            Instant cancelledAt, List<Line> lines) {

    public record Line(Long itemId, String itemName, BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {

        static Line from(OrderLine line) {
            return new Line(line.getItemId(), line.getItemName(), line.getUnitPrice(), line.getQuantity(),
                    line.getLineTotal());
        }
    }

    public static OrderResponse from(PrasadamOrder order) {
        return new OrderResponse(order.getId(), order.getTempleCode(), order.getDevoteeName(), order.getPhone(),
                order.getCollectionCounter(), order.getCollectionDate(), order.getStatus(), order.getTotalAmount(),
                order.getCreatedAt(), order.getCancelledAt(), order.getLines().stream().map(Line::from).toList());
    }
}
