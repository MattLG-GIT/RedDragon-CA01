
package com.reddragon.ca01.service;

import com.reddragon.ca01.dto.CartItem;
import com.reddragon.ca01.dto.ShoppingCart;
import com.reddragon.ca01.dto.CheckoutForm;

import com.reddragon.ca01.entity.CustomerOrder;
import com.reddragon.ca01.entity.OrderItem;
import com.reddragon.ca01.entity.OrderStatus;
import com.reddragon.ca01.entity.MenuItem;

import com.reddragon.ca01.repository.CustomerOrderRepository;
import com.reddragon.ca01.repository.MenuItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import com.reddragon.ca01.entity.AppUser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(OrderService.class);


    public OrderService(
            CustomerOrderRepository orderRepository,
            MenuItemRepository menuItemRepository) {

        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public CustomerOrder placeOrder(
            CheckoutForm form,
            ShoppingCart cart,
            AppUser user) {

        if (cart.isEmpty()) {

            throw new IllegalArgumentException(
                    "Your shopping cart is empty.");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);

        order.setCustomerName(
                form.getCustomerName().trim());

        order.setCustomerEmail(
                form.getCustomerEmail().trim());

        order.setCustomerPhone(
                form.getCustomerPhone().trim());

        order.setOrderStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {

            MenuItem menuItem = menuItemRepository
                    .findById(cartItem.getMenuItemId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "A dish in your cart no longer exists."));

            if (!menuItem.isAvailable()) {

                throw new IllegalArgumentException(
                        menuItem.getName()
                                + " is currently unavailable.");
            }

            int quantity = cartItem.getQuantity();

            if (quantity < 1 || quantity > 20) {

                throw new IllegalArgumentException(
                        "Invalid quantity for "
                                + menuItem.getName());
            }

            BigDecimal currentPrice = menuItem.getPrice();

            if (currentPrice.compareTo(
                    cartItem.getPrice()) != 0) {

                throw new IllegalArgumentException(
                        "The price of " + menuItem.getName()
                                + " has changed. Please remove it "
                                + "and add it again.");
            }

            BigDecimal subtotal = currentPrice.multiply(
                    BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();

            orderItem.setMenuItem(menuItem);
            orderItem.setDishName(menuItem.getName());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(currentPrice);
            orderItem.setSubtotal(subtotal);

            order.addOrderItem(orderItem);

            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        CustomerOrder savedOrder = orderRepository.save(order);

        logger.info(
                "Order created: ID={}, total={}",
                savedOrder.getOrderId(),
                savedOrder.getTotalAmount());

        return savedOrder;
    }

    public List<CustomerOrder> getAllOrders() {

        return orderRepository
                .findAllByOrderByOrderDateDesc();
    }

    public long getTotalOrders() {

        return orderRepository.count();
    }

    public long getPendingOrders() {

        return orderRepository.countByOrderStatus(
                OrderStatus.PENDING);
    }

    @Transactional
    public void updateOrderStatus(
            Long orderId,
            OrderStatus status) {

        CustomerOrder order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found."));

        order.setOrderStatus(status);

        orderRepository.save(order);
        logger.info(
                "Order {} status updated to {}",
                orderId, status);
    }
}
