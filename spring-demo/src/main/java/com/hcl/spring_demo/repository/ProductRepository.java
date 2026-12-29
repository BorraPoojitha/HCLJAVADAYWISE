package com.hcl.spring_demo.repository;

import com.hcl.spring_demo.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByName(String name);

    List<Product> findByPrice(Double price);

    List<Product> findByNameAndPrice(String name, Double price);

    List<Product> findByNameContainingIgnoreCase(String name);
}