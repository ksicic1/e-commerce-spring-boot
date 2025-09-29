package com.ecommerce.inventoryservice.controller;

import com.ecommerce.inventoryservice.dto.InventoryDTO;
import com.ecommerce.inventoryservice.service.InventoryService;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
@AutoConfigureMockMvc(addFilters = false)
public class InventoryControllerTest {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	InventoryService inventoryService;

	static ObjectWriter objectWriter;

	private static final String INVENTORIES_API_URL = "/inventories";

	@BeforeAll
	static void setUpObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, false);
		objectMapper.registerModule(new JavaTimeModule());
		objectWriter = objectMapper.writer().withDefaultPrettyPrinter();
	}

	@Test
	void fetchInventories_WhenFound() throws Exception {
		InventoryDTO inventoryDTO = InventoryDTO.builder().productId(1L).stock(5).build();
		List<InventoryDTO> inventoryDTOList = Collections.singletonList(inventoryDTO);

		when(inventoryService.fetchAll()).thenReturn(inventoryDTOList);

		mockMvc.perform(get(INVENTORIES_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(inventoryDTOList.size())))
				.andExpect(jsonPath("$[0].productId").value(1)).andExpect(jsonPath("$[0].stock").value(5));
	}

	@Test
	void fetchInventories_WhenNotFound() throws Exception {
		List<InventoryDTO> inventoryDTOList = new ArrayList<>();

		when(inventoryService.fetchAll()).thenReturn(inventoryDTOList);

		mockMvc.perform(get(INVENTORIES_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(inventoryDTOList.size())));
	}

	@Test
	void fetchInventoryByProductId_WhenFound() throws Exception {
		long productId = 1L;
		InventoryDTO inventoryDTO = InventoryDTO.builder().productId(1L).stock(5).build();

		when(inventoryService.fetchByProductId(anyLong())).thenReturn(inventoryDTO);

		mockMvc.perform(get(INVENTORIES_API_URL + "/{id}", productId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("productId").value(1))
				.andExpect(jsonPath("stock").value(5));
	}

	@Test
	void fetchInventoryByProductId_WhenNotFound() throws Exception {
		long productId = 1L;
		when(inventoryService.fetchByProductId(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(INVENTORIES_API_URL + "/{id}", productId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isNoContent());
	}

	@Test
	void fetchInventoryByProductId_WhenMissingPathVariable() throws Exception {
		when(inventoryService.fetchByProductId(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(INVENTORIES_API_URL + "/{id}", "").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}

	@Test
	void updateInventory_WhenSuccessful() throws Exception {
		InventoryDTO inventoryDTO = InventoryDTO.builder().productId(1L).stock(5).build();
		when(inventoryService.updateInventory(anyLong(), anyInt())).thenReturn(inventoryDTO);

		mockMvc.perform(
						put(INVENTORIES_API_URL + "/{id}", 1).param("quantity", "5").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("productId").value(1))
				.andExpect(jsonPath("stock").value("5"));
	}

	@Test
	void updateInventory_WhenMissingPathVariable() throws Exception {
		InventoryDTO inventoryDTO = InventoryDTO.builder().productId(1L).stock(5).build();
		when(inventoryService.updateInventory(anyLong(), anyInt())).thenReturn(inventoryDTO);

		mockMvc.perform(
						put(INVENTORIES_API_URL + "/{id}", "").param("quantity", "5").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}

	@Test
	void updateInventory_WhenMissingRequestParam() throws Exception {
		InventoryDTO inventoryDTO = InventoryDTO.builder().productId(1L).stock(5).build();
		when(inventoryService.updateInventory(anyLong(), anyInt())).thenReturn(inventoryDTO);

		mockMvc.perform(put(INVENTORIES_API_URL + "/{id}", "1").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}
}
