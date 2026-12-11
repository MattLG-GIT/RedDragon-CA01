
package com.reddragon.ca01.controller;

import com.reddragon.ca01.entity.OrderStatus;
import com.reddragon.ca01.service.OrderService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(
            OrderService orderService) {

        this.orderService = orderService;
    }

    @GetMapping
    public String manageOrders(Model model) {

        model.addAttribute(
                "orders",
                orderService.getAllOrders());

        model.addAttribute(
                "totalOrders",
                orderService.getTotalOrders());

        model.addAttribute(
                "pendingOrders",
                orderService.getPendingOrders());

        model.addAttribute(
                "statuses",
                OrderStatus.values());

        return "admin/order-management";
    }

    @PostMapping("/status/{id}")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status,
            RedirectAttributes redirectAttributes) {

        try {

            orderService.updateOrderStatus(id, status);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Order status updated successfully!");

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage());
        }

        return "redirect:/admin/orders";
    }
}
