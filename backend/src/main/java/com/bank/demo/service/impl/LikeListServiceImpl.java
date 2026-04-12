package com.bank.demo.service.impl;

import com.bank.demo.dao.LikeListDao;
import com.bank.demo.exception.DataNotFoundException;
import com.bank.demo.model.dto.LikeListRequest;
import com.bank.demo.model.dto.LikeListResponse;
import com.bank.demo.service.LikeListService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LikeListServiceImpl implements LikeListService {

    private final LikeListDao likeListDao;

    private static final String DEFAULT_USER_ID = "A123456789";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(LikeListRequest request) {
        return likeListDao.insert(
                DEFAULT_USER_ID,
                request.getProductName(),
                request.getPrice(),
                request.getFeeRate(),
                request.getPurchaseQuantity()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<LikeListResponse> getAll() {
        return likeListDao.getByUser(DEFAULT_USER_ID);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long sn) {
        try {
            likeListDao.delete(sn);
        } catch (DataAccessException e) {
            throw new DataNotFoundException("找不到喜好清單: " + sn);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long sn, LikeListRequest request) {
        try {
            likeListDao.update(
                    sn,
                    request.getProductName(),
                    request.getPrice(),
                    request.getFeeRate(),
                    request.getPurchaseQuantity()
            );
        } catch (DataAccessException e) {
            throw new DataNotFoundException("找不到喜好清單: " + sn);
        }
    }
}
