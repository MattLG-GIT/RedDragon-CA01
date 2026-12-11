
package com.reddragon.ca01.controller;

import com.reddragon.ca01.dto.CheckoutForm;
import com.reddragon.ca01.dto.ShoppingCart;
import com.reddragon.ca01.entity.CustomerOrder;
import com.reddragon.ca01.service.CartService;
import com.reddragon.ca01.service.OrderService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import com.reddragon.ca01.entity.AppUser;
import com.reddragon.ca01.service.UserService;
import java.security.Principal;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;

    public CheckoutController(
            CartService cartService,
            OrderService orderService,
            UserService userService) {

        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String showCheckout(
            HttpSession session,
            Model model) {

        ShoppingCart cart = cartService.getCart(session);

        if (cart.isEmpty()) {

            return "redirect:/cart";
        }

        model.addAttribute(
                "checkoutForm", new CheckoutForm());

        model.addAttribute("cart", cart);

        return "checkout";
    }

    @PostMapping
    public String placeOrder(
            @Valid @ModelAttribute("checkoutForm")
            CheckoutForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes,
            Principal principal) {

        ShoppingCart cart = cartService.getCart(session);

        if (cart.isEmpty()) {

            return "redirect:/cart";
        }

        model.addAttribute("cart", cart);

        if (bindingResult.hasErrors()) {

            return "checkout";
        }

        try {

            AppUser user = userService.getUserByEmail(
                    principal.getName());

            CustomerOrder order =
                    orderService.placeOrder(form, cart, user);

            cartService.clearCart(session);

            redirectAttributes.addFlashAttribute(
                    "cartSuccess",
                    "Order #" + order.getOrderId()
                            + " placed successfully! "
                            + "Thank you for choosing Red Dragon.");

            return "redirect:/cart";

        } catch (IllegalArgumentException exception) {

            model.addAttribute(
                    "checkoutError",
                    exception.getMessage());

            return "checkout";
        }
    }
}
