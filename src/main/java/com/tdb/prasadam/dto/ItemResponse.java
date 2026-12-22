package com.tdb.prasadam.dto;

import com.tdb.prasadam.entity.PrasadamItem;
import java.math.BigDecimal;

public record ItemResponse(Long id, String templeCode, String name, BigDecimal price, boolean active,
                           Integer dailyLimit) {

    public static ItemResponse from(PrasadamItem item) {
        return new ItemResponse(item.getId(), item.getTempleCode(), item.getName(), item.getPrice(),
                item.isActive(), item.getDailyLimit());
    }
}
