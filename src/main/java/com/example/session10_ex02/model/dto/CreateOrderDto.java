package com.example.session10_ex02.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CreateOrderDto {
    @NotNull(message = "userId không được null")
    private Long userId;

    @NotNull(message = "totalAmount không được null")
    @Min(value = 0, message = "totalAmount phải >= 0")
    private Double totalAmount;
}