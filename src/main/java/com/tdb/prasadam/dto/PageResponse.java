package com.tdb.prasadam.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** A page of results with the numbers a client needs to ask for the next page. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages());
    }
}
