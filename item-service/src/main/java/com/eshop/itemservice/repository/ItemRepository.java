package com.eshop.itemservice.repository;

import com.eshop.itemservice.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends MongoRepository<Item, String> {
    
    // Find by SKU
    Optional<Item> findBySku(String sku);
    
    // Find active items
    Page<Item> findByActiveTrue(Pageable pageable);
    
    // Find by category
    @Query("{ 'category.name': ?0, 'active': true }")
    Page<Item> findByCategoryNameAndActiveTrue(String categoryName, Pageable pageable);
    
    // Find by brand
    Page<Item> findByBrandAndActiveTrue(String brand, Pageable pageable);
    
    // Find by price range
    Page<Item> findByPriceBetweenAndActiveTrue(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);
    
    // Find in stock items
    @Query("{ 'stockQuantity': { $gt: 0 }, 'active': true }")
    Page<Item> findInStockItems(Pageable pageable);
    
    // Search by name or description (text search)
    @Query("{ $or: [ " +
           "{ 'name': { $regex: ?0, $options: 'i' } }, " +
           "{ 'description': { $regex: ?0, $options: 'i' } }, " +
           "{ 'brand': { $regex: ?0, $options: 'i' } } " +
           "], 'active': true }")
    Page<Item> searchByKeyword(String keyword, Pageable pageable);
    
    // Complex search query
    @Query("{ $and: [" +
           "  { $or: [ " +
           "    { $expr: { $eq: [?0, null] } }, " +
           "    { 'name': { $regex: ?0, $options: 'i' } }, " +
           "    { 'description': { $regex: ?0, $options: 'i' } }, " +
           "    { 'brand': { $regex: ?0, $options: 'i' } } " +
           "  ] }, " +
           "  { $or: [ { $expr: { $eq: [?1, null] } }, { 'category.name': ?1 } ] }, " +
           "  { $or: [ { $expr: { $eq: [?2, null] } }, { 'brand': ?2 } ] }, " +
           "  { $or: [ { $expr: { $eq: [?3, null] } }, { 'price': { $gte: ?3 } } ] }, " +
           "  { $or: [ { $expr: { $eq: [?4, null] } }, { 'price': { $lte: ?4 } } ] }, " +
           "  { $or: [ { $expr: { $eq: [?5, null] } }, { 'stockQuantity': { $gt: 0 } } ] }, " +
           "  { 'active': ?6 } " +
           "] }")
    Page<Item> searchItems(String keyword, String category, String brand, 
                          BigDecimal minPrice, BigDecimal maxPrice, 
                          Boolean inStock, Boolean active, Pageable pageable);
    
    // Find low stock items (for inventory management)
    @Query("{ 'stockQuantity': { $lte: 5, $gt: 0 }, 'active': true }")
    List<Item> findLowStockItems();
    
    // Find out of stock items
    @Query("{ 'stockQuantity': { $lte: 0 }, 'active': true }")
    List<Item> findOutOfStockItems();
    
    // Find by multiple IDs (for order processing)
    List<Item> findByIdInAndActiveTrue(List<String> ids);
    
    // Check SKU uniqueness
    boolean existsBySkuAndIdNot(String sku, String id);
    boolean existsBySku(String sku);
}