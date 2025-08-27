package com.eshop.orderservice.client;

import com.eshop.orderservice.dto.ItemQuoteResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "item-service", url = "${clients.item.base-url}")
public interface ItemClient {
    
    @GetMapping("/api/v1/items/{id}")
    ItemQuoteResponse getItem(@PathVariable("id") String itemId);
}