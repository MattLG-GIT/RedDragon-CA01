
package com.reddragon.ca01.controller;

import com.reddragon.ca01.service.CartService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {

        this.cartService = cartService;
    }

    // Display shopping cart

    @GetMapping
    public String viewCart(HttpSession session,
                           Model model) {

        model.addAttribute(
                "cart",
                cartService.getCart(session));

        return "cart";
    }

    // Add a dish to the cart

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long menuItemId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            cartService.addToCart(
                    menuItemId,
                    quantity,
                    session);

            redirectAttributes.addFlashAttribute(
                    "cartSuccess",
                    "Dish added to your cart!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "cartError",
                    exception.getMessage());
        }

        return "redirect:/menu";
    }

    // Update dish quantity

    @PostMapping("/update")
    public String updateCart(
            @RequestParam Long menuItemId,
            @RequestParam int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            cartService.updateQuantity(
                    menuItemId,
                    quantity,
                    session);

            redirectAttributes.addFlashAttribute(
                    "cartSuccess",
                    "Cart updated successfully!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "cartError",
                    exception.getMessage());
        }

        return "redirect:/cart";
    }

    // Remove a dish

    @PostMapping("/remove")
    public String removeFromCart(
            @RequestParam Long menuItemId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        cartService.removeFromCart(
                menuItemId,
                session);

        redirectAttributes.addFlashAttribute(
                "cartSuccess",
                "Dish removed from your cart.");

        return "redirect:/cart";
    }

    // Clear the entire shopping cart

    @PostMapping("/clear")
    public String clearCart(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        cartService.clearCart(session);

        redirectAttributes.addFlashAttribute(
                "cartSuccess",
                "Shopping cart cleared.");

        return "redirect:/cart";
    }
}
