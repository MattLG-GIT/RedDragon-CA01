
package com.reddragon.ca01.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private final Map<Long, CartItem> items =
            new LinkedHashMap<>();

    public void addItem(CartItem item) {

        if (item.getQuantity() < 1
                || item.getQuantity() > 20) {

            throw new IllegalArgumentException(
                    "Quantity must be between 1 and 20.");
        }

        CartItem existingItem =
                items.get(item.getMenuItemId());

        if (existingItem != null) {

            int newQuantity =
                    existingItem.getQuantity()
                            + item.getQuantity();

            if (newQuantity > 20) {
                throw new IllegalArgumentException(
                        "Maximum quantity per dish is 20.");
            }

            existingItem.setQuantity(newQuantity);

        } else {

            items.put(item.getMenuItemId(), item);
        }
    }

    public void removeItem(Long menuItemId) {

        items.remove(menuItemId);
    }

    public void updateQuantity(Long menuItemId,
                               int quantity) {

        if (quantity < 1 || quantity > 20) {

            throw new IllegalArgumentException(
                    "Quantity must be between 1 and 20.");
        }

        CartItem item = items.get(menuItemId);

        if (item != null) {
            item.setQuantity(quantity);
        }
    }

    public List<CartItem> getItems() {

        return new ArrayList<>(items.values());
    }

    public int getTotalQuantity() {

        return items.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getTotal() {

        return items.values()
                .stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO,
                        BigDecimal::add);
    }

    public boolean isEmpty() {

        return items.isEmpty();
    }

    public void clear() {

        items.clear();
    }
}
