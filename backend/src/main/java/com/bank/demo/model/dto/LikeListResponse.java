package com.bank.demo.model.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LikeListResponse {

    private Long sn;
    private Long productNo;
    private String productName;
    private BigDecimal price;
    private BigDecimal feeRate;
    private Integer purchaseQuantity;
    private BigDecimal totalFee;
    private BigDecimal totalAmount;
    private String account;
    private String email;
}
