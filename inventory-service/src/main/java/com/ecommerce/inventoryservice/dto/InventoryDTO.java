package com.ecommerce.inventoryservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryDTO {
	private Long productId;
	private int stock;
}
