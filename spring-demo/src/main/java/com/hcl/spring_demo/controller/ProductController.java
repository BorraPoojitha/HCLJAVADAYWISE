package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.ProductPatchRequest;
import com.hcl.spring_demo.repository.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostMapping
    public ResponseEntity<?> save(@Valid @RequestBody Product product, BindingResult result) {
        Map<String, String> errors = validationErrors(result);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @GetMapping
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public Product getProductById(
            @Positive(message = "id must be positive") @PathVariable Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @Positive(message = "id must be positive") @PathVariable Integer id,
            @Valid @RequestBody Product product,
            BindingResult result) {
        Map<String, String> errors = validationErrors(result);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        Product existingProduct = productRepository.findById(id).orElse(null);
        if (existingProduct == null) {
            return ResponseEntity.notFound().build();
        }

        existingProduct.setName(product.getName());
        existingProduct.setQty(product.getQty());
        existingProduct.setPrice(product.getPrice());
        return ResponseEntity.ok(productRepository.save(existingProduct));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchProduct(
            @Positive(message = "id must be positive") @PathVariable Integer id,
            @Valid @RequestBody ProductPatchRequest patch,
            BindingResult result) {
        Map<String, String> errors = validationErrors(result);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }

        Product existingProduct = productRepository.findById(id).orElse(null);
        if (existingProduct == null) {
            return ResponseEntity.notFound().build();
        }

        if (patch.getName() != null) {
            existingProduct.setName(patch.getName());
        }
        if (patch.getQty() != null) {
            existingProduct.setQty(patch.getQty());
        }
        if (patch.getPrice() != null) {
            existingProduct.setPrice(patch.getPrice());
        }
        return ResponseEntity.ok(productRepository.save(existingProduct));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProductById(
            @Positive(message = "id must be positive") @PathVariable Integer id) {
        Product existingProduct = productRepository.findById(id).orElse(null);
        if (existingProduct == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("product not found");
        }

        productRepository.delete(existingProduct);
        return ResponseEntity.ok("product deleted");
    }

    private Map<String, String> validationErrors(BindingResult result) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : result.getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        for (ObjectError error : result.getGlobalErrors()) {
            errors.put(error.getObjectName(), error.getDefaultMessage());
        }
        return errors;
    }
}