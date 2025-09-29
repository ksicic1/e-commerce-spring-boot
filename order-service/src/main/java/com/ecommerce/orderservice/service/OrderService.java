package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.InventoryClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.dto.InventoryDTO;
import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.dto.ProductDTO;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.exception.ProductUnavailableException;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductClient productClient;
	private final InventoryClient inventoryClient;

	public List<OrderDTO> fetchAll() {
		List<Order> orderList = orderRepository.findAll();
		List<OrderDTO> orderDTOList = new ArrayList<>();

		orderList.forEach(e -> orderDTOList.add(
				OrderDTO.builder().id(e.getId()).productId(e.getProductId()).quantity(e.getQuantity()).build()));
		return orderDTOList;
	}

	public OrderDTO fetchById(Long id) {
		Order order = orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order not found"));

		return OrderDTO.builder().id(order.getId()).productId(order.getProductId()).quantity(order.getQuantity())
				.build();
	}

	public OrderDTO addOrder(OrderDTO order) {
		ProductDTO product = productClient.getProductById(order.getProductId());

		if (product != null) {
			InventoryDTO inventoryDTO = inventoryClient.fetchByProductId(order.getProductId());

			if (inventoryDTO == null || order.getQuantity() > inventoryDTO.getStock()) {
				throw new ProductUnavailableException();
			}

			Order orderToSave = Order.builder().id(order.getId()).productId(order.getProductId())
					.quantity(order.getQuantity()).build();
			orderToSave = orderRepository.save(orderToSave);

			inventoryClient.updateInventory(orderToSave.getProductId(), orderToSave.getQuantity());

			return OrderDTO.builder().id(orderToSave.getId()).productId(orderToSave.getProductId())
					.quantity(orderToSave.getQuantity()).build();
		} else {
			throw new ProductNotFoundException();
		}
	}
}
