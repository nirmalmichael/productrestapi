package com.nirmal.springweb;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

import com.nirmal.springweb.entities.Product;

@SpringBootTest

class ProductrestapiApplicationTests {

	@Value("${productrestapi.services.url}")
	private String baseURL;

	@Test
	void testGetProduct() {
		System.out.println(baseURL);
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor("user", "12345"));
		Product product = restTemplate.getForObject(baseURL+"1", Product.class);
		assertNotNull(product);
		assertEquals("Iphone", product.getName());
		Product cachedProduct = restTemplate.getForObject(baseURL+"1", Product.class);
		assertNotNull(cachedProduct);

	}
	@Test
	public void testCreateProduct() {
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor("user", "12345"));
		Product product = new Product();
		product.setName("Samsung");
		product.setDescription("Better");
		product.setPrice(3500);
		Product newProduct = restTemplate.postForObject(baseURL,product,Product.class);
		assertNotNull(newProduct);
		assertNotNull(newProduct.getId());
		assertEquals("Samsung",newProduct.getName());





	}

	@Test
	void testUpdateProduct() {
		RestTemplate restTemplate = new RestTemplate();
		restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor("user", "12345"));
		Product product = restTemplate.getForObject(baseURL+"1", Product.class);
		product.setPrice(2500);

		restTemplate.put(baseURL, product);
	}
}
