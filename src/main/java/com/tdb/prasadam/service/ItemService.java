package com.tdb.prasadam.service;

import com.tdb.prasadam.dto.ItemRequest;
import com.tdb.prasadam.dto.ItemResponse;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.entity.TempleCode;
import com.tdb.prasadam.exception.ApiException;
import com.tdb.prasadam.repository.ItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ItemResponse create(String templeCode, ItemRequest request) {
        requireValidTempleCode(templeCode);
        PrasadamItem item = new PrasadamItem(templeCode, request.name().trim(), request.price(),
                request.activeOrDefault(), request.dailyLimit());
        return ItemResponse.from(itemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> list(String templeCode) {
        requireValidTempleCode(templeCode);
        return itemRepository.findByTempleCodeOrderByIdAsc(templeCode).stream().map(ItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse get(Long id) {
        return ItemResponse.from(findItem(id));
    }

    @Transactional
    public ItemResponse update(Long id, ItemRequest request) {
        PrasadamItem item = findItem(id);
        boolean active = request.active() == null ? item.isActive() : request.active();
        item.update(request.name().trim(), request.price(), active, request.dailyLimit());
        return ItemResponse.from(item);
    }

    private PrasadamItem findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("ITEM_NOT_FOUND", "Item " + id + " not found"));
    }

    private static void requireValidTempleCode(String templeCode) {
        if (!TempleCode.isValid(templeCode)) {
            throw ApiException.badRequest("INVALID_TEMPLE_CODE", "Temple code must be 2-10 upper-case letters");
        }
    }
}
