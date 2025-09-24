package com.example.foodorder.service;

import com.example.foodorder.dto.OrderRequestDto;
import com.example.foodorder.model.FoodOrder;
import com.example.foodorder.model.MenuItem;
import com.example.foodorder.model.OrderItem;
import com.example.foodorder.model.User;
import com.example.foodorder.repository.MenuItemRepository;
import com.example.foodorder.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service

public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public FoodOrder placeOrder(User user, OrderRequestDto dto) {
        FoodOrder order = new FoodOrder();
        order.setUser(user);
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setStatus("PENDING"); // ili "NEW"

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderRequestDto.Item itemDto : dto.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemDto.getMenuItemId())
                    .orElseThrow(() -> new RuntimeException("Jelo nije pronađeno"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setItemNameSnapshot(menuItem.getName());
            orderItem.setPriceAtOrder(menuItem.getPrice());
            orderItem.setQuantity(itemDto.getQuantity());

            orderItems.add(orderItem);


            BigDecimal quantity = BigDecimal.valueOf(itemDto.getQuantity());
            totalPrice = totalPrice.add(menuItem.getPrice().multiply(quantity));
        }

        order.setItems(orderItems);
        order.setTotalPrice(totalPrice);

        return orderRepository.save(order);
    }


    public List<FoodOrder> getAllOrders() {
        return orderRepository.findAll();
    }


    public FoodOrder getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Narudžbina nije pronađena"));
    }


    public List<FoodOrder> getOrdersForUser(User user) {
        return orderRepository.findByUser(user);
    }


    public FoodOrder updateOrderStatus(Long id, String status) {
        FoodOrder order = getOrderById(id);
        order.setStatus(status);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Narudžbina nije pronađena");
        }
        orderRepository.deleteById(id);
    }
}