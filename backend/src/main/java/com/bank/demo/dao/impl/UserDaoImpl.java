package com.bank.demo.dao.impl;

import com.bank.demo.dao.UserDao;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class UserDaoImpl implements UserDao {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public Map<String, Object> findById(String userId) {
        String sql = "SELECT user_id, user_name, email, account FROM \"user\" WHERE user_id = :userId";

        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);

        return namedParameterJdbcTemplate.queryForMap(sql, params);
    }
}
