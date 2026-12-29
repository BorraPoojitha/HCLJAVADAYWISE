package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.exception.ProductNotFoundException;
import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.model.ProductPatchRequest;
import com.hcl.spring_demo.repository.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
        return findProduct(id);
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

        Product existingProduct = findProduct(id);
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

        Product existingProduct = findProduct(id);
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
        Product existingProduct = findProduct(id);
        productRepository.delete(existingProduct);
        return ResponseEntity.ok("product deleted");
    }

    @GetMapping("/search")
    public List<Product> searchProductByName(@RequestParam String name) {
        return productRepository.findByName(name);
    }

    @GetMapping("/search/contains")
    public List<Product> findAllByNameContainingIgnoreCase(@RequestParam String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @GetMapping("/search/filter")
    public List<Product> searchByNameAndPrice(
            @RequestParam String name,
            @RequestParam Double price) {
        return productRepository.findByNameAndPrice(name, price);
    }

    @GetMapping("/pagination")
    public Page<Product> getProducts(
            @Min(value = 0, message = "page must not be negative")
            @RequestParam(defaultValue = "0") int page,
            @Min(value = 1, message = "size must be at least 1")
            @RequestParam(defaultValue = "3") int size) {
        return productRepository.findAll(PageRequest.of(page, size));
    }

    private Product findProduct(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));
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