package com.tdb.prasadam.controller;

import com.tdb.prasadam.dto.OrderSummary;
import com.tdb.prasadam.dto.PageResponse;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Orders")
public class OrderSearchController {

    private final OrderService orderService;

    public OrderSearchController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/temples/{templeCode}/orders")
    @Operation(summary = "Search a temple's orders by collection date, status and phone, in pages ordered by id")
    @ApiResponse(responseCode = "400", description = "Invalid filter or paging parameter")
    public PageResponse<OrderSummary> search(
            @PathVariable String templeCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate collectionDate,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String phone,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return orderService.searchOrders(templeCode, collectionDate, status, phone, page, size);
    }
}
