
package com.reddragon.ca01.service;

import com.reddragon.ca01.dto.CartItem;
import com.reddragon.ca01.dto.CheckoutForm;
import com.reddragon.ca01.dto.ShoppingCart;

import com.reddragon.ca01.entity.CustomerOrder;
import com.reddragon.ca01.entity.MenuItem;
import com.reddragon.ca01.entity.OrderStatus;

import com.reddragon.ca01.repository.CustomerOrderRepository;
import com.reddragon.ca01.repository.MenuItemRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.reddragon.ca01.entity.AppUser;

class OrderServiceTest {

    private CustomerOrderRepository orderRepository;
    private MenuItemRepository menuItemRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {

        orderRepository =
                mock(CustomerOrderRepository.class);

        menuItemRepository =
                mock(MenuItemRepository.class);

        orderService = new OrderService(
                orderRepository,
                menuItemRepository);
    }

    @Test
    void shouldRejectEmptyCart() {

        ShoppingCart cart = new ShoppingCart();

        CheckoutForm form = new CheckoutForm();

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(form, cart, new AppUser()));

        verify(orderRepository, never())
                .save(any(CustomerOrder.class));
    }

    @Test
    void shouldCalculateCorrectOrderTotal() {

        MenuItem menuItem = new MenuItem();

        menuItem.setMenuItemId(1L);
        menuItem.setName("Spring Rolls");
        menuItem.setPrice(new BigDecimal("4.50"));
        menuItem.setAvailable(true);

        when(menuItemRepository.findById(1L))
                .thenReturn(Optional.of(menuItem));

        ShoppingCart cart = new ShoppingCart();

        cart.addItem(new CartItem(
                1L,
                "Spring Rolls",
                new BigDecimal("4.50"),
                null,
                2
        ));

        CheckoutForm form = new CheckoutForm();

        form.setCustomerName("Test Customer");
        form.setCustomerEmail("test@example.com");
        form.setCustomerPhone("0850000000");

        when(orderRepository.save(any(CustomerOrder.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        CustomerOrder order =
                orderService.placeOrder(form, cart, new AppUser());

        assertEquals(
                new BigDecimal("9.00"),
                order.getTotalAmount());

        assertEquals(1, order.getOrderItems().size());

        assertEquals(
                OrderStatus.PENDING,
                order.getOrderStatus());

        verify(orderRepository)
                .save(any(CustomerOrder.class));
    }

    @Test
    void shouldUpdateOrderStatus() {

        CustomerOrder order = new CustomerOrder();

        order.setOrderId(1L);
        order.setOrderStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        orderService.updateOrderStatus(
                1L,
                OrderStatus.PREPARING);

        assertEquals(
                OrderStatus.PREPARING,
                order.getOrderStatus());

        verify(orderRepository).save(order);
    }
}
