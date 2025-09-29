package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.exception.ProductUnavailableException;
import com.ecommerce.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
public class OrderControllerTest {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	OrderService orderService;

	static ObjectWriter objectWriter;

	private static final String ORDERS_API_URL = "/orders";

	@BeforeAll
	static void setUpObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, false);
		objectMapper.registerModule(new JavaTimeModule());
		objectWriter = objectMapper.writer().withDefaultPrettyPrinter();
	}

	@Test
	void fetchOrders_WhenFound() throws Exception {
		OrderDTO orderDTO = OrderDTO.builder().id(1L).productId(5L).quantity(2).build();
		List<OrderDTO> orderDTOList = Collections.singletonList(orderDTO);

		when(orderService.fetchAll()).thenReturn(orderDTOList);

		mockMvc.perform(get(ORDERS_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(orderDTOList.size()))).andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].productId").value("5")).andExpect(jsonPath("$[0].quantity").value("2"));
	}

	@Test
	void fetchOrders_WhenNotFound() throws Exception {
		List<OrderDTO> orderDTOList = new ArrayList<>();

		when(orderService.fetchAll()).thenReturn(orderDTOList);

		mockMvc.perform(get(ORDERS_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(orderDTOList.size())));
	}

	@Test
	void fetchOrderById_WhenFound() throws Exception {
		long orderId = 15L;
		OrderDTO orderDTO = OrderDTO.builder().id(15L).productId(22L).quantity(1).build();

		when(orderService.fetchById(anyLong())).thenReturn(orderDTO);

		mockMvc.perform(get(ORDERS_API_URL + "/{id}", orderId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("id").value(15))
				.andExpect(jsonPath("productId").value("22")).andExpect(jsonPath("quantity").value("1"));
	}

	@Test
	void fetchOrderById_WhenNotFound() throws Exception {
		long orderId = 15L;
		when(orderService.fetchById(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(ORDERS_API_URL + "/{id}", orderId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isNoContent());
	}

	@Test
	void fetchOrderById_WhenMissingPathVariable() throws Exception {
		when(orderService.fetchById(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(ORDERS_API_URL + "/{id}", "").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}

	@Test
	void addOrder_WhenOrderAddedSuccessful() throws Exception {
		OrderDTO orderDTO = OrderDTO.builder().productId(5L).quantity(2).build();
		String requestJson = objectWriter.writeValueAsString(orderDTO);

		orderDTO.setId(1L);
		when(orderService.addOrder(any())).thenReturn(orderDTO);

		mockMvc.perform(post(ORDERS_API_URL).content(requestJson).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("id").value(1))
				.andExpect(jsonPath("productId").value("5")).andExpect(jsonPath("quantity").value(2));
	}

	@Test
	void addOrder_WhenProductNotFound() throws Exception {
		OrderDTO orderDTO = OrderDTO.builder().productId(5L).quantity(2).build();
		String requestJson = objectWriter.writeValueAsString(orderDTO);

		when(orderService.addOrder(any())).thenThrow(new ProductNotFoundException());

		mockMvc.perform(post(ORDERS_API_URL).content(requestJson).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().is2xxSuccessful());
	}

	@Test
	void addOrder_WhenProductUnavailable() throws Exception {
		OrderDTO orderDTO = OrderDTO.builder().productId(5L).quantity(2).build();
		String requestJson = objectWriter.writeValueAsString(orderDTO);

		when(orderService.addOrder(any())).thenThrow(new ProductUnavailableException());

		mockMvc.perform(post(ORDERS_API_URL).content(requestJson).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().is4xxClientError());
	}

}
