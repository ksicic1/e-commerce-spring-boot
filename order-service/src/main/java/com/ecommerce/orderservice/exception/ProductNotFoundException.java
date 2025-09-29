package com.ecommerce.orderservice.exception;

public class ProductNotFoundException extends RuntimeException {

	private static final String DEFAULT_MESSAGE = "Product is not found";

	public ProductNotFoundException() {
		super(DEFAULT_MESSAGE);
	}

	public ProductNotFoundException(String message) {
		super(message);
	}
}

