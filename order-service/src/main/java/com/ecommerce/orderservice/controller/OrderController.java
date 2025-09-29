package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@GetMapping
	public ResponseEntity<List<OrderDTO>> fetchAll() {
		return ResponseEntity.ok(orderService.fetchAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<OrderDTO> fetchById(@PathVariable Long id) {
		return ResponseEntity.ok(orderService.fetchById(id));
	}

	@PostMapping
	public ResponseEntity<OrderDTO> addOrder(@RequestBody OrderDTO order) {
		return ResponseEntity.ok(orderService.addOrder(order));
	}
}
