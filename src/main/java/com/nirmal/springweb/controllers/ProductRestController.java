package com.nirmal.springweb.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.nirmal.springweb.entities.Product;
import com.nirmal.springweb.repos.ProductRepository;

@RestController
public class ProductRestController {

	@Autowired
	ProductRepository repository;

	private static final Logger LOGGER=LoggerFactory.getLogger(ProductRestController.class);

	@RequestMapping(value="/",method=RequestMethod.GET)

	public List<Product> getProducts(){
		return repository.findAll();

	}
	@RequestMapping(value="/Products/{id}",method=RequestMethod.GET)
	@Transactional(readOnly = true)

	@Cacheable("Product-cache")
	public Product getProduct(@PathVariable("id")int id) {

		LOGGER.info("Finding product by ID:"+id);
		return repository.findById(id).get();
	}


	@RequestMapping(value="/Products/",method=RequestMethod.POST)
	public Product createProduct(@RequestBody Product product)
	{
		return repository.save(product);
	}

	@RequestMapping(value="/Products/",method=RequestMethod.PUT)
	@CacheEvict(value = "Product-cache", key = "#product.id")
	public Product updateProduct(@RequestBody Product product)
	{
		return repository.save(product);
	}
	@RequestMapping(value="/Products/{id}",method=RequestMethod.DELETE)

	@CacheEvict(value = "Product-cache", key = "#id")
	public void deleteProduct(@PathVariable("id")int id) {
		 repository.deleteById(id);
	}

}
