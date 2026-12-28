package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import com.hcl.spring_demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepository;

    @Test
    void putRejectsInvalidProductFields() throws Exception {
        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"qty\":-1,\"price\":-2.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.qty").exists())
                .andExpect(jsonPath("$.price").exists());

        verifyNoInteractions(productRepository);
    }

    @Test
    void putAcceptsValidProduct() throws Exception {
        Product existing = new Product(1, "Old name", 1, 10.0);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"qty\":2,\"price\":12.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mouse"))
                .andExpect(jsonPath("$.qty").value(2));

        verify(productRepository).save(existing);
    }

    @Test
    void patchRejectsNegativeQuantity() throws Exception {
        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qty\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.qty").exists());

        verifyNoInteractions(productRepository);
    }

    @Test
    void patchAcceptsOnlyTheSuppliedValidField() throws Exception {
        Product existing = new Product(1, "Keyboard", 4, 25.0);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(patch("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qty\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.qty").value(5))
                .andExpect(jsonPath("$.price").value(25.0));

        verify(productRepository).save(existing);
    }

    @Test
    void deleteRejectsNonPositiveId() throws Exception {
        mockMvc.perform(delete("/products/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productRepository);
    }

    @Test
    void deleteAcceptsPositiveId() throws Exception {
        Product existing = new Product(1, "Keyboard", 4, 25.0);
        when(productRepository.findById(1)).thenReturn(Optional.of(existing));

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk());

        verify(productRepository).delete(existing);
    }
}