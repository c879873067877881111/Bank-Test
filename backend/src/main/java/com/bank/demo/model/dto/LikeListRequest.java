package com.bank.demo.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LikeListRequest {

    @NotBlank(message = "產品名稱不可為空")
    private String productName;

    @NotNull(message = "產品價格不可為空")
    @DecimalMin(value = "0.0001", message = "產品價格必須大於 0")
    @DecimalMax(value = "99999999999999", message = "產品價格超出範圍")
    @Digits(integer = 14, fraction = 4, message = "產品價格最多 14 位整數、4 位小數")
    private BigDecimal price;

    @NotNull(message = "手續費率不可為空")
    @DecimalMin(value = "0", inclusive = true, message = "手續費率不可為負數")
    @DecimalMax(value = "1", message = "手續費率不可超過 1")
    @Digits(integer = 1, fraction = 4, message = "手續費率最多 4 位小數")
    private BigDecimal feeRate;

    @NotNull(message = "購買數量不可為空")
    @Min(value = 1, message = "購買數量至少為 1")
    private Integer purchaseQuantity;
}
