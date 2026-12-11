
package com.reddragon.ca01.service;

import com.reddragon.ca01.dto.CartItem;
import com.reddragon.ca01.dto.ShoppingCart;
import com.reddragon.ca01.entity.MenuItem;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

@Service
public class CartService {

    private final MenuService menuService;

    public CartService(MenuService menuService) {

        this.menuService = menuService;
    }

    public ShoppingCart getCart(HttpSession session) {

        ShoppingCart cart = (ShoppingCart)
                session.getAttribute("shoppingCart");

        if (cart == null) {

            cart = new ShoppingCart();

            session.setAttribute(
                    "shoppingCart", cart);
        }

        return cart;
    }

    public void addToCart(Long menuItemId,
                          int quantity,
                          HttpSession session) {

        if (quantity < 1 || quantity > 20) {

            throw new IllegalArgumentException(
                    "Quantity must be between 1 and 20.");
        }

        MenuItem menuItem =
                menuService.getMenuItemById(menuItemId);

        if (!menuItem.isAvailable()) {

            throw new IllegalArgumentException(
                    "This dish is currently unavailable.");
        }

        CartItem cartItem = new CartItem(
                menuItem.getMenuItemId(),
                menuItem.getName(),
                menuItem.getPrice(),
                menuItem.getImageUrl(),
                quantity
        );

        getCart(session).addItem(cartItem);
    }

    public void removeFromCart(Long menuItemId,
                               HttpSession session) {

        getCart(session).removeItem(menuItemId);
    }

    public void updateQuantity(Long menuItemId,
                               int quantity,
                               HttpSession session) {

        getCart(session).updateQuantity(
                menuItemId, quantity);
    }

    public void clearCart(HttpSession session) {

        getCart(session).clear();
    }
}
