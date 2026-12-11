
package com.reddragon.ca01.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class MenuItemForm {

    @NotBlank(message = "Dish name is required.")
    @Size(max = 100,
            message = "Dish name must not exceed 100 characters.")
    private String name;

    @NotBlank(message = "Description is required.")
    @Size(max = 500,
            message = "Description must not exceed 500 characters.")
    private String description;

    @NotNull(message = "Price is required.")
    @DecimalMin(value = "0.01",
            message = "Price must be at least €0.01.")
    @Digits(integer = 8, fraction = 2,
            message = "Enter a valid price with up to 2 decimal places.")
    private BigDecimal price;

    @NotNull(message = "Please select a category.")
    private Long categoryId;

    @Size(max = 255,
            message = "Image URL must not exceed 255 characters.")
    private String imageUrl;

    private boolean available = true;


    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
