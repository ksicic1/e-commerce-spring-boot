package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.dto.InventoryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

	@GetMapping("/inventories/{productId}")
	InventoryDTO fetchByProductId(@PathVariable Long productId);

	@PutMapping("/inventories/{productId}")
	InventoryDTO updateInventory(@PathVariable Long productId, @RequestParam int quantity);
}
