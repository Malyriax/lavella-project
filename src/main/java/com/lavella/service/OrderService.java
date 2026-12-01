package com.lavella.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.lavella.dto.CreateOrderRequest;
import com.lavella.dto.OrderResponse;
import com.lavella.entity.Dish;
import com.lavella.entity.Order;
import com.lavella.entity.OrderItem;
import com.lavella.entity.OrderStatus;
import com.lavella.exception.ResourceConflictException;
import com.lavella.repository.OrderRepository;

import jakarta.transaction.Transactional;

@Transactional
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final DishService dishService;

    public OrderService(OrderRepository orderRepository, DishService dishService) {
        this.orderRepository = orderRepository;
        this.dishService = dishService;
    }

    public OrderResponse createOrder(CreateOrderRequest orderRequest) {
        Order order = new Order();
        order.setOrderStatus(OrderStatus.PENDING);
        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderRequest.OrderItemRequest item : orderRequest.getItems()) {
            Long id = item.getDishId();
            Dish dish = dishService.getDishById(id);
            /*
             * this check is already happening inside of getDishById()
             * if(!dishService.dishExistsById(id)){
             * throw new ResourceNotFoundException("Dish", id);
             * }
             */
            if (!dish.isAvailable()) {
                throw new ResourceConflictException("Dish with id:" + id + " is not available");
            }
            Integer quantity = item.getQuantity();
            BigDecimal priceAtOrder = dish.getPrice();
            OrderItem orderItem = new OrderItem(dish, quantity, priceAtOrder, order);
            order.getItems().add(orderItem);
            total = total.add(priceAtOrder.multiply(BigDecimal.valueOf(quantity)));
        }
        order.setTotalPrice(total);
        Order finishedOrder = orderRepository.save(order);
        return mapToResponse(finishedOrder);
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> responseItems = new ArrayList<>();

        for (OrderItem orderItem : order.getItems()) {
            responseItems.add(new OrderResponse.OrderItemResponse(
                    orderItem.getDish().getName(),
                    orderItem.getQuantity(),
                    orderItem.getPriceAtOrder()));
        }

        return new OrderResponse(
                order.getId(),
                order.getOrderStatus(),
                order.getTotalPrice(),
                order.getCreatedAt(),
                responseItems);
    }
}
