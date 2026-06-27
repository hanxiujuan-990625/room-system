package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 支払い記録作成DTO
 */
@Data
public class PaymentCreateDTO {
    @NotNull(message = "請求書IDは必須です")
    private Long billId;

    @NotNull(message = "支払い金額は必須です")
    private BigDecimal paidAmount;

    @NotNull(message = "支払い日は必須です")
    private LocalDate paidAt;

    private String paymentMethod;

    private String remark;
}
