package com.ecommerce.inventoryservice.controller;

import com.ecommerce.inventoryservice.dto.InventoryDTO;
import com.ecommerce.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventories")
@RequiredArgsConstructor
public class InventoryController {

	private final InventoryService inventoryService;

	@GetMapping
	public ResponseEntity<List<InventoryDTO>> fetchAll() {
		return ResponseEntity.ok(inventoryService.fetchAll());
	}

	@GetMapping("/{productId}")
	public ResponseEntity<InventoryDTO> fetchByProductId(@PathVariable Long productId) {
		return ResponseEntity.ok(inventoryService.fetchByProductId(productId));
	}

	@PutMapping("/{productId}")
	public ResponseEntity<InventoryDTO> updateInventory(@PathVariable Long productId, @RequestParam int quantity) {
		return ResponseEntity.ok(inventoryService.updateInventory(productId, quantity));
	}
}
