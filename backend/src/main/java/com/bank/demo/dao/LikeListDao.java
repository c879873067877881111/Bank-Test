package com.bank.demo.dao;

import com.bank.demo.model.dto.LikeListResponse;

import java.math.BigDecimal;
import java.util.List;

public interface LikeListDao {

    Long insert(String userId, String productName, BigDecimal price,
                BigDecimal feeRate, int purchaseQuantity);

    List<LikeListResponse> getByUser(String userId);

    void delete(Long sn);

    void update(Long sn, String productName, BigDecimal price,
                BigDecimal feeRate, int purchaseQuantity);
}
