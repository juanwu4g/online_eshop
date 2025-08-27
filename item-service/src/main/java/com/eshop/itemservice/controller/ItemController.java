package com.eshop.itemservice.controller;

import com.eshop.itemservice.dto.*;
import com.eshop.itemservice.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@Tag(name = "Item Management", description = "Product catalog and inventory management endpoints")
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "Create new item", description = "Add a new product to the catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "SKU already exists")
    })
    @PostMapping
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
        log.info("Create item request received: {}", request.getName());
        
        ItemResponse createdItem = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdItem);
    }

    @Operation(summary = "Get item by ID", description = "Retrieve a specific item by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item found"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ItemResponse> getItemById(
            @Parameter(description = "Item ID") @PathVariable String id) {
        log.info("Get item by ID request: {}", id);
        
        ItemResponse item = itemService.getItemById(id);
        return ResponseEntity.ok(item);
    }

    @Operation(summary = "Get item by SKU", description = "Retrieve a specific item by its SKU")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item found"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @GetMapping("/sku/{sku}")
    public ResponseEntity<ItemResponse> getItemBySku(
            @Parameter(description = "Item SKU") @PathVariable String sku) {
        log.info("Get item by SKU request: {}", sku);
        
        ItemResponse item = itemService.getItemBySku(sku);
        return ResponseEntity.ok(item);
    }

    @Operation(summary = "Update item", description = "Update an existing item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<ItemResponse> updateItem(
            @Parameter(description = "Item ID") @PathVariable String id,
            @Valid @RequestBody ItemUpdateRequest request) {
        log.info("Update item request for ID: {}", id);
        
        ItemResponse updatedItem = itemService.updateItem(id, request);
        return ResponseEntity.ok(updatedItem);
    }

    @Operation(summary = "Delete item", description = "Soft delete an item (mark as inactive)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<Void> deleteItem(
            @Parameter(description = "Item ID") @PathVariable String id) {
        log.info("Delete item request for ID: {}", id);
        
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search items", description = "Search and filter items with various criteria")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    @PostMapping("/search")
    public ResponseEntity<Page<ItemResponse>> searchItems(
            @Valid @RequestBody ItemSearchRequest searchRequest) {
        log.info("Search items request: {}", searchRequest);
        
        Page<ItemResponse> items = itemService.searchItems(searchRequest);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Get all active items", description = "Retrieve paginated list of all active items")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Items retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<Page<ItemResponse>> getAllActiveItems(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDirection) {
        log.info("Get all active items - page: {}, size: {}", page, size);
        
        Page<ItemResponse> items = itemService.getAllActiveItems(page, size, sortBy, sortDirection);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Get items by category", description = "Retrieve items filtered by category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Items retrieved successfully")
    })
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<ItemResponse>> getItemsByCategory(
            @Parameter(description = "Category name") @PathVariable String category,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {
        log.info("Get items by category: {}", category);
        
        Page<ItemResponse> items = itemService.getItemsByCategory(category, page, size);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Update item stock", description = "Update the stock quantity for a specific item")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock updated successfully"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @PatchMapping("/{id}/stock")
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<ItemResponse> updateStock(
            @Parameter(description = "Item ID") @PathVariable String id,
            @RequestBody Map<String, Integer> stockUpdate) {
        log.info("Update stock for item ID: {}", id);
        
        Integer newStock = stockUpdate.get("stockQuantity");
        ItemResponse updatedItem = itemService.updateStock(id, newStock);
        return ResponseEntity.ok(updatedItem);
    }

    @Operation(summary = "Reserve stock", description = "Reserve stock for order processing")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock reserved successfully"),
            @ApiResponse(responseCode = "400", description = "Insufficient stock"),
            @ApiResponse(responseCode = "404", description = "Item not found")
    })
    @PostMapping("/{id}/reserve")
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<Map<String, Object>> reserveStock(
            @Parameter(description = "Item ID") @PathVariable String id,
            @RequestBody Map<String, Integer> reservationRequest) {
        log.info("Reserve stock for item ID: {}", id);
        
        Integer quantity = reservationRequest.get("quantity");
        boolean success = itemService.reserveStock(id, quantity);
        
        Map<String, Object> response = Map.of(
                "success", success,
                "message", success ? "Stock reserved successfully" : "Insufficient stock"
        );
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get low stock items", description = "Retrieve items with low stock levels")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Low stock items retrieved")
    })
    @GetMapping("/low-stock")
    @SecurityRequirement(name = "bearer-jwt")
    public ResponseEntity<List<ItemResponse>> getLowStockItems() {
        log.info("Get low stock items request");
        
        List<ItemResponse> lowStockItems = itemService.getLowStockItems();
        return ResponseEntity.ok(lowStockItems);
    }

    @Operation(summary = "Get items by IDs", description = "Retrieve multiple items by their IDs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Items retrieved successfully")
    })
    @PostMapping("/batch")
    public ResponseEntity<List<ItemResponse>> getItemsByIds(
            @RequestBody List<String> itemIds) {
        log.info("Get items by IDs: {}", itemIds);
        
        List<ItemResponse> items = itemService.getItemsByIds(itemIds);
        return ResponseEntity.ok(items);
    }
}