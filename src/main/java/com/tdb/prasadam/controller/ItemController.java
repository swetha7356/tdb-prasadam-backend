package com.tdb.prasadam.controller;

import com.tdb.prasadam.dto.ItemRequest;
import com.tdb.prasadam.dto.ItemResponse;
import com.tdb.prasadam.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Prasadam items", description = "Manage a temple's prasadam items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping("/temples/{templeCode}/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a prasadam item to a temple")
    public ItemResponse create(@PathVariable String templeCode, @Valid @RequestBody ItemRequest request) {
        return itemService.create(templeCode, request);
    }

    @GetMapping("/temples/{templeCode}/items")
    @Operation(summary = "List a temple's prasadam items")
    public List<ItemResponse> list(@PathVariable String templeCode) {
        return itemService.list(templeCode);
    }

    @GetMapping("/items/{id}")
    @Operation(summary = "Get a prasadam item")
    public ItemResponse get(@PathVariable Long id) {
        return itemService.get(id);
    }

    @PutMapping("/items/{id}")
    @Operation(summary = "Update an item's name, price or active flag")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return itemService.update(id, request);
    }
}
