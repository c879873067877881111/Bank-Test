package com.bank.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private static final String DEFAULT_USER_ID = "A123456789";

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        String sql = "SELECT user_id, user_name, email, account FROM \"user\" WHERE user_id = :userId";

        Map<String, Object> params = new HashMap<>();
        params.put("userId", DEFAULT_USER_ID);

        Map<String, Object> row = namedParameterJdbcTemplate.queryForMap(sql, params);
        return ResponseEntity.ok(row);
    }
}
