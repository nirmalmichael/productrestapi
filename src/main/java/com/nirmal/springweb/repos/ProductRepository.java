package com.nirmal.springweb.repos;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nirmal.springweb.entities.Product;

public interface ProductRepository extends JpaRepository<Product,Integer > {

}
