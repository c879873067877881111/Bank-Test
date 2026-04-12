package com.bank.demo.service.impl;

import com.bank.demo.dao.UserDao;
import com.bank.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_USER_ID = "A123456789";

    private final UserDao userDao;

    @Override
    public Map<String, Object> getCurrentUser() {
        return userDao.findById(DEFAULT_USER_ID);
    }
}
