package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.dto.ProductDTO;
import com.ecommerce.productservice.service.ProductService;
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

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	ProductService productService;

	static ObjectWriter objectWriter;

	private static final String PRODUCTS_API_URL = "/products";

	@BeforeAll
	static void setUpObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, false);
		objectMapper.registerModule(new JavaTimeModule());
		objectWriter = objectMapper.writer().withDefaultPrettyPrinter();
	}

	@Test
	void fetchProducts_WhenFound() throws Exception {
		ProductDTO productDTO = ProductDTO.builder().id(1L).name("Laptop").price(1800).build();
		List<ProductDTO> productDTOList = Collections.singletonList(productDTO);

		when(productService.fetchAll()).thenReturn(productDTOList);

		mockMvc.perform(get(PRODUCTS_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(productDTOList.size()))).andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("Laptop")).andExpect(jsonPath("$[0].price").value(1800));
	}

	@Test
	void fetchProducts_WhenNotFound() throws Exception {
		List<ProductDTO> productDTOList = new ArrayList<>();

		when(productService.fetchAll()).thenReturn(productDTOList);

		mockMvc.perform(get(PRODUCTS_API_URL).contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(productDTOList.size())));
	}

	@Test
	void fetchProductById_WhenFound() throws Exception {
		long productId = 1L;
		ProductDTO productDTO = ProductDTO.builder().id(1L).name("Laptop").price(1800).build();

		when(productService.fetchById(anyLong())).thenReturn(productDTO);

		mockMvc.perform(get(PRODUCTS_API_URL + "/{id}", productId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("id").value(1))
				.andExpect(jsonPath("name").value("Laptop")).andExpect(jsonPath("price").value(1800));
	}

	@Test
	void fetchProductById_WhenNotFound() throws Exception {
		long productId = 1L;
		when(productService.fetchById(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(PRODUCTS_API_URL + "/{id}", productId).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isNoContent());
	}

	@Test
	void fetchProductById_WhenMissingPathVariable() throws Exception {
		when(productService.fetchById(anyLong())).thenThrow(new EntityNotFoundException());

		mockMvc.perform(get(PRODUCTS_API_URL + "/{id}", "").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
	}

	@Test
	void addProduct_WhenSuccessful() throws Exception {
		ProductDTO productDTO = ProductDTO.builder().name("Keyboard").price(50).build();
		String requestJson = objectWriter.writeValueAsString(productDTO);

		productDTO.setId(1L);
		when(productService.addProduct(any())).thenReturn(productDTO);

		mockMvc.perform(post(PRODUCTS_API_URL).content(requestJson).contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("id").value(1))
				.andExpect(jsonPath("name").value("Keyboard")).andExpect(jsonPath("price").value(50));
	}

}
