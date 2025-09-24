package com.example.foodorder.controller;

import com.example.foodorder.dto.OrderRequestDto;
import com.example.foodorder.model.FoodOrder;
import com.example.foodorder.model.User;
import com.example.foodorder.service.OrderService;
import com.example.foodorder.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;


    @PostMapping
    @ResponseBody
    public FoodOrder placeOrder(Authentication authentication,
                                @Valid @RequestBody OrderRequestDto dto) {
        String email = authentication.getName();
        User user = userService.getByEmail(email);
        return orderService.placeOrder(user, dto);
    }


    @GetMapping
    public String getMyOrders(Authentication authentication, Model model) {
        String email = authentication.getName();
        User user = userService.getByEmail(email);

        List<FoodOrder> orders = orderService.getOrdersForUser(user);
        model.addAttribute("orders", orders);

        return "orders";
    }


    @GetMapping("/admin")
    public String getAllOrders(Model model) {
        List<FoodOrder> allOrders = orderService.getAllOrders();
        model.addAttribute("orders", allOrders);

        return "admin-orders";
    }
}
