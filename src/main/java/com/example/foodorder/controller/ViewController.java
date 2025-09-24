package com.example.foodorder.controller;

import com.example.foodorder.dto.OrderRequestDto;
import com.example.foodorder.model.FoodOrder;
import com.example.foodorder.model.MenuItem;
import com.example.foodorder.model.Restaurant;
import com.example.foodorder.model.User;
import com.example.foodorder.service.OrderService;
import com.example.foodorder.service.RestaurantService;
import com.example.foodorder.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final UserService userService;


    @GetMapping("/restaurants")
    public String listRestaurants(Model model) {
        List<Restaurant> restaurants = restaurantService.getAllRestaurants();
        model.addAttribute("restaurants", restaurants);
        return "restaurants"; // Thymeleaf template
    }


    @GetMapping("/restaurants/{id}/view")
    public String menu(@PathVariable Long id, Model model) {
        Restaurant restaurant = restaurantService.getRestaurantById(id);
        List<MenuItem> menu = restaurantService.getMenu(id);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menu", menu);
        return "menu"; // Thymeleaf template
    }


    @PostMapping("/restaurants/{id}/view")
    public String placeOrder(@PathVariable Long id,
                             @RequestParam Map<String, String> params,
                             @RequestParam String deliveryAddress,
                             @RequestParam String paymentMethod,
                             Authentication auth,
                             Model model) {


        String email = auth.getName();
        User user = userService.getByEmail(email);
        Long userId = user.getId();

        List<OrderRequestDto.Item> items = new ArrayList<>();
        params.forEach((key, value) -> {
            System.out.println("Key: " + key + " Value: " + value);
            if (key.startsWith("items[") && value != null && !value.isEmpty()) {
                try {
                    Long menuItemId = Long.parseLong(key.replaceAll("\\D+", ""));
                    Integer quantity = Integer.parseInt(value);
                    if (quantity > 0) {
                        items.add(new OrderRequestDto.Item(menuItemId, quantity));
                    }
                } catch (NumberFormatException e) {

                }
            }
        });

        if (items.isEmpty()) {
            model.addAttribute("error", "Morate odabrati bar jedno jelo!");
            return menu(id, model);
        }


        OrderRequestDto dto = OrderRequestDto.builder()
                .deliveryAddress(deliveryAddress)
                .paymentMethod(paymentMethod)
                .items(items)
                .build();

        try {
            orderService.placeOrder(user, dto);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Greška prilikom porudžbine: " + e.getMessage());
            return menu(id, model);
        }
        return "redirect:/orders/view";
    }


    @GetMapping("/orders/view")
    public String myOrders(Authentication auth, Model model) {
        String email = auth.getName();
        User user = userService.getByEmail(email);
        model.addAttribute("orders", orderService.getOrdersForUser(user));
        return "order"; // Thymeleaf template
    }


    @GetMapping("/admin/view")
    public String adminPanel(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        return "admin"; // Thymeleaf template
    }

    @PostMapping("/admin/view")
    public String addRestaurant(@RequestParam String name,
                                @RequestParam String description,
                                @RequestParam String address,
                                @RequestParam String phone) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setDescription(description);
        restaurant.setAddress(address);
        restaurant.setPhone(phone);

        restaurantService.addRestaurant(restaurant);
        return "redirect:/admin/view";
    }
}
