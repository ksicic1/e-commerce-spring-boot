package com.ecommerce.inventoryservice.service;

import com.ecommerce.inventoryservice.dto.InventoryDTO;
import com.ecommerce.inventoryservice.model.Inventory;
import com.ecommerce.inventoryservice.repository.InventoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

	private final InventoryRepository inventoryRepository;

	public List<InventoryDTO> fetchAll() {
		List<Inventory> inventoryList = inventoryRepository.findAll();
		List<InventoryDTO> inventoryDTOList = new ArrayList<>();

		inventoryList.forEach(e -> inventoryDTOList.add(
				InventoryDTO.builder().productId(e.getProductId()).stock(e.getStock()).build()));
		return inventoryDTOList;
	}

	public InventoryDTO fetchByProductId(Long productId) {
		Inventory inventory = inventoryRepository.findById(productId)
				.orElseThrow(() -> new EntityNotFoundException("Inventory not found"));

		return InventoryDTO.builder().productId(inventory.getProductId()).stock(inventory.getStock()).build();
	}

	public InventoryDTO updateInventory(Long productId, int quantity) {
		InventoryDTO inventory = fetchByProductId(productId);
		int stock = inventory.getStock();

		Inventory inventoryToSave = Inventory.builder().productId(productId).stock(stock - quantity).build();
		inventoryRepository.save(inventoryToSave);

		return InventoryDTO.builder().productId(inventoryToSave.getProductId()).stock(quantity).build();
	}
}
