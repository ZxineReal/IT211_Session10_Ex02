package com.example.session10_ex02.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PaymentRequestDto {
    @NotNull(message = "orderId không được null")
    private Long orderId;

    @NotNull(message = "userId không được null")
    private Long userId;

    @NotNull(message = "amount không được null")
    @Min(value = 1, message = "amount phải > 0")
    private Double amount;
}