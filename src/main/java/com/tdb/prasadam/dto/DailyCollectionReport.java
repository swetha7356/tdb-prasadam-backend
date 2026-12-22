package com.tdb.prasadam.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Money received by a temple for orders placed on one IST date, excluding cancelled orders. */
public record DailyCollectionReport(String templeCode, LocalDate date, BigDecimal totalAmount, long orderCount,
                                    List<ItemCollection> items) {
}
