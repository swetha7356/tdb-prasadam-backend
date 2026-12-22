package com.tdb.prasadam.dto;

import java.math.BigDecimal;

/** One item's line in the daily collection report: how many were ordered and the amount received for them. */
public record ItemCollection(Long itemId, String itemName, Long quantity, BigDecimal amount) {
}
