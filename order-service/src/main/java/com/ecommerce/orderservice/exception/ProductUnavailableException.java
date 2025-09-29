package com.ecommerce.orderservice.exception;

public class ProductUnavailableException extends RuntimeException {

	private static final String DEFAULT_MESSAGE = "Product is unavailable for order";

	public ProductUnavailableException() {
		super(DEFAULT_MESSAGE);
	}

	public ProductUnavailableException(String message) {
		super(message);
	}
}
