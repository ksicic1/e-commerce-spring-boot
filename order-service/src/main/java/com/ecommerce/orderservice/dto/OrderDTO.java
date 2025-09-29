package com.ecommerce.orderservice.dto;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class OrderDTO {
	private Long id;
	private Long productId;
	private int quantity;
}
