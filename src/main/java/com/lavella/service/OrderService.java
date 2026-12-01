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
            OrderItem orderItem = new OrderItem();
            BigDecimal priceAtOrder = dish.getPrice();
            orderItem.setDish(dish);
            orderItem.setQuantity(quantity);
            orderItem.setPriceAtOrder(priceAtOrder);
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
            total = total.add(priceAtOrder.multiply(BigDecimal.valueOf(quantity)));
        }
        order.setTotalPrice(total);
        Order finishedOrder = orderRepository.save(order);

        OrderResponse orderResponse = new OrderResponse();

        List<OrderResponse.OrderItemResponse> responseItems = new ArrayList<>();

        for (OrderItem orderItem : finishedOrder.getItems()) {
            OrderResponse.OrderItemResponse orderItemResponse = new OrderResponse.OrderItemResponse();

            orderItemResponse.setDishName(orderItem.getDish().getName());
            orderItemResponse.setPriceAtOrder(orderItem.getPriceAtOrder());
            orderItemResponse.setQuantity(orderItem.getQuantity());

            responseItems.add(orderItemResponse);
        }
        orderResponse.setOrderItems(responseItems);
        orderResponse.setTotalPrice(finishedOrder.getTotalPrice());
        orderResponse.setId(finishedOrder.getId());
        orderResponse.setOrderStatus(finishedOrder.getOrderStatus());
        orderResponse.setCreatedAt(finishedOrder.getCreatedAt());

        return orderResponse;
    }
}
