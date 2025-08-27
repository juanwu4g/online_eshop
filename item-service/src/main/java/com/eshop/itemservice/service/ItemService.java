package com.eshop.itemservice.service;

import com.eshop.itemservice.dto.*;
import com.eshop.itemservice.entity.Item;
import com.eshop.itemservice.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    @Transactional
    public ItemResponse createItem(ItemRequest request) {
        log.info("Creating new item: {}", request.getName());

        // Check SKU uniqueness if provided
        if (request.getSku() != null && itemRepository.existsBySku(request.getSku())) {
            throw new IllegalArgumentException("SKU already exists: " + request.getSku());
        }

        Item item = mapToEntity(request);
        if (item.getSku() == null || item.getSku().trim().isEmpty()) {
            item.setSku(generateSku(request.getName()));
        }
        
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());

        Item savedItem = itemRepository.save(item);
        log.info("Item created successfully with ID: {}", savedItem.getId());
        
        return mapToResponse(savedItem);
    }

    public ItemResponse getItemById(String id) {
        log.info("Fetching item by ID: {}", id);
        
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + id));
        
        return mapToResponse(item);
    }

    public ItemResponse getItemBySku(String sku) {
        log.info("Fetching item by SKU: {}", sku);
        
        Item item = itemRepository.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with SKU: " + sku));
        
        return mapToResponse(item);
    }

    @Transactional
    public ItemResponse updateItem(String id, ItemUpdateRequest request) {
        log.info("Updating item with ID: {}", id);

        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + id));

        updateItemFields(existingItem, request);
        existingItem.setUpdatedAt(LocalDateTime.now());

        Item updatedItem = itemRepository.save(existingItem);
        log.info("Item updated successfully: {}", updatedItem.getId());
        
        return mapToResponse(updatedItem);
    }

    @Transactional
    public void deleteItem(String id) {
        log.info("Deleting item with ID: {}", id);

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + id));

        // Soft delete by setting active to false
        item.setActive(false);
        item.setUpdatedAt(LocalDateTime.now());
        
        itemRepository.save(item);
        log.info("Item deleted (deactivated) successfully: {}", id);
    }

    public Page<ItemResponse> searchItems(ItemSearchRequest searchRequest) {
        log.info("Searching items with criteria: {}", searchRequest);

        Pageable pageable = createPageable(searchRequest);
        
        Page<Item> itemsPage = itemRepository.searchItems(
                searchRequest.getKeyword(),
                searchRequest.getCategory(),
                searchRequest.getBrand(),
                searchRequest.getMinPrice(),
                searchRequest.getMaxPrice(),
                searchRequest.getInStock(),
                searchRequest.getActive(),
                pageable
        );

        return itemsPage.map(this::mapToResponse);
    }

    public Page<ItemResponse> getAllActiveItems(int page, int size, String sortBy, String sortDirection) {
        log.info("Fetching all active items - page: {}, size: {}", page, size);

        Pageable pageable = PageRequest.of(page, size, createSort(sortBy, sortDirection));
        Page<Item> itemsPage = itemRepository.findByActiveTrue(pageable);
        
        return itemsPage.map(this::mapToResponse);
    }

    public Page<ItemResponse> getItemsByCategory(String category, int page, int size) {
        log.info("Fetching items by category: {}", category);

        Pageable pageable = PageRequest.of(page, size);
        Page<Item> itemsPage = itemRepository.findByCategoryNameAndActiveTrue(category, pageable);
        
        return itemsPage.map(this::mapToResponse);
    }

    @Transactional
    public ItemResponse updateStock(String id, Integer newStock) {
        log.info("Updating stock for item ID: {} to {}", id, newStock);

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + id));

        item.setStockQuantity(newStock);
        item.setUpdatedAt(LocalDateTime.now());

        Item updatedItem = itemRepository.save(item);
        log.info("Stock updated successfully for item: {}", updatedItem.getId());
        
        return mapToResponse(updatedItem);
    }

    @Transactional
    public boolean reserveStock(String itemId, Integer quantity) {
        log.info("Reserving {} units of item ID: {}", quantity, itemId);

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found with ID: " + itemId));

        if (item.getStockQuantity() >= quantity) {
            item.decrementStock(quantity);
            item.setUpdatedAt(LocalDateTime.now());
            itemRepository.save(item);
            log.info("Stock reserved successfully: {} units from item {}", quantity, itemId);
            return true;
        } else {
            log.warn("Insufficient stock for item {}: requested {}, available {}", 
                    itemId, quantity, item.getStockQuantity());
            return false;
        }
    }

    public List<ItemResponse> getLowStockItems() {
        log.info("Fetching low stock items");
        
        List<Item> lowStockItems = itemRepository.findLowStockItems();
        return lowStockItems.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ItemResponse> getItemsByIds(List<String> itemIds) {
        log.info("Fetching items by IDs: {}", itemIds);
        
        List<Item> items = itemRepository.findByIdInAndActiveTrue(itemIds);
        return items.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Helper methods

    private Item mapToEntity(ItemRequest request) {
        Item item = new Item();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setStockQuantity(request.getStockQuantity());
        item.setSku(request.getSku());
        item.setBrand(request.getBrand());
        item.setActive(request.getActive());
        item.setSpecifications(request.getSpecifications());
        item.setImageUrls(request.getImageUrls());
        item.setWeight(request.getWeight());
        item.setWeightUnit(request.getWeightUnit());
        return item;
    }

    private ItemResponse mapToResponse(Item item) {
        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setName(item.getName());
        response.setDescription(item.getDescription());
        response.setPrice(item.getPrice());
        response.setCategory(item.getCategory());
        response.setStockQuantity(item.getStockQuantity());
        response.setSku(item.getSku());
        response.setBrand(item.getBrand());
        response.setActive(item.getActive());
        response.setSpecifications(item.getSpecifications());
        response.setImageUrls(item.getImageUrls());
        response.setWeight(item.getWeight());
        response.setWeightUnit(item.getWeightUnit());
        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());
        response.setInStock(item.isInStock());
        response.setAvailability(item.getAvailabilityStatus());
        return response;
    }

    private void updateItemFields(Item item, ItemUpdateRequest request) {
        if (request.getName() != null) {
            item.setName(request.getName());
        }
        if (request.getDescription() != null) {
            item.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            item.setPrice(request.getPrice());
        }
        if (request.getStockQuantity() != null) {
            item.setStockQuantity(request.getStockQuantity());
        }
        if (request.getBrand() != null) {
            item.setBrand(request.getBrand());
        }
        if (request.getActive() != null) {
            item.setActive(request.getActive());
        }
        if (request.getSpecifications() != null) {
            item.setSpecifications(request.getSpecifications());
        }
        if (request.getImageUrls() != null) {
            item.setImageUrls(request.getImageUrls());
        }
        if (request.getWeight() != null) {
            item.setWeight(request.getWeight());
        }
        if (request.getWeightUnit() != null) {
            item.setWeightUnit(request.getWeightUnit());
        }
    }

    private Pageable createPageable(ItemSearchRequest request) {
        Sort sort = createSort(request.getSortBy(), request.getSortDirection());
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }

    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(direction, sortBy);
    }

    private String generateSku(String itemName) {
        String prefix = itemName.replaceAll("[^a-zA-Z0-9]", "")
                .toUpperCase()
                .substring(0, Math.min(3, itemName.length()));
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return prefix + "-" + suffix;
    }
}