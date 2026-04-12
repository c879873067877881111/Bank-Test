package com.bank.demo.rowmapper;

import com.bank.demo.model.dto.LikeListResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LikeListRowMapperTest {

    private final LikeListRowMapper rowMapper = new LikeListRowMapper();

    @Test
    public void mapRow_shouldMapCorrectly() throws Exception {
        ResultSet rs = mock(ResultSet.class);

        when(rs.getLong("sn")).thenReturn(1L);
        when(rs.getLong("product_no")).thenReturn(100L);
        when(rs.getString("product_name")).thenReturn("iPhone");
        when(rs.getBigDecimal("price")).thenReturn(BigDecimal.valueOf(30000));
        when(rs.getBigDecimal("fee_rate")).thenReturn(BigDecimal.valueOf(0.1));
        when(rs.getInt("purchase_quantity")).thenReturn(2);
        when(rs.getBigDecimal("total_fee")).thenReturn(BigDecimal.valueOf(3000));
        when(rs.getBigDecimal("total_amount")).thenReturn(BigDecimal.valueOf(60000));
        when(rs.getString("account")).thenReturn("bank001");
        when(rs.getString("email")).thenReturn("test@test.com");

        LikeListResponse result = rowMapper.mapRow(rs, 1);

        assertEquals(1L, result.getSn());
        assertEquals(100L, result.getProductNo());
        assertEquals("iPhone", result.getProductName());
        assertEquals(BigDecimal.valueOf(30000), result.getPrice());
        assertEquals(2, result.getPurchaseQuantity());
        assertEquals("bank001", result.getAccount());
        assertEquals("test@test.com", result.getEmail());
    }
}