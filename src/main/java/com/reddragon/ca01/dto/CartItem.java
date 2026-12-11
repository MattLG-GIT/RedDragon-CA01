
package com.reddragon.ca01.dto;

import java.math.BigDecimal;

public class CartItem {

    private final Long menuItemId;
    private final String name;
    private final BigDecimal price;
    private final String imageUrl;

    private int quantity;

    public CartItem(Long menuItemId,
                    String name,
                    BigDecimal price,
                    String imageUrl,
                    int quantity) {

        this.menuItemId = menuItemId;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {

        return price.multiply(
                BigDecimal.valueOf(quantity));
    }
}
