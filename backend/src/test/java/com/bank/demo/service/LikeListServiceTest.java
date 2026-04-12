package com.bank.demo.service;

import com.bank.demo.config.TestcontainersConfig;
import com.bank.demo.exception.DataNotFoundException;
import com.bank.demo.model.dto.LikeListRequest;
import com.bank.demo.model.dto.LikeListResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfig.class)
public class LikeListServiceTest {

    @Autowired
    private LikeListService likeListService;

    @Test
    public void getAll_shouldReturnList() {
        List<LikeListResponse> result = likeListService.getAll();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("測試基金", result.get(0).getProductName());
    }

    @Transactional
    @Test
    public void add_shouldReturnSn() {
        LikeListRequest request = new LikeListRequest();
        request.setProductName("新基金");
        request.setPrice(BigDecimal.valueOf(20000));
        request.setFeeRate(BigDecimal.valueOf(0.03));
        request.setPurchaseQuantity(1);

        Long sn = likeListService.add(request);

        assertNotNull(sn);
    }

    @Transactional
    @Test
    public void delete_shouldSoftDelete() {
        likeListService.delete(1L);

        List<LikeListResponse> result = likeListService.getAll();
        boolean found = result.stream().anyMatch(r -> r.getSn() == 1L);
        assertFalse(found);
    }

    @Transactional
    @Test
    public void delete_notFound_shouldThrowException() {
        assertThrows(DataNotFoundException.class, () -> likeListService.delete(9999L));
    }

    @Transactional
    @Test
    public void update_notFound_shouldThrowException() {
        LikeListRequest request = new LikeListRequest();
        request.setProductName("不存在");
        request.setPrice(BigDecimal.valueOf(100));
        request.setFeeRate(BigDecimal.valueOf(0.01));
        request.setPurchaseQuantity(1);

        assertThrows(DataNotFoundException.class, () -> likeListService.update(9999L, request));
    }

    @Transactional
    @Test
    public void update_shouldModifyData() {
        LikeListRequest request = new LikeListRequest();
        request.setProductName("更新基金");
        request.setPrice(BigDecimal.valueOf(50000));
        request.setFeeRate(BigDecimal.valueOf(0.1));
        request.setPurchaseQuantity(3);

        likeListService.update(1L, request);

        List<LikeListResponse> result = likeListService.getAll();
        LikeListResponse updated = result.stream()
                .filter(r -> r.getSn() == 1L)
                .findFirst()
                .orElse(null);

        assertNotNull(updated);
        assertEquals("更新基金", updated.getProductName());
        assertEquals(0, BigDecimal.valueOf(50000).compareTo(updated.getPrice()));
        assertEquals(3, updated.getPurchaseQuantity());
    }
}