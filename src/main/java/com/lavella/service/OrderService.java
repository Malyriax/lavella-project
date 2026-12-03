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
import com.lavella.exception.ResourceNotFoundException;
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


    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
        return mapToResponse(order);
    }

    public void deleteOrderById(Long id) {
        if(!orderRepository.existsById(id)){
            throw new ResourceNotFoundException("Order", id);
        }else
        orderRepository.deleteById(id);
    }

    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return mapToResponseList(orderRepository.findByOrderStatusOrderByCreatedAtAsc(status));
    }

    public List<OrderResponse> getActiveOrders() {
        List<OrderStatus> activeStatuses = new ArrayList<>();
        activeStatuses.add(OrderStatus.PENDING);
        activeStatuses.add(OrderStatus.IN_PROGRESS);
        activeStatuses.add(OrderStatus.READY);
        return mapToResponseList(orderRepository.findByOrderStatusInOrderByCreatedAtAsc(activeStatuses));
    }

    
    public void updateOrderStatus(Long id, OrderStatus status){
        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
        OrderStatus currentStatus = order.getOrderStatus();
        if(!currentStatus.canTransitionTo(status)){
           throw new ResourceConflictException("Forbidden status change: FROM: " + currentStatus + " TO: " + status);
        }else{ 
            order.setOrderStatus(status); 
            orderRepository.save(order);
        }
    }
    public List<OrderResponse> getAllOrders(){
        return mapToResponseList(orderRepository.findAllByOrderByCreatedAtDesc());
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
    private List<OrderResponse> mapToResponseList(List<Order> orders) {
        List<OrderResponse> responses = new ArrayList<>();
        for (Order order : orders) {
            responses.add(mapToResponse(order));
        }
        return responses;
    }
}
