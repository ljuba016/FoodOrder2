package com.example.foodorder.controller;

import com.example.foodorder.model.Restaurant;
import com.example.foodorder.model.User;
import com.example.foodorder.model.FoodOrder;
import com.example.foodorder.repository.RoleRepository;
import com.example.foodorder.service.RestaurantService;
import com.example.foodorder.service.UserService;
import com.example.foodorder.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final RoleRepository roleRepository;


    @GetMapping("")
    public String adminHome(Model model) {
        model.addAttribute("message", "Dobrodošli na Admin Panel!");
        return "admin"; // jer je fajl admin.html direktno u templates
    }


    @GetMapping("/users")
    public String usersPage(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/admin-users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", userService.getUserById(id));
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/admin-users-form";
    }


    @PostMapping("/users/edit/{id}")
    public String editUserSubmit(@PathVariable Long id, @ModelAttribute User user) {
        userService.updateUser(id, user);
        return "redirect:/admin/users";
    }




    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }


    @GetMapping("/restaurants")
    public String restaurantsPage(Model model) {
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        return "admin/admin-restaurants";
    }

    @GetMapping("/restaurants/add")
    public String addRestaurantForm(Model model) {
        model.addAttribute("restaurant", new Restaurant());
        return "admin/admin-restaurants-form";
    }

    @PostMapping("/restaurants/add")
    public String addRestaurantSubmit(@ModelAttribute Restaurant restaurant) {
        restaurantService.saveRestaurant(restaurant);
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/restaurants/edit/{id}")
    public String editRestaurantForm(@PathVariable Long id, Model model) {
        model.addAttribute("restaurant", restaurantService.getRestaurantById(id));
        return "admin/admin-restaurants-form";
    }

    @PostMapping("/restaurants/edit/{id}")
    public String editRestaurantSubmit(@PathVariable Long id, @ModelAttribute Restaurant restaurant) {
        restaurantService.updateRestaurant(id, restaurant);
        return "redirect:/admin/restaurants";
    }

    @GetMapping("/restaurants/delete/{id}")
    public String deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return "redirect:/admin/restaurants";
    }


    @GetMapping("/orders")
    public String ordersPage(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/admin-orders";
    }
    @GetMapping("/orders/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return "redirect:/admin/orders";
    }
    @GetMapping("/orders/view/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrderById(id));
        return "admin/admin-orders-view";
    }

    @PostMapping("/orders/update-status/{id}")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        orderService.updateOrderStatus(id, status);
        return "redirect:/admin/orders/view/" + id;
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex, Model model) {
        model.addAttribute("errorMessage", ex.getMessage());
        return "admin/admin-error";
    }
}
