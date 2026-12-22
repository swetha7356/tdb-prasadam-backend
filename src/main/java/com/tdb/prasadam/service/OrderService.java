package com.tdb.prasadam.service;

import com.tdb.prasadam.dto.OrderLineRequest;
import com.tdb.prasadam.dto.OrderRequest;
import com.tdb.prasadam.dto.OrderResponse;
import com.tdb.prasadam.dto.OrderSummary;
import com.tdb.prasadam.dto.PageResponse;
import com.tdb.prasadam.entity.OrderLine;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.entity.PhoneNumber;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.entity.PrasadamOrder;
import com.tdb.prasadam.entity.TempleCode;
import com.tdb.prasadam.exception.ApiException;
import com.tdb.prasadam.repository.ItemRepository;
import com.tdb.prasadam.repository.OrderRepository;
import com.tdb.prasadam.repository.OrderSpecifications;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final Clock clock;

    public OrderService(OrderRepository orderRepository, ItemRepository itemRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.clock = clock;
    }

    /** Places an order. Prices come from the database and the total is calculated here, never by the client. */
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        if (request.collectionDate().isBefore(LocalDate.now(clock))) {
            throw ApiException.badRequest("COLLECTION_DATE_IN_PAST", "Collection date cannot be in the past");
        }
        Map<Long, PrasadamItem> items = loadItems(request);

        PrasadamOrder order = new PrasadamOrder(request.templeCode(), request.devoteeName().trim(), request.phone(),
                request.collectionCounter().trim(), request.collectionDate(), Instant.now(clock));
        for (OrderLineRequest line : request.lines()) {
            PrasadamItem item = items.get(line.itemId());
            checkOrderable(item, line.itemId(), request.templeCode());
            checkDailyLimit(item, line.quantity(), request.collectionDate());
            order.addLine(new OrderLine(item, line.quantity()));
        }
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        return orderRepository.findById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> ApiException.notFound("ORDER_NOT_FOUND", "Order " + id + " not found"));
    }

    /**
     * Cancels an order. Cancelling again returns the cancelled order unchanged, so a retried request is safe.
     * The daily limit is freed automatically because only PLACED orders are counted against it.
     */
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        PrasadamOrder order = orderRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("ORDER_NOT_FOUND", "Order " + id + " not found"));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return OrderResponse.from(order);
        }
        if (order.getCollectionDate().isBefore(LocalDate.now(clock))) {
            throw ApiException.conflict("COLLECTION_DATE_PASSED",
                    "Order " + id + " was for " + order.getCollectionDate() + " and can no longer be cancelled");
        }
        order.cancel(Instant.now(clock));
        return OrderResponse.from(order);
    }

    /** Pages through a temple's orders, sorted by id so every page is stable and pages never overlap. */
    @Transactional(readOnly = true)
    public PageResponse<OrderSummary> searchOrders(String templeCode, LocalDate collectionDate, OrderStatus status,
                                                   String phone, int page, int size) {
        if (!TempleCode.isValid(templeCode)) {
            throw ApiException.badRequest("INVALID_TEMPLE_CODE", "Temple code must be 2-10 upper-case letters");
        }
        if (phone != null && !PhoneNumber.isValid(phone)) {
            throw ApiException.badRequest("INVALID_PARAMETER", "phone must be a 10-digit Indian mobile number");
        }
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("INVALID_PARAMETER",
                    "page must be 0 or more and size between 1 and " + MAX_PAGE_SIZE);
        }
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<OrderSummary> result = orderRepository
                .findAll(OrderSpecifications.search(templeCode, collectionDate, status, phone), pageRequest)
                .map(OrderSummary::from);
        return PageResponse.from(result);
    }

    private Map<Long, PrasadamItem> loadItems(OrderRequest request) {
        Set<Long> itemIds = new HashSet<>();
        for (OrderLineRequest line : request.lines()) {
            if (!itemIds.add(line.itemId())) {
                throw ApiException.badRequest("DUPLICATE_ITEM",
                        "Item " + line.itemId() + " appears more than once; use one line with a larger quantity");
            }
        }
        return itemRepository.findAllByIdForUpdate(itemIds).stream()
                .collect(Collectors.toMap(PrasadamItem::getId, Function.identity()));
    }

    /** Runs while this transaction holds the item's row lock, so no other order can change the sum meanwhile. */
    private void checkDailyLimit(PrasadamItem item, int quantity, LocalDate collectionDate) {
        if (item.getDailyLimit() == null) {
            return;
        }
        long alreadyOrdered = orderRepository.sumQuantity(item.getId(), collectionDate, OrderStatus.PLACED);
        long remaining = item.getDailyLimit() - alreadyOrdered;
        if (quantity > remaining) {
            throw ApiException.conflict("DAILY_LIMIT_EXCEEDED", "Only " + Math.max(remaining, 0) + " "
                    + item.getName() + " left for " + collectionDate + "; requested " + quantity);
        }
    }

    private static void checkOrderable(PrasadamItem item, Long itemId, String templeCode) {
        if (item == null) {
            throw ApiException.notFound("ITEM_NOT_FOUND", "Item " + itemId + " not found");
        }
        if (!item.getTempleCode().equals(templeCode)) {
            throw ApiException.badRequest("ITEM_NOT_IN_TEMPLE",
                    "Item " + itemId + " does not belong to temple " + templeCode);
        }
        if (!item.isActive()) {
            throw ApiException.conflict("ITEM_INACTIVE", "Item " + item.getName() + " is not available for orders");
        }
    }
}
