package com.tdb.prasadam.service;

import com.tdb.prasadam.dto.OrderLineRequest;
import com.tdb.prasadam.dto.OrderRequest;
import com.tdb.prasadam.dto.OrderResponse;
import com.tdb.prasadam.entity.OrderLine;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.entity.PrasadamOrder;
import com.tdb.prasadam.exception.ApiException;
import com.tdb.prasadam.repository.ItemRepository;
import com.tdb.prasadam.repository.OrderRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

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

    private Map<Long, PrasadamItem> loadItems(OrderRequest request) {
        Set<Long> itemIds = new HashSet<>();
        for (OrderLineRequest line : request.lines()) {
            if (!itemIds.add(line.itemId())) {
                throw ApiException.badRequest("DUPLICATE_ITEM",
                        "Item " + line.itemId() + " appears more than once; use one line with a larger quantity");
            }
        }
        return itemRepository.findAllById(itemIds).stream()
                .collect(Collectors.toMap(PrasadamItem::getId, Function.identity()));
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
