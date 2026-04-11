package com.bank.demo.dao;

import java.util.Map;

public interface UserDao {
    Map<String, Object> findById(String userId);
}
