package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.ProductDTO;
import com.ecommerce.productservice.model.Product;
import com.ecommerce.productservice.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepository;

	public List<ProductDTO> fetchAll() {
		List<Product> productList = productRepository.findAll();
		List<ProductDTO> productDTOList = new ArrayList<>();

		productList.forEach(e -> productDTOList.add(
				ProductDTO.builder().id(e.getId()).name(e.getName()).price(e.getPrice()).build()));
		return productDTOList;
	}

	public ProductDTO fetchById(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Product not found"));

		return ProductDTO.builder().id(product.getId()).name(product.getName()).price(product.getPrice()).build();
	}

	public ProductDTO addProduct(ProductDTO product) {
		Product productToSave = Product.builder().id(product.getId()).name(product.getName()).price(product.getPrice())
				.build();
		productToSave = productRepository.save(productToSave);

		return ProductDTO.builder().id(productToSave.getId()).name(productToSave.getName())
				.price(productToSave.getPrice()).build();
	}
}