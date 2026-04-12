package com.bank.demo.dao.impl;

import com.bank.demo.config.TestcontainersConfig;
import com.bank.demo.dao.LikeListDao;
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
public class LikeListDaoImplTest {

    @Autowired
    private LikeListDao likeListDao;

    @Test
    public void getByUser_shouldReturnList() {
        List<LikeListResponse> result = likeListDao.getByUser("A123456789");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("測試基金", result.get(0).getProductName());
    }

    @Test
    public void getByUser_unknownUser_shouldReturnEmpty() {
        List<LikeListResponse> result = likeListDao.getByUser("XXXXXXXXXX");
        assertTrue(result.isEmpty());
    }

    @Transactional
    @Test
    public void insert_shouldReturnSn() {
        Long sn = likeListDao.insert("A123456789", "新產品", BigDecimal.valueOf(5000), BigDecimal.valueOf(0.05), 2);
        assertNotNull(sn);
    }

    @Transactional
    @Test
    public void delete_shouldSoftDelete() {
        likeListDao.delete(1L);

        List<LikeListResponse> result = likeListDao.getByUser("A123456789");
        boolean found = result.stream().anyMatch(r -> r.getSn() == 1L);
        assertFalse(found);
    }

    @Transactional
    @Test
    public void delete_notFound_shouldThrowException() {
        assertThrows(Exception.class, () -> likeListDao.delete(9999L));
    }

    @Transactional
    @Test
    public void update_notFound_shouldThrowException() {
        assertThrows(Exception.class, () ->
                likeListDao.update(9999L, "不存在", BigDecimal.valueOf(100), BigDecimal.valueOf(0.01), 1));
    }

    @Transactional
    @Test
    public void update_shouldModifyData() {
        likeListDao.update(1L, "更新產品", BigDecimal.valueOf(8000), BigDecimal.valueOf(0.08), 5);

        List<LikeListResponse> result = likeListDao.getByUser("A123456789");
        LikeListResponse updated = result.stream()
                .filter(r -> r.getSn() == 1L)
                .findFirst()
                .orElse(null);

        assertNotNull(updated);
        assertEquals("更新產品", updated.getProductName());
    }
}