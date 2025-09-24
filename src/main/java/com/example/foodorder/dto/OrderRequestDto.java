package com.example.foodorder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDto {

    @NotBlank
    private String deliveryAddress;

    @NotBlank
    private String paymentMethod;

    @NotEmpty
    private List<Item> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Item {
        @Positive
        private Long menuItemId;

        @Positive
        private Integer quantity;
    }
}
