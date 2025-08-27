package com.eshop.orderservice.repository;

import com.eshop.orderservice.entity.Order;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderRepository extends CassandraRepository<Order, UUID> {
    
    @Query("SELECT * FROM orders_by_id WHERE user_id = ?0 ALLOW FILTERING")
    List<Order> findByUserId(UUID userId);
}