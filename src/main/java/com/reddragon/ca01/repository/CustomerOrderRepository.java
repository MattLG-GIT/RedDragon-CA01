package com.reddragon.ca01.repository;

import com.reddragon.ca01.entity.CustomerOrder;
import com.reddragon.ca01.entity.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface CustomerOrderRepository
        extends JpaRepository<CustomerOrder, Long> {

    @EntityGraph(attributePaths = "orderItems")
    List<CustomerOrder> findAllByOrderByOrderDateDesc();

    long countByOrderStatus(OrderStatus orderStatus);
}