package com.bank.demo.rowmapper;

import com.bank.demo.model.dto.LikeListResponse;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LikeListRowMapper implements RowMapper<LikeListResponse> {

    @Override
    public LikeListResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        LikeListResponse resp = new LikeListResponse();
        resp.setSn(rs.getLong("sn"));
        resp.setProductNo(rs.getLong("product_no"));
        resp.setProductName(rs.getString("product_name"));
        resp.setPrice(rs.getBigDecimal("price"));
        resp.setFeeRate(rs.getBigDecimal("fee_rate"));
        resp.setPurchaseQuantity(rs.getInt("purchase_quantity"));
        resp.setTotalFee(rs.getBigDecimal("total_fee"));
        resp.setTotalAmount(rs.getBigDecimal("total_amount"));
        resp.setAccount(rs.getString("account"));
        resp.setEmail(rs.getString("email"));
        return resp;
    }
}