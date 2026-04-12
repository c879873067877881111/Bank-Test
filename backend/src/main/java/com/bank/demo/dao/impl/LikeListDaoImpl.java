package com.bank.demo.dao.impl;

import com.bank.demo.dao.LikeListDao;
import com.bank.demo.rowmapper.LikeListRowMapper;
import com.bank.demo.model.dto.LikeListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LikeListDaoImpl implements LikeListDao {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public Long insert(String userId, String productName, BigDecimal price,
                        BigDecimal feeRate, int purchaseQuantity) {
        String sql = "SELECT sn FROM sp_insert_like(:userId, :productName, :price, :feeRate, :purchaseQuantity)";

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("productName", productName);
        params.put("price", price);
        params.put("feeRate", feeRate);
        params.put("purchaseQuantity", purchaseQuantity);

        return namedParameterJdbcTemplate.queryForObject(sql, params, Long.class);
    }

    @Override
    public List<LikeListResponse> getByUser(String userId) {
        String sql = "SELECT sn, product_no, product_name, price, fee_rate, purchase_quantity, total_fee, total_amount, account, email FROM sp_get_likes_by_user(:userId)";

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        return namedParameterJdbcTemplate.query(sql, params, new LikeListRowMapper());
    }

    @Override
    public void delete(Long sn) {
        String sql = "SELECT sp_delete_like(:sn)";

        Map<String, Object> params = new HashMap<>();
        params.put("sn", sn);

        namedParameterJdbcTemplate.queryForList(sql, params);
    }

    @Override
    public void update(Long sn, String productName, BigDecimal price,
                        BigDecimal feeRate, int purchaseQuantity) {
        String sql = "SELECT sp_update_like(:sn, :productName, :price, :feeRate, :purchaseQuantity)";

        Map<String, Object> params = new HashMap<>();
        params.put("sn", sn);
        params.put("productName", productName);
        params.put("price", price);
        params.put("feeRate", feeRate);
        params.put("purchaseQuantity", purchaseQuantity);

        namedParameterJdbcTemplate.queryForList(sql, params);
    }
}
