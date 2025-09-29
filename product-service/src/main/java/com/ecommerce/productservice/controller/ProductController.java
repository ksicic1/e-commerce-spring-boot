package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.dto.ProductDTO;
import com.ecommerce.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	@GetMapping
	public ResponseEntity<List<ProductDTO>> fetchAll() {
		return ResponseEntity.ok(productService.fetchAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductDTO> fetchById(@PathVariable Long id) {
		return ResponseEntity.ok(productService.fetchById(id));
	}

	@PostMapping
	public ResponseEntity<ProductDTO> addProduct(@RequestBody ProductDTO product) {
		return ResponseEntity.ok(productService.addProduct(product));
	}
}