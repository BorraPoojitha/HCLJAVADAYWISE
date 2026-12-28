package com.hcl.spring_demo.model;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public class ProductPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "product name cannot be blank")
    private String name;

    @Min(value = 0, message = "quantity cannot be negative")
    private Integer qty;

    @DecimalMin(value = "0.0", message = "price cannot be negative")
    private Double price;

    @AssertTrue(message = "at least one product field must be provided")
    public boolean isAtLeastOneFieldPresent() {
        return name != null || qty != null || price != null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getQty() {
        return qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}