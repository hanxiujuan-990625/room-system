package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 退居処理DTO
 */
@Data
public class CheckoutDTO {
    @NotNull(message = "退居日は必須です")
    private LocalDate checkOutDate;

    private String checkOutReason;
}
