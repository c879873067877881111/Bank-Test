package com.bank.demo.service;

import com.bank.demo.model.dto.LikeListRequest;
import com.bank.demo.model.dto.LikeListResponse;

import java.util.List;

public interface LikeListService {

    Long add(LikeListRequest request);

    List<LikeListResponse> getAll();

    void delete(Long sn);

    void update(Long sn, LikeListRequest request);
}
