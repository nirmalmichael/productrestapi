package com.nirmal.springweb;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.nirmal.springweb.controllers.ProductRestController;
import com.nirmal.springweb.entities.Product;
import com.nirmal.springweb.repos.ProductRepository;
import com.nirmal.springweb.security.JwtService;

@WebMvcTest(ProductRestController.class)
class ProductRestControllerMvcTest {

	private static final String PRODUCTS_URL = "/productapi/";

	private static final String CREATE_PRODUCT_URL = "/productapi/Products/";

	private static final String CONTEXT_URL = "/productapi";

	private static final int PRODUCT_PRICE = 1000;

	private static final String PRODUCT_DESCRIPTION_STRING = "Awsome";

	private static final String PRODUCT_NAME_STRING = "MacBook";

	private static final int PRODUCT_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProductRepository repository;

	@MockitoBean
	private JwtService jwtService;

	@MockitoBean
	private UserDetailsService userDetailsService;

	@MockitoBean
	private CacheManager cacheManager;
	
	@BeforeEach
	void setUpCache() {
	    when(cacheManager.getCache("Product-cache"))
	            .thenReturn(new ConcurrentMapCache("Product-cache"));
	}
	

	@Test
	void testFindAll() throws Exception {

		Product product = buildProduct();

		List<Product> products = Arrays.asList(product);
		when(repository.findAll()).thenReturn(products);
		ObjectWriter objectWriter = new ObjectMapper().writer().withDefaultPrettyPrinter();

		mockMvc.perform(get(PRODUCTS_URL).contextPath(CONTEXT_URL)).andExpect(status().isOk())
				.andExpect(content().json(objectWriter.writeValueAsString(products)));

	}

	@Test
	public void testCreateProduct() throws JsonProcessingException, Exception {

		Product product = buildProduct();
		when(repository.save(any())).thenReturn(product);

		ObjectWriter objectWriter = new ObjectMapper().writer().withDefaultPrettyPrinter();

		mockMvc.perform(post(CREATE_PRODUCT_URL).contextPath(CONTEXT_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectWriter.writeValueAsString(product))).andExpect(status().isOk())
				.andExpect(content().json(objectWriter.writeValueAsString(product)));

	}
	
	@Test
	public void testUpdateProduct() throws JsonProcessingException, Exception {

		Product product = buildProduct();
		product.setPrice(1200);
		when(repository.save(any())).thenReturn(product);

		ObjectWriter objectWriter = new ObjectMapper().writer().withDefaultPrettyPrinter();

		mockMvc.perform(put(CREATE_PRODUCT_URL).contextPath(CONTEXT_URL).contentType(MediaType.APPLICATION_JSON)
				.content(objectWriter.writeValueAsString(product))).andExpect(status().isOk())
				.andExpect(content().json(objectWriter.writeValueAsString(product)));

	}
	@Test
	public void deleteProduct() throws Exception {
		doNothing().when(repository).deleteById(PRODUCT_ID);
		mockMvc.perform(delete(CREATE_PRODUCT_URL+PRODUCT_ID).contextPath(CONTEXT_URL)).andExpect(status().isOk());
		
	}
	
	
	

	private Product buildProduct() {
		Product product = new Product();
		product.setId(PRODUCT_ID);
		product.setName(PRODUCT_NAME_STRING);
		product.setDescription(PRODUCT_DESCRIPTION_STRING);
		product.setPrice(PRODUCT_PRICE);
		return product;
	}

}
