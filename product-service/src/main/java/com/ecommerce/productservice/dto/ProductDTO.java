package com.ecommerce.productservice.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ProductDTO {
	private Long id;
	private String name;
	private double price;
}

