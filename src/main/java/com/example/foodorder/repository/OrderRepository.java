package com.example.foodorder.repository;

import com.example.foodorder.model.FoodOrder;
import com.example.foodorder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<FoodOrder, Long> {

    List<FoodOrder> findByUser(User user);
}
