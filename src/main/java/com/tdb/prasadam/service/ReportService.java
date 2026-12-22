package com.tdb.prasadam.service;

import com.tdb.prasadam.config.ClockConfig;
import com.tdb.prasadam.dto.DailyCollectionReport;
import com.tdb.prasadam.dto.ItemCollection;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.TempleCode;
import com.tdb.prasadam.exception.ApiException;
import com.tdb.prasadam.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Daily collection for a temple: orders placed on {@code date} in IST, i.e. from 00:00 IST that day up to
     * (not including) 00:00 IST the next day. Cancelled orders are not counted.
     * REPEATABLE_READ makes both queries read the same snapshot, so the order count and the item totals agree
     * even while new orders are being placed.
     */
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DailyCollectionReport dailyCollection(String templeCode, LocalDate date) {
        if (!TempleCode.isValid(templeCode)) {
            throw ApiException.badRequest("INVALID_TEMPLE_CODE", "Temple code must be 2-10 upper-case letters");
        }
        Instant from = date.atStartOfDay(ClockConfig.IST).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ClockConfig.IST).toInstant();

        List<ItemCollection> items = orderRepository.collectionByItem(templeCode, OrderStatus.PLACED, from, to);
        BigDecimal total = items.stream()
                .map(ItemCollection::amount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        long orderCount = orderRepository.countOrders(templeCode, OrderStatus.PLACED, from, to);
        return new DailyCollectionReport(templeCode, date, total, orderCount, items);
    }
}
